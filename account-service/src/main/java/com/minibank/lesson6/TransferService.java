package com.minibank.lesson6;

public class TransferService {
  public void transfer(TransactionalAccount from, TransactionalAccount to, long amount, long fee) {
    if (from == null) {
      throw new IllegalArgumentException("Sender cannot be null");
    }

    if (to == null) {
      throw new IllegalArgumentException("Receiver cannot be null");
    }

    if (from.getId().equals(to.getId())) {
      throw new IllegalArgumentException("Sender and Receiver cannot be same");
    }

    from.withdrawWithFee(amount, fee);
    to.deposit(amount);
  }
}
