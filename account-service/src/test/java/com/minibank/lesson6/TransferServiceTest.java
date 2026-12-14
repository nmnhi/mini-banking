package com.minibank.lesson6;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

// Test do Claude tự sinh theo quy ước; sẽ ôn lại sau khi xong các session
class TransferServiceTest {

  private final Customer customer = new Customer("a@minibank.vn", "A", "0901000001");
  private final TransferService service = new TransferService();

  private CheckingAccount checking(String id, long balance) {
    CheckingAccount account = new CheckingAccount(id, customer, 0);
    if (balance > 0) {
      account.deposit(balance);
    }
    return account;
  }

  @Test
  void transfer_movesAmount_senderPaysFee() {
    CheckingAccount from = checking("CHK-1", 10_000_000);
    SavingsAccount to = new SavingsAccount("SAV-1", customer, 50);

    service.transfer(from, to, 2_000_000, 3_300);

    assertThat(from.getBalance()).isEqualTo(7_996_700);
    assertThat(to.getBalance()).isEqualTo(2_000_000);
  }

  @Test
  void transfer_insufficient_rejectedAndBothUnchanged() {
    CheckingAccount from = checking("CHK-1", 1_000_000);
    CheckingAccount to = checking("CHK-2", 0);

    assertThatThrownBy(() -> service.transfer(from, to, 2_000_000, 0))
        .isInstanceOf(IllegalStateException.class);
    assertThat(from.getBalance()).isEqualTo(1_000_000);
    assertThat(to.getBalance()).isZero();
  }

  @Test
  void transfer_nullOrSameAccount_throwsIllegalArgument() {
    CheckingAccount a = checking("CHK-1", 1_000_000);

    assertThatThrownBy(() -> service.transfer(null, a, 1_000, 0)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> service.transfer(a, null, 1_000, 0)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> service.transfer(a, a, 1_000, 0)).isInstanceOf(IllegalArgumentException.class);
    assertThat(a.getBalance()).isEqualTo(1_000_000);
  }

  @Test
  void transfer_intoLoanRepayment_thirdPartyPays_senderPaysFee() {
    Customer mom = new Customer("mom@minibank.vn", "Mom", "0907654321");
    CheckingAccount momChecking = new CheckingAccount("CHK-MOM", mom, 0);
    momChecking.deposit(20_000_000);
    LoanRepaymentAccount loan = new LoanRepaymentAccount("LOAN-1", customer, 8_000_000);

    service.transfer(momChecking, loan, 10_000_000, 3_300);

    assertThat(momChecking.getBalance()).isEqualTo(9_996_700);
    assertThat(loan.getBalance()).isEqualTo(10_000_000);
  }

  @Test
  void transfer_intoLoanRepayment_insufficient_bothUnchanged() {
    CheckingAccount from = checking("CHK-1", 1_000_000);
    LoanRepaymentAccount loan = new LoanRepaymentAccount("LOAN-1", customer, 8_000_000);

    assertThatThrownBy(() -> service.transfer(from, loan, 2_000_000, 0))
        .isInstanceOf(IllegalStateException.class);
    assertThat(from.getBalance()).isEqualTo(1_000_000);
    assertThat(loan.getBalance()).isZero();
  }

  @Test
  void transfer_acceptsAnyDepositableAsDestination() {
    CheckingAccount from = checking("CHK-1", 1_000_000);
    RecordingDepositable to = new RecordingDepositable("ANY-1");

    service.transfer(from, to, 400_000, 0);

    assertThat(to.received).isEqualTo(400_000);
    assertThat(from.getBalance()).isEqualTo(600_000);
  }

  private static class RecordingDepositable implements Depositable {
    private final String id;
    long received;

    RecordingDepositable(String id) {
      this.id = id;
    }

    @Override
    public String getId() {
      return id;
    }

    @Override
    public void deposit(long amount) {
      received += amount;
    }
  }
}
