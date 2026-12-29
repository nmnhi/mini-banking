package com.minibank.lesson6;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class TermDepositAccount extends Account {
  private final LocalDate openDate;
  private final LocalDate maturityDate;
  private final InterestPolicy termPolicy; // giữ đủ kỳ hạn
  private final InterestPolicy earlyPolicy; // rút trước hạn, used by withdrawEarly (ACC-06 step 3)
  private boolean settled;

  public TermDepositAccount(String id, Customer customer, long principal,
                            LocalDate openDate, LocalDate maturityDate,
                            InterestPolicy termPolicy, InterestPolicy earlyPolicy) {
    super(id, customer);
    if (principal <= 0) {
      throw new IllegalArgumentException("Principal must be positive");
    }

    if (openDate == null) {
      throw new IllegalArgumentException("Open Date cannot be null");
    }
    if (maturityDate == null) {
      throw new IllegalArgumentException("Maturity Date cannot be null");
    }

    if (!maturityDate.isAfter(openDate)) {
      throw new IllegalArgumentException("Maturity date must be after open date");
    }

    if (termPolicy == null) {
      throw new IllegalArgumentException("Term policy cannot be null");
    }

    if (earlyPolicy == null) {
      throw new IllegalArgumentException("Early policy cannot be null");
    }

    this.openDate = openDate;
    this.maturityDate = maturityDate;
    this.termPolicy = termPolicy;
    this.earlyPolicy = earlyPolicy;

    increaseBalance(principal);
    this.settled = false;
  }

  public LocalDate getMaturityDate() {
    return maturityDate;
  }

  public boolean isSettled() {
    return settled;
  }

  public boolean isMatured(LocalDate today) {
    if (today == null) {
      throw new IllegalArgumentException("Today cannot be null");
    }
    return !today.isBefore(maturityDate);
  }

  public long settle(LocalDate today) {
    if (settled) {
      throw new IllegalStateException("Already settled");
    }

    if (!isMatured(today)) {
      throw new IllegalStateException("Not matured until " + maturityDate);
    }

    return close(termPolicy, ChronoUnit.DAYS.between(openDate, maturityDate));
  }

  public long withdrawEarly(LocalDate today) {
    if (settled) {
      throw new IllegalStateException("Already settled");
    }

    if (isMatured(today)) {
      throw new IllegalStateException("Already matured, use settle");
    }

    if (today.isBefore(openDate)) {
      throw new IllegalArgumentException("Cannot withdraw before open date");
    }

    return close(earlyPolicy, ChronoUnit.DAYS.between(openDate, today));
  }

  private long close(InterestPolicy policy, long daysHeld) {
    long principal = getBalance();
    long interest = policy.calculate(principal, daysHeld);

    decreaseBalance(principal);
    settled = true;

    return principal + interest;
  }

  @Override
  public void endOfMonth() {
    // Interest is paid once at settlement, not monthly
  }
}
