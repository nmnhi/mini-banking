package com.minibank.lesson6;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

// Test do Claude tự sinh theo quy ước; sẽ ôn lại sau khi xong các session
class TermDepositAccountTest {

  /** Fake policy: always returns a fixed interest and records what it was asked. */
  static class RecordingInterestPolicy implements InterestPolicy {
    private final long fixedInterest;
    long lastPrincipal = -1;
    long lastDaysHeld = -1;
    int calls = 0;

    RecordingInterestPolicy(long fixedInterest) {
      this.fixedInterest = fixedInterest;
    }

    @Override
    public long calculate(long principal, long daysHeld) {
      lastPrincipal = principal;
      lastDaysHeld = daysHeld;
      calls++;
      return fixedInterest;
    }
  }

  private final Customer customer = new Customer("a@minibank.vn", "A", "0901000001");
  private final LocalDate openDate = LocalDate.of(2026, 12, 7);
  private final LocalDate maturity = LocalDate.of(2027, 6, 7); // 182 days later
  private final RecordingInterestPolicy termPolicy = new RecordingInterestPolicy(1_000);
  private final RecordingInterestPolicy earlyPolicy = new RecordingInterestPolicy(10);

  private TermDepositAccount deposit(long principal) {
    return new TermDepositAccount("TD-1", customer, principal, openDate, maturity, termPolicy, earlyPolicy);
  }

  @Test
  void open_balanceIsPrincipal_notSettled() {
    TermDepositAccount term = deposit(100_000_000);

    assertThat(term.getBalance()).isEqualTo(100_000_000);
    assertThat(term.isSettled()).isFalse();
    assertThat(term.getMaturityDate()).isEqualTo(maturity);
  }

  @Test
  void open_invalidPrincipal_throws() {
    assertThatThrownBy(() -> deposit(0))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Principal must be positive");
    assertThatThrownBy(() -> deposit(-1_000))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Principal must be positive");
  }

  @Test
  void open_nullDates_throws() {
    assertThatThrownBy(() -> new TermDepositAccount("TD-1", customer, 1_000, null, maturity, termPolicy, earlyPolicy))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Open Date cannot be null");
    assertThatThrownBy(() -> new TermDepositAccount("TD-1", customer, 1_000, openDate, null, termPolicy, earlyPolicy))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Maturity Date cannot be null");
  }

  @Test
  void open_maturityNotAfterOpenDate_throws() {
    assertThatThrownBy(() -> new TermDepositAccount("TD-1", customer, 1_000, openDate, openDate, termPolicy, earlyPolicy))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Maturity date must be after open date");
    assertThatThrownBy(() -> new TermDepositAccount("TD-1", customer, 1_000, maturity, openDate, termPolicy, earlyPolicy))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void open_nullPolicies_throws() {
    assertThatThrownBy(() -> new TermDepositAccount("TD-1", customer, 1_000, openDate, maturity, null, earlyPolicy))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Term policy cannot be null");
    assertThatThrownBy(() -> new TermDepositAccount("TD-1", customer, 1_000, openDate, maturity, termPolicy, null))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Early policy cannot be null");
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
    assertThat(termPolicy.calls).isZero();
  }

  @Test
  void settle_onMaturityDay_paysPrincipalPlusPolicyInterest() {
    TermDepositAccount term = deposit(100_000_000);

    long payout = term.settle(maturity);

    assertThat(payout).isEqualTo(100_001_000);
    assertThat(term.getBalance()).isZero();
    assertThat(term.isSettled()).isTrue();
  }

  @Test
  void settle_asksTermPolicyWithPrincipalAndFullTermDays() {
    deposit(100_000_000).settle(maturity);

    assertThat(termPolicy.calls).isEqualTo(1);
    assertThat(termPolicy.lastPrincipal).isEqualTo(100_000_000);
    assertThat(termPolicy.lastDaysHeld).isEqualTo(182);
    assertThat(earlyPolicy.calls).isZero();
  }

  @Test
  void settle_late_stillCountsOnlyTermDays() {
    deposit(100_000_000).settle(maturity.plusDays(10));

    assertThat(termPolicy.lastDaysHeld).isEqualTo(182);
  }

  @Test
  void settle_withRealSimpleInterest_6PercentFor182Days() {
    TermDepositAccount term = new TermDepositAccount("TD-1", customer, 100_000_000, openDate, maturity,
        new SimpleInterest(600), new SimpleInterest(10));

    assertThat(term.settle(maturity)).isEqualTo(102_991_780);
  }

  @Test
  void settle_withVipInterest_addsGift() {
    TermDepositAccount term = new TermDepositAccount("TD-1", customer, 100_000_000, openDate, maturity,
        new VipInterest(new SimpleInterest(600)), new SimpleInterest(10));

    assertThat(term.settle(maturity)).isEqualTo(103_191_780);
  }

  @Test
  void settle_twice_rejectedAsAlreadySettled() {
    TermDepositAccount term = deposit(100_000_000);
    term.settle(maturity);

    assertThatThrownBy(() -> term.settle(maturity.plusDays(1)))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Already settled");
    assertThat(termPolicy.calls).isEqualTo(1);
  }

  @Test
  void withdrawEarly_paysPrincipalPlusEarlyPolicyInterest() {
    TermDepositAccount term = deposit(100_000_000);

    long payout = term.withdrawEarly(openDate.plusDays(90));

    assertThat(payout).isEqualTo(100_000_010);
    assertThat(term.getBalance()).isZero();
    assertThat(term.isSettled()).isTrue();
  }

  @Test
  void withdrawEarly_asksEarlyPolicyWithActualDaysHeld() {
    deposit(100_000_000).withdrawEarly(openDate.plusDays(90));

    assertThat(earlyPolicy.calls).isEqualTo(1);
    assertThat(earlyPolicy.lastPrincipal).isEqualTo(100_000_000);
    assertThat(earlyPolicy.lastDaysHeld).isEqualTo(90);
    assertThat(termPolicy.calls).isZero();
  }

  @Test
  void withdrawEarly_onOpenDay_zeroDaysAllowed() {
    TermDepositAccount term = deposit(100_000_000);

    term.withdrawEarly(openDate);

    assertThat(earlyPolicy.lastDaysHeld).isZero();
    assertThat(term.isSettled()).isTrue();
  }

  @Test
  void withdrawEarly_withRealSimpleInterest_01PercentFor90Days() {
    TermDepositAccount term = new TermDepositAccount("TD-1", customer, 100_000_000, openDate, maturity,
        new SimpleInterest(600), new SimpleInterest(10));

    assertThat(term.withdrawEarly(openDate.plusDays(90))).isEqualTo(100_024_657);
  }

  @Test
  void withdrawEarly_onOrAfterMaturity_rejectedAndUnchanged() {
    TermDepositAccount term = deposit(100_000_000);

    assertThatThrownBy(() -> term.withdrawEarly(maturity))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Already matured, use settle");
    assertThatThrownBy(() -> term.withdrawEarly(maturity.plusDays(1)))
        .isInstanceOf(IllegalStateException.class);
    assertThat(term.getBalance()).isEqualTo(100_000_000);
    assertThat(term.isSettled()).isFalse();
    assertThat(earlyPolicy.calls).isZero();
  }

  @Test
  void withdrawEarly_beforeOpenDate_rejectedAndUnchanged() {
    TermDepositAccount term = deposit(100_000_000);

    assertThatThrownBy(() -> term.withdrawEarly(openDate.minusDays(1)))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Cannot withdraw before open date");
    assertThat(term.getBalance()).isEqualTo(100_000_000);
    assertThat(term.isSettled()).isFalse();
  }

  @Test
  void withdrawEarly_nullToday_throwsIllegalArgument() {
    assertThatThrownBy(() -> deposit(1_000_000).withdrawEarly(null))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void withdrawEarly_twice_rejectedAsAlreadySettled() {
    TermDepositAccount term = deposit(100_000_000);
    term.withdrawEarly(openDate.plusDays(90));

    assertThatThrownBy(() -> term.withdrawEarly(openDate.plusDays(91)))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Already settled");
    assertThat(earlyPolicy.calls).isEqualTo(1);
  }

  @Test
  void settle_afterWithdrawEarly_rejectedAsAlreadySettled() {
    TermDepositAccount term = deposit(100_000_000);
    term.withdrawEarly(openDate.plusDays(90));

    assertThatThrownBy(() -> term.settle(maturity))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Already settled");
    assertThat(termPolicy.calls).isZero();
  }

  @Test
  void withdrawEarly_afterSettle_rejectedAsAlreadySettled() {
    TermDepositAccount term = deposit(100_000_000);
    term.settle(maturity);

    assertThatThrownBy(() -> term.withdrawEarly(maturity.minusDays(1)))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Already settled");
  }

  @Test
  void withdrawEarlyPartial_paysAmountPlusInterestOnAmount_keepsRestOpen() {
    TermDepositAccount term = deposit(100_000_000);

    long payout = term.withdrawEarly(30_000_000, openDate.plusDays(90));

    assertThat(payout).isEqualTo(30_000_010);
    assertThat(term.getBalance()).isEqualTo(70_000_000);
    assertThat(term.isSettled()).isFalse();
    assertThat(earlyPolicy.lastPrincipal).isEqualTo(30_000_000);
    assertThat(earlyPolicy.lastDaysHeld).isEqualTo(90);
  }

  @Test
  void withdrawEarlyPartial_thenSettle_paysTermInterestOnRemaining() {
    TermDepositAccount term = deposit(100_000_000);
    term.withdrawEarly(30_000_000, openDate.plusDays(90));

    long payout = term.settle(maturity);

    assertThat(payout).isEqualTo(70_001_000);
    assertThat(termPolicy.lastPrincipal).isEqualTo(70_000_000);
    assertThat(termPolicy.lastDaysHeld).isEqualTo(182);
    assertThat(term.getBalance()).isZero();
    assertThat(term.isSettled()).isTrue();
  }

  @Test
  void withdrawEarlyPartial_withRealPolicies_matchesBusinessNumbers() {
    TermDepositAccount term = new TermDepositAccount("TD-1", customer, 100_000_000, openDate, maturity,
        new SimpleInterest(600), new SimpleInterest(10));

    assertThat(term.withdrawEarly(30_000_000, openDate.plusDays(90))).isEqualTo(30_007_397);
    assertThat(term.settle(maturity)).isEqualTo(72_094_246);
  }

  @Test
  void withdrawEarlyPartial_twice_thenRemainingClosesAccount() {
    TermDepositAccount term = deposit(100_000_000);

    term.withdrawEarly(30_000_000, openDate.plusDays(30));
    term.withdrawEarly(70_000_000, openDate.plusDays(60));

    assertThat(term.getBalance()).isZero();
    assertThat(term.isSettled()).isTrue();
    assertThat(earlyPolicy.calls).isEqualTo(2);
  }

  @Test
  void withdrawEarlyPartial_moreThanBalance_rejectedAndUnchanged() {
    TermDepositAccount term = deposit(100_000_000);

    assertThatThrownBy(() -> term.withdrawEarly(100_000_001, openDate.plusDays(90)))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Insufficient balance");
    assertThat(term.getBalance()).isEqualTo(100_000_000);
    assertThat(term.isSettled()).isFalse();
  }

  @Test
  void withdrawEarlyPartial_nonPositiveAmount_rejected() {
    TermDepositAccount term = deposit(100_000_000);

    assertThatThrownBy(() -> term.withdrawEarly(0, openDate.plusDays(90)))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Amount must be positive");
    assertThatThrownBy(() -> term.withdrawEarly(-1_000, openDate.plusDays(90)))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Amount must be positive");
    assertThat(term.getBalance()).isEqualTo(100_000_000);
    assertThat(earlyPolicy.calls).isZero();
  }

  @Test
  void withdrawEarlyPartial_checksKeepOrder_settledThenMaturedThenDate() {
    TermDepositAccount closed = deposit(100_000_000);
    closed.withdrawEarly(openDate.plusDays(90));
    assertThatThrownBy(() -> closed.withdrawEarly(0, maturity))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Already settled");

    TermDepositAccount open = deposit(100_000_000);
    assertThatThrownBy(() -> open.withdrawEarly(1_000, maturity))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Already matured, use settle");
    assertThatThrownBy(() -> open.withdrawEarly(1_000, openDate.minusDays(1)))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Cannot withdraw before open date");
    assertThatThrownBy(() -> open.withdrawEarly(1_000, null))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void endOfMonth_doesNotAddInterest() {
    TermDepositAccount term = deposit(100_000_000);

    term.endOfMonth();
    term.endOfMonth();

    assertThat(term.getBalance()).isEqualTo(100_000_000);
    assertThat(termPolicy.calls).isZero();
  }

  @Test
  void endOfMonth_afterSettle_doesNothing() {
    TermDepositAccount term = deposit(100_000_000);
    term.settle(maturity);

    term.endOfMonth();

    assertThat(term.getBalance()).isZero();
  }
}
