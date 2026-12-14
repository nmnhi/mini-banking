package com.minibank.lesson6;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

// Test do Claude tự sinh theo quy ước; sẽ ôn lại sau khi xong các session
class LoanRepaymentAccountTest {

  private final Customer customer = new Customer("a@minibank.vn", "A", "0901000001");

  private LoanRepaymentAccount loan(long installment) {
    return new LoanRepaymentAccount("LOAN-1", customer, installment);
  }

  @Test
  void open_startsEmpty_noInstallmentPaid() {
    LoanRepaymentAccount loan = loan(8_000_000);

    assertThat(loan.getBalance()).isZero();
    assertThat(loan.getPaidInstallments()).isZero();
    assertThat(loan.getMonthlyInstallment()).isEqualTo(8_000_000);
  }

  @Test
  void open_nonPositiveInstallment_throws() {
    assertThatThrownBy(() -> loan(0)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> loan(-1)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void isDepositable_butNotWithdrawable() {
    assertThat(Depositable.class.isAssignableFrom(LoanRepaymentAccount.class)).isTrue();
    assertThat(Withdrawable.class.isAssignableFrom(LoanRepaymentAccount.class)).isFalse();
  }

  @Test
  void deposit_increasesBalance() {
    LoanRepaymentAccount loan = loan(8_000_000);

    loan.deposit(10_000_000);

    assertThat(loan.getBalance()).isEqualTo(10_000_000);
  }

  @Test
  void deposit_nonPositive_throws() {
    assertThatThrownBy(() -> loan(8_000_000).deposit(0)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void endOfMonth_enoughBalance_paysOneInstallment() {
    LoanRepaymentAccount loan = loan(8_000_000);
    loan.deposit(10_000_000);

    loan.endOfMonth();

    assertThat(loan.getBalance()).isEqualTo(2_000_000);
    assertThat(loan.getPaidInstallments()).isEqualTo(1);
  }

  @Test
  void endOfMonth_exactBalance_paysAndLeavesZero() {
    LoanRepaymentAccount loan = loan(8_000_000);
    loan.deposit(8_000_000);

    loan.endOfMonth();

    assertThat(loan.getBalance()).isZero();
    assertThat(loan.getPaidInstallments()).isEqualTo(1);
  }

  @Test
  void endOfMonth_notEnough_doesNothingAndDoesNotThrow() {
    LoanRepaymentAccount loan = loan(8_000_000);
    loan.deposit(2_000_000);

    loan.endOfMonth();

    assertThat(loan.getBalance()).isEqualTo(2_000_000);
    assertThat(loan.getPaidInstallments()).isZero();
  }

  @Test
  void endOfMonth_emptyAccount_doesNotThrow() {
    LoanRepaymentAccount loan = loan(8_000_000);

    loan.endOfMonth();

    assertThat(loan.getBalance()).isZero();
    assertThat(loan.getPaidInstallments()).isZero();
  }
}
