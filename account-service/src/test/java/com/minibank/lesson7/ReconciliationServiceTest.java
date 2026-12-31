package com.minibank.lesson7;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

// Test do Claude tự sinh theo quy ước; sẽ ôn lại sau khi xong các session
class ReconciliationServiceTest {

  private final ReconciliationService service = new ReconciliationService();

  private static TransactionRecord tx(String txId, String bankCode, long amount) {
    return new TransactionRecord(txId, bankCode, amount);
  }

  @Test
  void reconcile_sameIdAndAmount_isMatched() {
    TransactionRecord partnerTx = tx("TX01", "VCB", 500);

    ReconciliationReport report =
        service.reconcile(List.of(tx("TX01", "VCB", 500)), List.of(partnerTx));

    assertThat(report.getMatched()).containsExactly(partnerTx);
    assertThat(report.getAmountMismatched()).isEmpty();
    assertThat(report.getDuplicates()).isEmpty();
    assertThat(report.getMissingInLedger()).isEmpty();
    assertThat(report.getMissingInPartner()).isEmpty();
  }

  @Test
  void reconcile_differentAmount_reportsPartnerRecord() {
    TransactionRecord partnerTx = tx("TX02", "ACB", 250);

    ReconciliationReport report =
        service.reconcile(List.of(tx("TX02", "ACB", 200)), List.of(partnerTx));

    assertThat(report.getAmountMismatched()).containsExactly(partnerTx);
    assertThat(report.getMatched()).isEmpty();
  }

  @Test
  void reconcile_duplicateInPartnerFile_countsOnlyFirstLine() {
    TransactionRecord first = tx("TX01", "VCB", 500);
    TransactionRecord second = tx("TX01", "VCB", 700);
    TransactionRecord third = tx("TX01", "VCB", 500);

    ReconciliationReport report =
        service.reconcile(List.of(tx("TX01", "VCB", 500)), List.of(first, second, third));

    assertThat(report.getMatched()).containsExactly(first);
    assertThat(report.getDuplicates()).containsExactly(second, third);
    assertThat(report.getAmountMismatched()).isEmpty();
    assertThat(report.getTotalByBank()).containsEntry("VCB", 500L);
  }

  @Test
  void reconcile_missingOnEitherSide_goesToCorrectSection() {
    TransactionRecord onlyPartner = tx("TX04", "TCB", 100);
    TransactionRecord onlyLedger = tx("TX05", "TCB", 150);

    ReconciliationReport report = service.reconcile(List.of(onlyLedger), List.of(onlyPartner));

    assertThat(report.getMissingInLedger()).containsExactly(onlyPartner);
    assertThat(report.getMissingInPartner()).containsExactly(onlyLedger);
    assertThat(report.getTotalByBank()).containsOnlyKeys("TCB").containsEntry("TCB", 100L);
  }

  @Test
  void reconcile_emptyLists() {
    TransactionRecord record = tx("TX01", "VCB", 500);

    assertThat(service.reconcile(List.of(record), List.of()).getMissingInPartner())
        .containsExactly(record);
    assertThat(service.reconcile(List.of(), List.of(record)).getMissingInLedger())
        .containsExactly(record);
  }

  @Test
  void reconcile_duplicateInLedger_throwsWithTxId() {
    List<TransactionRecord> ledger = List.of(tx("TX01", "VCB", 500), tx("TX01", "VCB", 700));

    assertThatThrownBy(() -> service.reconcile(ledger, List.of()))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("TX01");
  }

  @Test
  void reconcile_nullInput_throwsIllegalArgument() {
    assertThatThrownBy(() -> service.reconcile(null, List.of()))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> service.reconcile(List.of(), null))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
