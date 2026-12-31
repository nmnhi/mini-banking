package com.minibank.lesson7;

import java.util.*;

public class ReconciliationReport {
  private final List<TransactionRecord> matched = new ArrayList<>();
  private final List<TransactionRecord> amountMismatched = new ArrayList<>(); // giữ dòng của đối tác
  private final List<TransactionRecord> duplicates = new ArrayList<>();
  private final List<TransactionRecord> missingInLedger = new ArrayList<>(); // mình không có
  private final List<TransactionRecord> missingInPartner = new ArrayList<>(); // đối tác không có
  private final Map<String, Long> totalByBank = new LinkedHashMap<>();

  // Không có chữ public: chỉ class cùng package (service) được ghi vào báo cáo
  void addMatched(TransactionRecord tx) {
    matched.add(tx);
  }

  void addAmountMismatched(TransactionRecord tx) {
    amountMismatched.add(tx);
  }

  void addDuplicate(TransactionRecord tx) {
    duplicates.add(tx);
  }

  void addMissingInLedger(TransactionRecord tx) {
    missingInLedger.add(tx);
  }

  void addMissingInPartner(TransactionRecord tx) {
    missingInPartner.add(tx);
  }

  void addToBankTotal(String bankCode, long amount) {
    long current = totalByBank.getOrDefault(bankCode, 0L);
    totalByBank.put(bankCode, current + amount);
  }

  public List<TransactionRecord> getMatched() {
    return List.copyOf(matched);
  }

  public List<TransactionRecord> getAmountMismatched() {
    return List.copyOf(amountMismatched);
  }

  public List<TransactionRecord> getDuplicates() {
    return List.copyOf(duplicates);
  }

  public List<TransactionRecord> getMissingInLedger() {
    return List.copyOf(missingInLedger);
  }

  public List<TransactionRecord> getMissingInPartner() {
    return List.copyOf(missingInPartner);
  }

  public Map<String, Long> getTotalByBank() {
    // Không dùng Map.copyOf ở đây: nó không giữ thứ tự thêm vào
    return Collections.unmodifiableMap(totalByBank);
  }

}
