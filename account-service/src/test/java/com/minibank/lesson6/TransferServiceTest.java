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
}
