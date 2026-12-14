package com.minibank.lesson6;

public abstract class TransactionalAccount extends Account implements Depositable, Withdrawable {
  private static final long MAX_WITHDRAWAL = 50_000_000;

  protected TransactionalAccount(String id, Customer customer) {
    super(id, customer);
  }

  public void deposit(long amount) {
    increaseBalance(amount);
  }

  public void withdraw(long amount) {
    withdrawWithFee(amount, 0);
  }

  public void withdrawWithFee(long amount, long fee) {
    checkValidAmountAndFee(amount, fee);
    decreaseBalance(amount + fee);
  }

  private void checkValidAmountAndFee(long amount, long fee) {
    if (amount <= 0) {
      throw new IllegalArgumentException("Amount must be positive");
    }
    if (amount > MAX_WITHDRAWAL) {
      throw new IllegalArgumentException("Amount exceeds limit of " + MAX_WITHDRAWAL);
    }
    if (fee < 0) {
      throw new IllegalArgumentException("Fee cannot be negative");
    }
  }
}
