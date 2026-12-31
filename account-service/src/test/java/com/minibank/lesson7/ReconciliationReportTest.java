package com.minibank.lesson7;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

// Test do Claude tự sinh theo quy ước; sẽ ôn lại sau khi xong các session
class ReconciliationReportTest {

  private final ReconciliationReport report = new ReconciliationReport();

  @Test
  void add_putsEachRecordInItsOwnSection() {
    TransactionRecord matched = new TransactionRecord("TX01", "VCB", 1);
    TransactionRecord mismatched = new TransactionRecord("TX02", "VCB", 2);
    TransactionRecord duplicate = new TransactionRecord("TX03", "VCB", 3);
    TransactionRecord notInLedger = new TransactionRecord("TX04", "VCB", 4);
    TransactionRecord notInPartner = new TransactionRecord("TX05", "VCB", 5);

    report.addMatched(matched);
    report.addAmountMismatched(mismatched);
    report.addDuplicate(duplicate);
    report.addMissingInLedger(notInLedger);
    report.addMissingInPartner(notInPartner);

    assertThat(report.getMatched()).containsExactly(matched);
    assertThat(report.getAmountMismatched()).containsExactly(mismatched);
    assertThat(report.getDuplicates()).containsExactly(duplicate);
    assertThat(report.getMissingInLedger()).containsExactly(notInLedger);
    assertThat(report.getMissingInPartner()).containsExactly(notInPartner);
  }

  @Test
  void addToBankTotal_accumulatesAndKeepsInsertionOrder() {
    report.addToBankTotal("VCB", 500);
    report.addToBankTotal("ACB", 250);
    report.addToBankTotal("TCB", 100);
    report.addToBankTotal("BIDV", 50);
    report.addToBankTotal("VCB", 300);

    assertThat(report.getTotalByBank().keySet()).containsExactly("VCB", "ACB", "TCB", "BIDV");
    assertThat(report.getTotalByBank()).containsEntry("VCB", 800L);
  }

  @Test
  void getters_returnReadOnlyCollections() {
    TransactionRecord tx = new TransactionRecord("TX01", "VCB", 1);

    assertThatThrownBy(() -> report.getMatched().add(tx))
        .isInstanceOf(UnsupportedOperationException.class);
    assertThatThrownBy(() -> report.getTotalByBank().put("VCB", 1L))
        .isInstanceOf(UnsupportedOperationException.class);
  }
}
