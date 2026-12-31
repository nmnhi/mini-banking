package com.minibank.lesson7;

import java.util.List;

public class Main {

  public static void main(String[] args) {
    ReconciliationService service = new ReconciliationService();

    List<TransactionRecord> ledger = List.of(
            new TransactionRecord("TX01", "VCB", 500_000),
            new TransactionRecord("TX02", "ACB", 200_000),
            new TransactionRecord("TX03", "VCB", 300_000),
            new TransactionRecord("TX05", "TCB", 150_000));

    List<TransactionRecord> partnerFile = List.of(
            new TransactionRecord("TX01", "VCB", 500_000),
            new TransactionRecord("TX02", "ACB", 250_000),
            new TransactionRecord("TX01", "VCB", 500_000),
            new TransactionRecord("TX04", "TCB", 100_000),
            new TransactionRecord("TX03", "VCB", 300_000));

    ReconciliationReport report = service.reconcile(ledger, partnerFile);

    check("1. Khớp", "[TX01/VCB/500000, TX03/VCB/300000]", report.getMatched());
    check("2. Lệch tiền", "[TX02/ACB/250000]", report.getAmountMismatched());
    check("3. Dòng trùng", "[TX01/VCB/500000]", report.getDuplicates());
    check("4. Mình không có", "[TX04/TCB/100000]", report.getMissingInLedger());
    check("5. Đối tác không có", "[TX05/TCB/150000]", report.getMissingInPartner());
    check("6. Tổng theo ngân hàng", "{VCB=800000, ACB=250000, TCB=100000}", report.getTotalByBank());

    // Đối tác gửi file rỗng: mọi giao dịch của mình đều là "đối tác không có"
    ReconciliationReport empty = service.reconcile(ledger, List.of());
    check("7. File rỗng", "4", empty.getMissingInPartner().size());

    // Sổ của mình bị trùng mã: phải báo lỗi và dừng
    List<TransactionRecord> brokenLedger = List.of(
            new TransactionRecord("TX01", "VCB", 500_000),
            new TransactionRecord("TX01", "VCB", 700_000));
    try {
      service.reconcile(brokenLedger, partnerFile);
      System.out.println("❌ 8. Sổ trùng mã: đáng lẽ phải báo lỗi");
    } catch (IllegalStateException e) {
      System.out.println("✅ 8. Sổ trùng mã bị từ chối: " + e.getMessage());
    }
  }

  private static void check(String name, String expected, Object actual) {
    boolean ok = expected.equals(String.valueOf(actual));
    System.out.println((ok ? "✅ " : "❌ ") + name + " | expected: " + expected + " | actual: " + actual);
  }
}
