package com.minibank.lesson6;

public class LoanRepaymentAccount extends Account implements Depositable {
  private final long monthlyInstallment; // số tiền trả góp mỗi tháng
  private int paidInstallments; // số kỳ đã trả

  protected LoanRepaymentAccount(String id, Customer customer, long monthlyInstallment) {
    super(id, customer);

    if (monthlyInstallment <= 0) {
      throw new IllegalArgumentException("Monthly Installment cannot be negative");
    }
    this.monthlyInstallment = monthlyInstallment;
  }

  @Override
  public void deposit(long amount) {
    increaseBalance(amount);
  }

  @Override
  public void endOfMonth() {
    if (getBalance() >= 0) {
      decreaseBalance(monthlyInstallment);
      paidInstallments++;
    }
  }

  public long getMonthlyInstallment() {
    return monthlyInstallment;
  }

  public int getPaidInstallments() {
    return paidInstallments;
  }


}
