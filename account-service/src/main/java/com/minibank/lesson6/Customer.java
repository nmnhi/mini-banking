package com.minibank.lesson6;

public class Customer {
  private final String email;
  private final String phone;
  private String name;

  public Customer(String email, String phone, String name) {
    requireValidEmail(email);
    requireValidName(name);
    requireValidPhone(phone);

    this.email = email;
    this.phone = phone;
    this.name = name;
  }

  public String getEmail() {
    return email;
  }

  public String getPhone() {
    return phone;
  }

  public String getName() {
    return name;
  }

  public void updateName(String name) {
    requireValidName(name);
    this.name = name;
  }

  private void requireValidEmail(String email) {
    if (email == null || email.isBlank()) {
      throw new IllegalArgumentException("Email cannot be null or blank");
    }
  }

  private void requireValidName(String name) {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Name cannot be null or blank");
    }
  }

  private void requireValidPhone(String phone) {
    if (phone == null || phone.isBlank()) {
      throw new IllegalArgumentException("Phone cannot be null or blank");
    }
  }
}
