package com.minibank.lesson7;

public class TransactionRecord {
  private final String txId;
  private final String bankCode;
  private final long amount;

  public TransactionRecord(String txId, String bankCode, long amount) {
    if (txId == null || txId.isBlank()) {
      throw new IllegalArgumentException("txId cannot be null or blank");
    }

    if (bankCode == null || bankCode.isBlank()) {
      throw new IllegalArgumentException("bank code cannot be null or blank");
    }

    if (amount <= 0) {
      throw new IllegalArgumentException("Amount must be greater than 0");
    }

    this.txId = txId;
    this.bankCode = bankCode;
    this.amount = amount;
  }

  public String getTxId() {
    return txId;
  }

  public String getBankCode() {
    return bankCode;
  }

  public long getAmount() {
    return amount;
  }

  @Override
  public String toString() {
    return txId + "/" + bankCode + "/" + amount;
  }
}
