package com.minibank.lesson6;

public abstract class Account {
  private final String id;
  private final Customer customer;
  private long balance;

  protected Account(String id, Customer customer) {
    if (id == null || id.isBlank()) {
      throw new IllegalArgumentException("Id cannot be null or blank");
    }
    if (customer == null) {
      throw new IllegalArgumentException("Customer cannot be null");
    }

    this.id = id;
    this.customer = customer;
    this.balance = 0;
  }

  public String getId() {
    return id;
  }

  public Customer getCustomer() {
    return customer;
  }

  public long getBalance() {
    return balance;
  }

  protected final void increaseBalance(long amount) {
    if (amount <= 0) {
      throw new IllegalArgumentException("Amount must be positive");
    }

    balance = balance + amount;
  }

  protected final void decreaseBalance(long amount) {
    if (amount <= 0) {
      throw new IllegalArgumentException("Amount must be positive");
    }
    if (amount > balance) {
      throw new IllegalArgumentException("Insufficient balance");
    }

    balance = balance - amount;
  }

  public abstract void endOfMonth();
}
