package com.minibank.lesson6;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

// Test do Claude tự sinh theo quy ước; sẽ ôn lại sau khi xong các session
class SavingsAccountTest {

  private final Customer customer = new Customer("a@minibank.vn", "A", "0901000001");

  @Test
  void endOfMonth_addsInterest() {
    SavingsAccount account = new SavingsAccount("SAV-1", customer, 50); // 0.5%/month
    account.deposit(10_000_000);

    account.endOfMonth();

    assertThat(account.getBalance()).isEqualTo(10_050_000);
  }

  @Test
  void endOfMonth_zeroBalance_staysZero() {
    SavingsAccount account = new SavingsAccount("SAV-1", customer, 50);

    account.endOfMonth();

    assertThat(account.getBalance()).isZero();
  }

  @Test
  void savingsIsTransactional_canWithdrawAnytime() {
    TransactionalAccount account = new SavingsAccount("SAV-1", customer, 50);
    account.deposit(1_000_000);

    account.withdraw(300_000);

    assertThat(account.getBalance()).isEqualTo(700_000);
  }

  @Test
  void negativeRate_throws() {
    assertThatThrownBy(() -> new SavingsAccount("SAV-1", customer, -1))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
