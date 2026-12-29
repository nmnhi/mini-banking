package com.minibank.lesson6;

import java.time.LocalDate;

public class Main {
  public static void main(String[] args) {
    Customer nhi = new Customer("nhi@minibank.vn", "Nhi Nguyen", "0901234567");
    LocalDate maturity = LocalDate.of(2027, 6, 7);
    CheckingAccount checking = new CheckingAccount("CHK-01", nhi, 0);
    SavingsAccount savings = new SavingsAccount("SAV-01", nhi, 50);
    LocalDate openDate = LocalDate.of(2026, 12, 7); // 182 ngày tới 07/06/2027
    TermDepositAccount term = new TermDepositAccount("TD-01", nhi, 100_000_000,
            openDate, maturity, new SimpleInterest(600), new SimpleInterest(10));
    TransferService service = new TransferService();
    checking.deposit(10_000_000);

    System.out.println("=== 1. Chuyển Checking → Savings ===");
    System.out.println("before: checking=" + checking.getBalance() + ", savings=" + savings.getBalance());
    service.transfer(checking, savings, 2_000_000, 3_300);
    System.out.println("after : checking=" + checking.getBalance() + ", savings=" + savings.getBalance());
    System.out.println("expected: checking=7996700, savings=2000000 "
            + (checking.getBalance() == 7_996_700 ? "✅" : "❌"));

    System.out.println();
    System.out.println("=== 2. Chuyển số tiền lớn hơn số dư → bị từ chối ===");
    long checkingBefore = checking.getBalance();
    long savingsBefore = savings.getBalance();
    System.out.println("before: checking=" + checkingBefore + ", savings=" + savingsBefore);
    try {
      service.transfer(checking, savings, 20_000_000, 3_300);
      System.out.println("❌ Lẽ ra phải bị từ chối");
    } catch (IllegalStateException e) {
      System.out.println("rejected: " + e.getMessage());
    }
    System.out.println("after : checking=" + checking.getBalance() + ", savings=" + savings.getBalance());
    System.out.println("expected: số dư không đổi "
            + (checking.getBalance() == checkingBefore && savings.getBalance() == savingsBefore ? "✅" : "❌"));

    System.out.println();
    System.out.println("=== 3. Tất toán sổ trước ngày đáo hạn → bị từ chối ===");
    System.out.println("before: term=" + term.getBalance() + ", settled=" + term.isSettled());
    try {
      term.settle(maturity.minusDays(1));
      System.out.println("❌ Lẽ ra phải bị từ chối");
    } catch (IllegalStateException e) {
      System.out.println("rejected: " + e.getMessage());
    }
    System.out.println("after : term=" + term.getBalance() + ", settled=" + term.isSettled());
    System.out.println("expected: term=100000000, settled=false "
            + (term.getBalance() == 100_000_000 && !term.isSettled() ? "✅" : "❌"));

    System.out.println();
    System.out.println("=== 4. Tất toán đúng ngày đáo hạn → nhận gốc + lãi 6%/năm trong 182 ngày ===");
    System.out.println("before: term=" + term.getBalance() + ", settled=" + term.isSettled());
    long payout = term.settle(maturity);
    System.out.println("after : payout=" + payout + ", term=" + term.getBalance() + ", settled=" + term.isSettled());
    System.out.println("expected: payout=102991780, term=0, settled=true "
            + (payout == 102_991_780 && term.getBalance() == 0 && term.isSettled() ? "✅" : "❌"));

    System.out.println();
    System.out.println("=== 5. Tất toán lần hai → bị từ chối ===");
    try {
      term.settle(maturity);
      System.out.println("❌ Lẽ ra phải bị từ chối");
    } catch (IllegalStateException e) {
      System.out.println("rejected: " + e.getMessage());
      System.out.println("expected: \"Already settled\" "
              + ("Already settled".equals(e.getMessage()) ? "✅" : "❌"));
    }

    // === 6. Tái hiện sự cố: thử chuyển tiền từ sổ tiết kiệm có kỳ hạn ===
    // Bỏ comment dòng dưới sẽ KHÔNG compile được: TermDepositAccount cannot be converted to Withdrawable,
    // nên lỗi bị chặn ngay lúc compile thay vì văng UnsupportedOperationException trên production.
    // service.transfer(term, savings, 1_000_000, 0);

    Customer mom = new Customer("mom@minibank.vn", "Me Nhi", "0907654321");
    CheckingAccount momChecking = new CheckingAccount("CHK-MOM", mom, 0);
    momChecking.deposit(20_000_000);
    LoanRepaymentAccount loan = new LoanRepaymentAccount("LOAN-01", nhi, 8_000_000);

    System.out.println();
    System.out.println("=== 7. Mẹ chuyển tiền trả nợ hộ (Checking → LoanRepayment) ===");
    System.out.println("before: mom=" + momChecking.getBalance() + ", loan=" + loan.getBalance());
    service.transfer(momChecking, loan, 10_000_000, 3_300);
    System.out.println("after : mom=" + momChecking.getBalance() + ", loan=" + loan.getBalance());
    System.out.println("expected: mom=9996700, loan=10000000 "
            + (momChecking.getBalance() == 9_996_700 && loan.getBalance() == 10_000_000 ? "✅" : "❌"));

    System.out.println();
    System.out.println("=== 8. Cuối tháng lần 1: đủ tiền → trừ 1 kỳ trả góp ===");
    System.out.println("before: loan=" + loan.getBalance() + ", paid=" + loan.getPaidInstallments());
    loan.endOfMonth();
    System.out.println("after : loan=" + loan.getBalance() + ", paid=" + loan.getPaidInstallments());
    System.out.println("expected: loan=2000000, paid=1 "
            + (loan.getBalance() == 2_000_000 && loan.getPaidInstallments() == 1 ? "✅" : "❌"));

    System.out.println();
    System.out.println("=== 9. Cuối tháng lần 2: không đủ tiền → không trừ, không lỗi ===");
    System.out.println("before: loan=" + loan.getBalance() + ", paid=" + loan.getPaidInstallments());
    try {
      loan.endOfMonth();
      System.out.println("after : loan=" + loan.getBalance() + ", paid=" + loan.getPaidInstallments());
      System.out.println("expected: loan=2000000, paid=1 "
              + (loan.getBalance() == 2_000_000 && loan.getPaidInstallments() == 1 ? "✅" : "❌"));
    } catch (RuntimeException e) {
      System.out.println("❌ Không được ném lỗi, nhưng lại nhận: " + e.getMessage());
    }
    // service.transfer(loan, momChecking, 1_000_000, 0);  // ❌ LoanRepaymentAccount cannot be converted to Withdrawable

    InterestPolicy simple = new SimpleInterest(600); // 6%/năm

    System.out.println();
    System.out.println("=== 10. Lãi thường: gửi 70.000.000 trong 182 ngày, 6%/năm ===");
    long simpleInterest = simple.calculate(70_000_000, 182);
    System.out.println("after : interest=" + simpleInterest);
    System.out.println("expected: interest=2094246 " + (simpleInterest == 2_094_246 ? "✅" : "❌"));

    System.out.println();
    System.out.println("=== 11. Lãi VIP: lãi thường + quà 200.000 ===");
    long vipInterest = new VipInterest(simple).calculate(70_000_000, 182);
    System.out.println("after : interest=" + vipInterest);
    System.out.println("expected: interest=2294246 " + (vipInterest == 2_294_246 ? "✅" : "❌"));

    System.out.println();
    System.out.println("=== 12. Lãi suất âm → bị từ chối ===");
    try {
      new SimpleInterest(-100);
      System.out.println("❌ Lẽ ra phải bị từ chối");
    } catch (IllegalArgumentException e) {
      System.out.println("rejected: " + e.getMessage());
      System.out.println("expected: \"Annual Rate Bps must not be negative\" "
              + ("Annual Rate Bps must not be negative".equals(e.getMessage()) ? "✅" : "❌"));
    }

    System.out.println();
    System.out.println("=== 13. VIP không có công thức lãi gốc (null) → bị từ chối ===");
    try {
      new VipInterest(null);
      System.out.println("❌ Lẽ ra phải bị từ chối");
    } catch (IllegalArgumentException e) {
      System.out.println("rejected: " + e.getMessage());
      System.out.println("expected: \"base cannot be null\" "
              + ("base cannot be null".equals(e.getMessage()) ? "✅" : "❌"));
    }

    TermDepositAccount early = new TermDepositAccount("TD-02", nhi, 100_000_000,
            openDate, maturity, new SimpleInterest(600), new SimpleInterest(10));
    LocalDate after90Days = openDate.plusDays(90); // 07/03/2027

    System.out.println();
    System.out.println("=== 14. Rút trước hạn sau 90 ngày → chỉ được lãi không kỳ hạn 0.1%/năm ===");
    System.out.println("before: early=" + early.getBalance() + ", settled=" + early.isSettled());
    long earlyPayout = early.withdrawEarly(after90Days);
    System.out.println("after : payout=" + earlyPayout + ", early=" + early.getBalance() + ", settled=" + early.isSettled());
    System.out.println("expected: payout=100024657, early=0, settled=true "
            + (earlyPayout == 100_024_657 && early.getBalance() == 0 && early.isSettled() ? "✅" : "❌"));

    System.out.println();
    System.out.println("=== 15. Đã rút trước hạn rồi, tới ngày đáo hạn tất toán lại → bị từ chối ===");
    try {
      early.settle(maturity);
      System.out.println("❌ Lẽ ra phải bị từ chối");
    } catch (IllegalStateException e) {
      System.out.println("rejected: " + e.getMessage());
      System.out.println("expected: \"Already settled\" "
              + ("Already settled".equals(e.getMessage()) ? "✅" : "❌"));
    }

    TermDepositAccount matured = new TermDepositAccount("TD-03", nhi, 100_000_000,
            openDate, maturity, new SimpleInterest(600), new SimpleInterest(10));

    System.out.println();
    System.out.println("=== 16. Đã đáo hạn mà vẫn gọi rút trước hạn → bị từ chối, không mất lãi 6% ===");
    System.out.println("before: matured=" + matured.getBalance() + ", settled=" + matured.isSettled());
    try {
      matured.withdrawEarly(maturity);
      System.out.println("❌ Lẽ ra phải bị từ chối");
    } catch (IllegalStateException e) {
      System.out.println("rejected: " + e.getMessage());
    }
    System.out.println("after : matured=" + matured.getBalance() + ", settled=" + matured.isSettled());
    System.out.println("expected: matured=100000000, settled=false "
            + (matured.getBalance() == 100_000_000 && !matured.isSettled() ? "✅" : "❌"));

    System.out.println();
    System.out.println("=== 17. Rút trước ngày mở sổ → bị từ chối ===");
    try {
      matured.withdrawEarly(openDate.minusDays(1));
      System.out.println("❌ Lẽ ra phải bị từ chối");
    } catch (IllegalArgumentException e) {
      System.out.println("rejected: " + e.getMessage());
      System.out.println("expected: \"Cannot withdraw before open date\" "
              + ("Cannot withdraw before open date".equals(e.getMessage()) ? "✅" : "❌"));
    }

    TermDepositAccount partial = new TermDepositAccount("TD-04", nhi, 100_000_000,
            openDate, maturity, new SimpleInterest(600), new SimpleInterest(10));

    System.out.println();
    System.out.println("=== 18. Rút trước hạn 30 triệu sau 90 ngày → 70 triệu còn lại vẫn giữ kỳ hạn ===");
    System.out.println("before: partial=" + partial.getBalance() + ", settled=" + partial.isSettled());
    long partialPayout = partial.withdrawEarly(30_000_000, after90Days);
    System.out.println("after : payout=" + partialPayout + ", partial=" + partial.getBalance() + ", settled=" + partial.isSettled());
    System.out.println("expected: payout=30007397, partial=70000000, settled=false "
            + (partialPayout == 30_007_397 && partial.getBalance() == 70_000_000 && !partial.isSettled() ? "✅" : "❌"));

    System.out.println();
    System.out.println("=== 19. Rút quá số dư còn lại → bị từ chối, số dư không đổi ===");
    try {
      partial.withdrawEarly(80_000_000, after90Days.plusDays(1));
      System.out.println("❌ Lẽ ra phải bị từ chối");
    } catch (IllegalStateException e) {
      System.out.println("rejected: " + e.getMessage());
    }
    System.out.println("after : partial=" + partial.getBalance() + ", settled=" + partial.isSettled());
    System.out.println("expected: partial=70000000, settled=false "
            + (partial.getBalance() == 70_000_000 && !partial.isSettled() ? "✅" : "❌"));

    System.out.println();
    System.out.println("=== 20. Đáo hạn: tất toán 70 triệu còn lại → nhận gốc + lãi 6%/năm trên 70 triệu ===");
    System.out.println("before: partial=" + partial.getBalance() + ", settled=" + partial.isSettled());
    long finalPayout = partial.settle(maturity);
    System.out.println("after : payout=" + finalPayout + ", partial=" + partial.getBalance() + ", settled=" + partial.isSettled());
    System.out.println("expected: payout=72094246, partial=0, settled=true "
            + (finalPayout == 72_094_246 && partial.getBalance() == 0 && partial.isSettled() ? "✅" : "❌"));
  }
}
