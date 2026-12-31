package com.minibank.lesson7;

import java.util.*;

public class ReconciliationService {
  public ReconciliationReport reconcile(List<TransactionRecord> ledger, List<TransactionRecord> partnerFile) {
    if (ledger == null || partnerFile == null) {
      throw new IllegalArgumentException("Ledger and partnerFile must not be null");
    }

    ReconciliationReport report = new ReconciliationReport();
    Map<String, TransactionRecord> ledgerById = indexById(ledger); // lượt 1
    Set<String> seenIds = new HashSet<>();

    for (TransactionRecord partnerTx : partnerFile) {
      // Câu 1: Mã này gặp chưa? Gặp rồi -> ghi vào "dòng trùng"
      // Bỏ qua luôn (add trả về false nghĩa là mã đã có trong set)
      if (!seenIds.add(partnerTx.getTxId())) {
        report.addDuplicate(partnerTx);
        continue; // nhảy sang dòng tiếp theo, không chạy phần bên dưới
      }

      // Câu 2: Của ngân hàng nào?  -> cộng tiền vào tổng của ngân hàng đó.
      report.addToBankTotal(partnerTx.getBankCode(), partnerTx.getAmount());

      // Câu 3: Sổ mình có mã này không? Không có / cùng tiền / khác tiền -> ghi vào đúng ô
      TransactionRecord ledgerTx = ledgerById.get(partnerTx.getTxId());
      if (ledgerTx == null) {
        report.addMissingInLedger(partnerTx);
      } else if (ledgerTx.getAmount() == partnerTx.getAmount()) {
        report.addMatched(partnerTx);
      } else {
        report.addAmountMismatched(partnerTx);
      }
    }

    for (TransactionRecord ledgerTx : ledger) {
      if (!seenIds.contains(ledgerTx.getTxId())) {
        report.addMissingInPartner(ledgerTx);
      }
    }

    return report;
  }

  private Map<String, TransactionRecord> indexById(List<TransactionRecord> ledger) {
    Map<String, TransactionRecord> byId = new HashMap<>();
    for (TransactionRecord tx : ledger) {
      if (byId.containsKey(tx.getTxId())) {
        throw new IllegalStateException("Duplicate txId in ledger: " + tx.getTxId());
      }

      byId.put(tx.getTxId(), tx);
    }
    return byId;
  }
}
