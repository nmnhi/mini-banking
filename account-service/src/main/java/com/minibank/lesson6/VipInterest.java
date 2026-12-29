package com.minibank.lesson6;

public class VipInterest implements InterestPolicy {
  private static final long GIFT = 200_000;
  private final InterestPolicy base; // công thức lãi thường, được đưa vào

  public VipInterest(InterestPolicy base) {
    if (base == null) {
      throw new IllegalArgumentException("base cannot be null");
    }
    this.base = base;
  }

  @Override
  public long calculate(long principal, long daysHeld) {
    return base.calculate(principal, daysHeld) + GIFT;
  }
}
