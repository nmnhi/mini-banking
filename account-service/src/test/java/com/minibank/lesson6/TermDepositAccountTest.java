package com.minibank.lesson6;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

// Test do Claude tự sinh theo quy ước; sẽ ôn lại sau khi xong các session
class TermDepositAccountTest {

  private final Customer customer = new Customer("a@minibank.vn", "A", "0901000001");
  private final LocalDate maturity = LocalDate.of(2027, 6, 7);

  private TermDepositAccount deposit(long principal) {
    return new TermDepositAccount("TD-1", customer, principal, maturity, 60);
  }

  @Test
  void open_balanceIsPrincipal_notSettled() {
    TermDepositAccount term = deposit(100_000_000);

    assertThat(term.getBalance()).isEqualTo(100_000_000);
    assertThat(term.isSettled()).isFalse();
    assertThat(term.getMaturityDate()).isEqualTo(maturity);
  }

  @Test
  void open_invalidInput_throws() {
    assertThatThrownBy(() -> deposit(0)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new TermDepositAccount("TD-1", customer, 1_000, null, 60))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new TermDepositAccount("TD-1", customer, 1_000, maturity, -1))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void isTermDeposit_notTransactional() {
    assertThat(TransactionalAccount.class.isAssignableFrom(TermDepositAccount.class)).isFalse();
  }

  @Test
  void isMatured_boundaries() {
    TermDepositAccount term = deposit(1_000_000);

    assertThat(term.isMatured(maturity.minusDays(1))).isFalse();
    assertThat(term.isMatured(maturity)).isTrue();
    assertThat(term.isMatured(maturity.plusDays(1))).isTrue();
  }

  @Test
  void isMatured_nullToday_throwsIllegalArgument() {
    assertThatThrownBy(() -> deposit(1_000_000).isMatured(null))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void settle_beforeMaturity_rejectedAndUnchanged() {
    TermDepositAccount term = deposit(100_000_000);

    assertThatThrownBy(() -> term.settle(maturity.minusDays(1)))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Not matured until " + maturity);
    assertThat(term.getBalance()).isEqualTo(100_000_000);
    assertThat(term.isSettled()).isFalse();
  }

  @Test
  void settle_onMaturityDay_paysAllAndCloses() {
    TermDepositAccount term = deposit(100_000_000);

    long payout = term.settle(maturity);

    assertThat(payout).isEqualTo(100_000_000);
    assertThat(term.getBalance()).isZero();
    assertThat(term.isSettled()).isTrue();
  }

  @Test
  void settle_includesAccruedInterest() {
    TermDepositAccount term = deposit(100_000_000); // 0.6%/month
    term.endOfMonth();

    assertThat(term.settle(maturity)).isEqualTo(100_600_000);
  }

  @Test
  void settle_twice_rejectedAsAlreadySettled() {
    TermDepositAccount term = deposit(100_000_000);
    term.settle(maturity);

    assertThatThrownBy(() -> term.settle(maturity.plusDays(1)))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Already settled");
  }

  @Test
  void endOfMonth_afterSettle_doesNothing() {
    TermDepositAccount term = deposit(100_000_000);
    term.settle(maturity);

    term.endOfMonth();

    assertThat(term.getBalance()).isZero();
  }
}
