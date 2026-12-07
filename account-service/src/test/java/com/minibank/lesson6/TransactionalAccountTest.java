package com.minibank.lesson6;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

// Test do Claude tự sinh theo quy ước; sẽ ôn lại sau khi xong các session
class TransactionalAccountTest {

  private final Customer customer = new Customer("a@minibank.vn", "A", "0901000001");

  private CheckingAccount accountWith(long balance) {
    CheckingAccount account = new CheckingAccount("CHK-1", customer, 0);
    if (balance > 0) {
      account.deposit(balance);
    }
    return account;
  }

  @Test
  void newAccount_startsAtZero() {
    assertThat(accountWith(0).getBalance()).isZero();
  }

  @Test
  void deposit_increasesBalance() {
    CheckingAccount account = accountWith(1_000_000);

    account.deposit(500_000);

    assertThat(account.getBalance()).isEqualTo(1_500_000);
  }

  @Test
  void deposit_nonPositive_throwsIllegalArgument() {
    CheckingAccount account = accountWith(1_000_000);

    assertThatThrownBy(() -> account.deposit(0)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> account.deposit(-1)).isInstanceOf(IllegalArgumentException.class);
    assertThat(account.getBalance()).isEqualTo(1_000_000);
  }

  @Test
  void withdrawWithFee_deductsAmountPlusFee() {
    CheckingAccount account = accountWith(1_000_000);

    account.withdrawWithFee(500_000, 3_300);

    assertThat(account.getBalance()).isEqualTo(496_700);
  }

  @Test
  void withdrawWithFee_exactBalance_leavesZero() {
    CheckingAccount account = accountWith(503_300);

    account.withdrawWithFee(500_000, 3_300);

    assertThat(account.getBalance()).isZero();
  }

  @Test
  void withdrawWithFee_insufficient_throwsIllegalStateAndKeepsBalance() {
    CheckingAccount account = accountWith(500_000);

    assertThatThrownBy(() -> account.withdrawWithFee(499_000, 3_300))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Insufficient balance");
    assertThat(account.getBalance()).isEqualTo(500_000);
  }

  @Test
  void withdrawWithFee_invalidInput_throwsIllegalArgument() {
    CheckingAccount account = accountWith(100_000_000);

    assertThatThrownBy(() -> account.withdrawWithFee(0, 0)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> account.withdrawWithFee(50_000_001, 0))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> account.withdrawWithFee(1_000, -1)).isInstanceOf(IllegalArgumentException.class);
    assertThat(account.getBalance()).isEqualTo(100_000_000);
  }

  @Test
  void withdraw_isWithdrawWithZeroFee() {
    CheckingAccount account = accountWith(1_000_000);

    account.withdraw(400_000);

    assertThat(account.getBalance()).isEqualTo(600_000);
  }

  @Test
  void checkingEndOfMonth_deductsMonthlyFee() {
    CheckingAccount account = new CheckingAccount("CHK-2", customer, 10_000);
    account.deposit(1_000_000);

    account.endOfMonth();

    assertThat(account.getBalance()).isEqualTo(990_000);
  }
}
