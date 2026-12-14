package com.minibank.lesson6;

public interface Withdrawable {
  String getId();

  void withdraw(long amount);

  void withdrawWithFee(long amount, long fee);
}
