package com.minibank.lesson6;

import java.time.LocalDate;

public class TermDepositAccount extends Account {
  private final LocalDate maturityDate;
  private final long interestRateBps;
  private boolean settled;

  public TermDepositAccount(String id, Customer customer, long principal, LocalDate maturityDate, long interestRateBps) {
    super(id, customer);
    if (maturityDate == null) {
      throw new IllegalArgumentException("Maturity Date cannot be null");
    }

    if (interestRateBps < 0) {
      throw new IllegalArgumentException("Interest Rate Bps cannot be negative");
    }

    this.maturityDate = maturityDate;
    this.interestRateBps = interestRateBps;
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

    long payout = getBalance();
    decreaseBalance(payout);
    settled = true;

    return payout;
  }

  @Override
  public void endOfMonth() {
    if (!settled) {
      long interest = getBalance() * interestRateBps / 10_000;
      if (interest > 0) {
        increaseBalance(interest);
      }
    }
  }
}
