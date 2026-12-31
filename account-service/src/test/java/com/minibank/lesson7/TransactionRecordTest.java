package com.minibank.lesson7;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

// Test do Claude tự sinh theo quy ước; sẽ ôn lại sau khi xong các session
class TransactionRecordTest {

  @Test
  void constructor_validData_keepsValues() {
    TransactionRecord tx = new TransactionRecord("TX01", "VCB", 1);

    assertThat(tx.getTxId()).isEqualTo("TX01");
    assertThat(tx.getBankCode()).isEqualTo("VCB");
    assertThat(tx.getAmount()).isEqualTo(1);
  }

  @Test
  void constructor_nullOrBlankTxId_throws() {
    for (String txId : new String[] {null, "", "  "}) {
      assertThatThrownBy(() -> new TransactionRecord(txId, "VCB", 100))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("txId");
    }
  }

  @Test
  void constructor_nullOrBlankBankCode_throws() {
    for (String bankCode : new String[] {null, "", "  "}) {
      assertThatThrownBy(() -> new TransactionRecord("TX01", bankCode, 100))
          .isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("bank code");
    }
  }

  @Test
  void constructor_zeroOrNegativeAmount_throws() {
    for (long amount : new long[] {0, -1}) {
      assertThatThrownBy(() -> new TransactionRecord("TX01", "VCB", amount))
          .isInstanceOf(IllegalArgumentException.class);
    }
  }
}
