package com.minibank.lesson7;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;

public class ContainsDemo {

  public static void main(String[] args) {
    int n = 100_000;
    System.out.println("List: " + run(new ArrayList<>(), n) + " ms");
    System.out.println("Set : " + run(new HashSet<>(), n) + " ms");
  }

  // Giả lập đọc file n giao dịch, mã nào chưa gặp thì ghi nhớ lại
  static long run(Collection<String> seen, int n) {
    long start = System.currentTimeMillis();
    for (int i = 0; i < n; i++) {
      String txId = "TX" + i;
      if (!seen.contains(txId)) {
        seen.add(txId);
      }
    }
    return System.currentTimeMillis() - start;
  }
}