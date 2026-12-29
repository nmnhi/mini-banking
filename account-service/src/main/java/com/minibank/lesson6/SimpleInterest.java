package com.minibank.lesson6;

public class SimpleInterest implements InterestPolicy {
  private final long annualRateBps; // 600 = 6%/năm

  public SimpleInterest(long annualRateBps) {
    if (annualRateBps < 0) {
      throw new IllegalArgumentException("Annual Rate Bps must not be negative");
    }

    this.annualRateBps = annualRateBps;
  }

  @Override
  public long calculate(long principal, long daysHeld) {
    if (principal <= 0) {
      throw new IllegalArgumentException("Principal should be more than 0");
    }

    if (daysHeld < 0) {
      throw new IllegalArgumentException("Days held must not be negative");
    }

    return (principal * annualRateBps * daysHeld) / (10_000 * 365);
  }
}
