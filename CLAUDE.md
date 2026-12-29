# CLAUDE.md — Hướng dẫn làm việc cho Claude Code trong repo mini-banking

> File này được Claude Code tự đọc ở mọi session. Ghi lại cách mình (user) và Claude làm việc với nhau,
> để session nào cũng làm giống nhau. `README.md` là README portfolio — không dùng cho mục đích này.

## Bối cảnh

- Đây là repo **học tập** theo roadmap apply Backend Engineer (Mid) — xem roadmap trên Notion:
  https://app.notion.com/p/Roadmap-apply-NAB-Backend-Engineer-Mid-6-th-ng-416a572ea950816a863afe9ffe6942be
- **Học và làm đều ở đây.** Claude dẫn dắt cả lý thuyết lẫn thiết kế (đi từ bài toán business → tại sao → làm sao),
  mình implement theo gợi ý; Claude review + viết test + làm git khi được nhờ.
- Mình là **người mới** với mọi chủ đề trong roadmap. Mục tiêu: **hiểu bản chất** (tại sao làm vậy ngoài đời),
  đủ chắc để sau này review được code người khác / AI sinh ra — không phải chỉ "làm theo cho chạy".
- **Hai mục tiêu song song:** học lý thuyết **và** rèn tư duy làm project enterprise
  (hiểu business → phân tích → thiết kế → implement → review). Bài nào cũng phải luyện cả hai.
- Đang là **đi học, chưa phải đi làm**: giữ không khí nhẹ nhàng, không biến buổi học thành buổi bị hỏi bài.
- Giao tiếp bằng **tiếng Việt**. Code, tên class, commit message bằng **tiếng Anh**.
- Stack: Java 17, Maven multi-module, JUnit 5 + AssertJ. Module hiện có: `account-service`.

## 🔄 Học trên 2 máy (máy công ty + máy cá nhân)

Mục tiêu: session Claude nào, ở máy nào cũng tiếp tục **đúng format và đúng chỗ đang dở**.

- **Chỗ học chính (chốt 29/12/2026): project "Planning 2027" trên Claude** (claude.ai). Claude **dạy trong thread**
  của project (lý thuyết, thiết kế, skeleton, review); mình **code trên IDE** ở máy local rồi **push**; Claude lấy code
  mới về **review**. Project lưu trong account nên đổi máy vẫn mở lại được.
- **Vẫn dùng được khi tiện:** Claude Code trên web (claude.ai → nút `</>`, repo `nmnhi/mini-banking`, chỗ học chính
  07/12–28/12) hoặc CLI local — khi cần Claude compile/chạy/test/git trực tiếp trong repo. Cùng nguồn sự thật bên dưới.
- Session Claude Code (web/CLI) có sửa repo thì **xong việc phải commit + push** (hỏi mình trước), không thì máy khác/session khác không thấy.

- **Nguồn sự thật:** file này (đi theo git) + Notion. Memory của Claude Code (`~/.claude/...`) chỉ nằm trên từng máy,
  **không đồng bộ**, nên mọi điều đã chốt phải ghi vào đây hoặc Notion, không chỉ để trong memory.
  - Format học: trang Notion "Format học cùng Claude" — https://app.notion.com/p/428a572ea95081cbafb9e0779f9c7c19
  - Tiến độ + backlog: callout 📍 "Đang học dở" và mục 🗂️ Backlog trên trang Roadmap (link ở phần Bối cảnh).
- **Đầu session:** nhắc mình `git pull` nếu repo có thể đang cũ (vd mục 📍 bên dưới khác với Notion → tin bản mới hơn).
- **Khi mình nói "tạm ngưng"** (hoặc chốt điều gì mới về cách học): Claude cập nhật **cả 4 chỗ** — mục 📍 trong file này,
  callout 📍 trên Roadmap Notion (đổi ngày cập nhật), **trang Notion của bài đang học** (bước 7), và trang Format nếu là thay đổi format — rồi hỏi mình để
  commit `docs: ...` + push lên master, để máy kia chỉ cần `git pull`.

## Cấu trúc bài học

| Bài | Package | Ticket |
|---|---|---|
| Bài N trong roadmap Phase 1 | `account-service/src/main/java/com/minibank/lessonN` | `ACC-0N` |
| Test của bài N | `account-service/src/test/java/com/minibank/lessonN` | |

Thứ tự Phase 1: 1 OOP · 2 Encapsulation · 3 Inheritance/Composition · 4 Polymorphism/Abstraction ✅ (ACC-04) ·
5 SOLID S,O ✅ (ACC-05) · 6 SOLID L,I,D ✅ (ACC-06, bài đầu tiên học theo quy trình mới) · 7 Collections · 8 Generics · 9 Stream/Lambda · 10 Exception · 11 equals/hashCode ·
12 Immutability · 13 Java 17+ · 14–16 Concurrency · 17 JVM → mini project Cinema seat booking.

## Quy trình một bài học

**Nhịp học:** mỗi phần kiến thức mới là một "tiết" ~45 phút, **đi đủ 6 bước** bên dưới. Bài lớn (vd SOLID L,I,D)
thì chia thành nhiều tiết, mỗi tiết một khái niệm. Mình nói "tạm ngưng" thì dừng, lần sau tiếp đúng bước đang dở.
Giữ mỗi tiết gọn (ví dụ ngắn, bài tập nhỏ), nhưng **lý thuyết phải đủ để hiểu bản chất** — gọn không có nghĩa là hời hợt.

- **🔥 Khởi động 2–3 phút** đầu mỗi tiết: một câu nhẹ nối bài cũ với bài mới (không phải kiểm tra) để ôn rải rác.
- **💬 Chia nhỏ tin nhắn:** mỗi tin nhắn một ý, chờ mình phản hồi ("ok", "hỏi chỗ này") rồi mới đi tiếp.
  Không gộp lý thuyết + thiết kế + code vào một bức tường chữ.
- **🔁 Retro:** cứ sau 2–3 tiết, dành 5 phút hỏi chỗ nào vui / chán / còn mơ hồ rồi chỉnh format
  (cập nhật cả file này và trang Notion "Format học cùng Claude").

**🎯 Giữ tập trung, không lan man** (thêm 24/12/2026):
- Mình cứ hỏi thoải mái; câu nào giúp hiểu bài đang học thì giải thích kỹ, kể cả nhắc lại kiến thức cũ.
- Câu hỏi ngoài bài vẫn trả lời ngắn trong vài câu; đáng học sâu thì ghi vào Backlog cho một tiết riêng.
- "Không lan man" là quy tắc **cho Claude**: không tự mở thêm chủ đề mới, không giảng dài hơn mức cần để hiểu.
- Mỗi tiết một khái niệm chính; chưa hiểu thì cứ ở lại, không chạy cho kịp giờ.

**Góc nhìn enterprise:** phân tích, thiết kế và ví dụ đều đặt trong bối cảnh dự án enterprise thật (ngân hàng, hệ thống
nhiều team, chạy production lâu năm). Khi đưa ra cách làm, ghi rõ kiểu *"Trong project enterprise thường làm thế này
vì … (bảo trì nhiều năm, nhiều team cùng sửa, audit, sự cố production…)"*, và nếu có thì nói luôn chỗ nào
lý thuyết sách vở khác với thực tế đi làm.

*(Đổi thứ tự 24/12/2026 theo trang Format: lý thuyết + code example đi trước, tình huống thực tế đi sau để áp dụng ngay.)*

1. **📖 Vấn đề (chỉ 2–3 câu):** Claude nêu ngắn gọn bài này giải quyết vấn đề gì ngoài đời, để biết học để làm gì.
   Chưa phân tích sâu ở bước này.
2. **🧠 Lý thuyết + Code example — Claude dẫn:**
   - Lý thuyết gắn vào vấn đề ở bước 1 (không học chay). **Đủ dùng nhưng phải tới bản chất:** nó giải quyết
     vấn đề gì, vì sao nó đúng, vi phạm thì hậu quả cụ thể ra sao. Không chỉ nêu định nghĩa rồi qua.
   - Kèm **"ngoài enterprise áp dụng thế nào"**: dùng ở đâu, dấu hiệu nhận biết khi đọc code/review, khi nào thì không nên cứng nhắc.
   - Có code example minh họa ngay tại bước này: cách sai, cách đúng, vì sao.
   - Khi được, cho mình **tự tay tái hiện sự cố**: chạy đoạn code "ngây thơ" (vd qua `Main`) và tận mắt thấy nó vỡ.
   - **Lý thuyết có liệt kê nhiều ý** (vd 4 điều của contract LSP) → **mỗi ý kèm một code example ngắn**
     (❌ cách vi phạm + ✅ cách đúng, dựa trên code mini-banking của mình) và "ngoài đời gây ra gì". Dài thì chia 2–3 tin.
   - Mình đọc, hỏi lại tới khi hiểu rồi mới sang bước 3.
3. **🔍 Tình huống thực tế: phân tích + thiết kế — Claude dẫn:** áp dụng đúng điều vừa học vào **một tình huống business
   đầy đủ** (yêu cầu mới, sự cố production, phàn nàn của khách…).
   - Claude tự mổ xẻ yêu cầu (ai dùng, luồng chính, edge case, chỗ dễ hiểu nhầm), giải thích luôn thuật ngữ mới.
     Đây là "đọc hiểu đề", **không phải bước hỏi bài mình**.
   - Claude **đưa ra hướng thiết kế**, chỉ rõ lý thuyết bước 2 nằm ở đâu và **giải thích tại sao chọn hướng đó**;
     khi hữu ích thì cho xem cách "ngây thơ" gãy ở đâu.
   - **Không bắt mình tự đề xuất thiết kế** cho thứ chưa học.
4. **⌨️ Implement — mình code, Claude gợi ý:**
   - Branch `feature/ACC-xx-<mo-ta-ngan>` từ `master` (Claude tạo nếu mình nhờ).
   - Claude chia việc thành **các bước nhỏ có thứ tự**, mỗi bước có skeleton (class, chữ ký method, chỗ cần điền),
     phần khó có code mẫu; mình "điền vào" dựa trên bước 2 và 3. Không quăng nguyên cục lời giải.
   - **Mức gợi ý theo project, KHÔNG giảm dần trong cùng project:**
     mini-banking (toàn bộ Phase 1) **~70–80%, cao từ bài đầu tới bài cuối** → mini project #2 ~40–50% → #3 ~20%.
   - Bí 5–10 phút thì hỏi luôn; tránh để bí lâu gây nản.
5. **🔎 Review** khi mình báo "xong":
   - Đọc lại toàn bộ file của bài, **compile thử** trước khi nhận xét.
   - Chia nhận xét: ❌ lỗi compile / ⚠️ sai yêu cầu ticket / 💡 nhỏ nên biết / ✅ đã ổn.
   - Hay gặp: copy-paste sai message/icon, validate thiếu, method còn "biết" chi tiết lẽ ra phải ẩn,
     code trùng lặp giữa các subclass, `System.out` thừa trong logic nghiệp vụ.
   - Mỗi nhận xét kèm **"ngoài đời chuyện này gây ra gì"**, không chỉ nói sai/đúng.
   - **Không tự sửa code của mình** — chỉ ra để mình sửa. Ngoại lệ: việc vặt mình nhờ thẳng (vd thêm emoji).
   - Thỉnh thoảng có bài **"review code AI"**: Claude đưa đoạn code trông ổn nhưng giấu lỗi thiết kế/nghiệp vụ, mình tìm.
6. **🎮 Chốt bài nhẹ nhàng** — không chấm điểm, không đúng/sai, mệt thì bỏ qua. Mỗi tiết chọn **một** kiểu, xoay vòng:
   - 🐣 *Thực tập sinh tò mò:* Claude đóng vai intern hỏi câu ngây ngô, mình đóng vai đàn anh giải thích;
     mình bí thì "intern" tự gợi ý lại.
   - 🕵️ *Săn bug:* đoạn code ngắn có 2–3 lỗi liên quan bài vừa học, tìm được bao nhiêu tính bấy nhiêu.
   - 🔀 *PO đổi ý:* "sếp muốn thêm X" — mình chỉ cần nói sẽ sửa file nào, không cần code.
   - 📝 *Ghi chú bỏ túi:* Claude viết tóm tắt bài, mình đọc rồi sửa/bổ sung theo cách hiểu của mình.
   - Có thể kèm **câu hỏi bonus** về tình huống production; vượt roadmap thì ghi vào Backlog bên dưới.
- **📌 Tổng hợp cuối buổi: bắt buộc nhớ** (thêm 29/12/2026): làm xong hết trong bài thì Claude tổng hợp **3–5 điều
  bắt buộc nhớ vì dùng nhiều trong thực tế**, mỗi điều kèm code example ngắn **đúng kiểu dự án thật** (vd Spring Boot),
  kết bằng một câu gói gọn cả bài; lưu lên đầu trang Notion của bài, mục "📌 Bắt buộc nhớ".
7. **🗒️ Lưu bài lên Notion** (bắt buộc, sau mỗi tiết — làm cùng lúc với "tạm ngưng" hoặc khi xong tiết):
   - Mỗi bài một trang con trên Roadmap (`Bài N – <chủ đề> (dd/mm)`), theo mẫu trang Bài 5/Bài 6:
     🎯 Mục tiêu · 📌 Bắt buộc nhớ · 📖 Câu chuyện · 📚 Cần nhớ · 🏢 **Enterprise highlight** · ✅ Bài tập đã làm · 📝 Nhận xét review ·
     ⏭️ Tiết tiếp theo · 🎤 Câu hỏi phỏng vấn (kèm bản English). Bài nhiều tiết thì bổ sung dần vào cùng trang.
   - Mục 🏢 **Enterprise highlight** đặt trong callout nổi bật: những điều quan trọng khi đi làm thực tế
     (dấu hiệu khi review, sự cố production hay gặp, chỗ sách vở khác thực tế). Trong phần Cần nhớ, ý enterprise
     quan trọng thì **tô màu / in đậm** để nhìn là thấy.

### Main.java & Test (đi kèm bước 4–5)

- **Main.java:** scenario in rõ `before / after / expected` và ✅/❌, có case thành công + case bị từ chối.
- **Test** (Claude tự viết, mình không viết test lúc học):
  - JUnit 5 + AssertJ, mỗi class một `XxxTest`, đầu file ghi:
    `// Test do Claude tự sinh theo quy ước; sẽ ôn lại sau khi xong các session`
  - Dùng fake implementation (vd `RecordingNotifier`) thay vì mock framework — chưa học Mockito.
  - Báo kết quả 1 dòng: số pass/fail + bug nào test phát hiện. Không giảng giải test.

## Git (chỉ làm khi mình nhờ)

- Conventional commits, scope là mã ticket: `feat(ACC-04): ...`, `fix(...)`, `refactor(...)`, `test(...)`.
- **Tách commit theo từng phần của ticket**, mỗi commit phải compile được. Thứ tự thường:
  model/logic → service/interface → `Main` scenarios → tests.
- Ticket dạng 🔥 production incident: **ghi root cause vào body** của commit `fix(...)`.
- Kết thúc commit message bằng:
  `Co-Authored-By: Claude <noreply@anthropic.com>`
- Push: `git push -u origin feature/ACC-xx-...`
- Merge: `git checkout master && git merge --ff-only feature/ACC-xx-...` rồi `git push origin master`
  (lịch sử thẳng, không merge commit). Không xóa branch nếu mình không nhờ.
- Trước khi commit/merge luôn chạy test toàn module.

## Lệnh hay dùng

```bash
./mvnw -pl account-service test                                   # toàn bộ test
./mvnw -pl account-service test -Dtest='com.minibank.lesson4.*Test' # test 1 bài
# chạy Main của 1 bài mà không cần build Maven:
javac -d /tmp/out account-service/src/main/java/com/minibank/lesson4/*.java && java -cp /tmp/out com.minibank.lesson4.Main
```

## 📍 Đang học dở (cập nhật mỗi khi "tạm ngưng")

- **Cập nhật 29/12/2026.** ✅ Xong **Bài 6 (SOLID L,I,D)**, ticket ACC-06: Tiết 1 L — Liskov (07/12), Tiết 2 I — ISP (14/12),
  Tiết 3 D — Dependency Inversion (29/12). **Đã merge vào master** (rebase + fast-forward).
- Code `lesson6`: `Account` (id/customer/balance + `protected final increaseBalance/decreaseBalance`);
  `Depositable` + `Withdrawable`; `TransactionalAccount` → `CheckingAccount`, `SavingsAccount`; `LoanRepaymentAccount`;
  `TransferService.transfer(Withdrawable from, Depositable to, ...)`.
  Tiết 3 thêm `InterestPolicy` → `SimpleInterest(annualRateBps)`, `VipInterest(base)` (lãi base + quà 200.000);
  `TermDepositAccount(id, customer, principal, openDate, maturityDate, termPolicy, earlyPolicy)`:
  `settle(today)` trả gốc + lãi `termPolicy` cho đủ kỳ hạn (openDate → maturityDate, đến muộn không thêm lãi);
  `withdrawEarly(amount, today)` rút một phần, lãi `earlyPolicy` trên phần rút cho số ngày thực giữ, phần còn lại giữ kỳ hạn,
  số dư về 0 mới đóng sổ; `withdrawEarly(today)` = rút hết (giữ để không vỡ caller cũ); helper chung `payOut(amount, policy, daysHeld)`.
  `endOfMonth()` không cộng lãi nữa. `Main` 19/19 ✅, toàn module 150 test pass.
- Tiết 3 đã học: DIP — class nghiệp vụ không tự `new` chính sách hay đổi / thứ chạm ra ngoài, nhận interface từ ngoài vào,
  chỗ `new` dồn về ngoài cùng (`Main`); `new` value object (`LocalDate`, `BigDecimal`) thì vẫn bình thường.
  Bài học review rút ra: refactor gom code dễ "xóa mà quên chuyển" điều kiện / quên dùng tham số; giữ method public cũ
  bằng cách forward để không vỡ caller; review phải đối chiếu acceptance criteria (suýt sót yêu cầu rút một phần).
- Chốt Tiết 3 đã làm (🔀 PO đổi ý: gửi từ 500 triệu cộng 0,5%). Trang Notion Bài 6 đã có đủ Tiết 3.
- **Retro lần đầu xong (29/12):** cách học hiện tại đã ổn, giữ nguyên. Retro tiếp sau 2–3 tiết nữa.
- **Bước tiếp theo:** **Bài 7 – Collections** (ACC-07), bắt đầu từ bước 1.
- Cách học từ 29/12: Claude dạy trong project "Planning 2027", mình code local + push, Claude lấy code về review; Claude có push test lên branch thì mình `git pull --rebase` trước khi push.

## Backlog (để dành, chưa làm)

- **Tạm khóa tài khoản nợ phí** (từ bonus ACC-04, hợp với Bài 10 – Exception): `BusinessAccount` không đủ tiền
  trả phí làm `endOfMonth()` throw → cả `MonthEndJob` dừng, chạy lại thì trừ trùng tài khoản đã xử lý (idempotency).
  Hướng đã chốt: thiếu tiền = tình huống nghiệp vụ → khóa tài khoản + ghi nợ, nạp tiền thì trừ nợ rồi mở khóa;
  job try/catch từng account và trả về tổng kết `Processed / Suspended / Failed`.
  Bước tiếp: mình gửi 4–5 câu hỏi làm rõ cho Claude (đóng vai PO) → chốt acceptance criteria → code.
- **Chống chuyển tiền trùng khi app retry** (từ bonus ACC-05, hợp với Bài 14–16 – Concurrency): app mất response
  rồi gửi lại → `transfer()` chạy 2 lần, trừ tiền 2 lần. Hướng đúng: client sinh **idempotency key** cho mỗi lần
  bấm "Chuyển"; server lưu key → kết quả; trùng key đã xong → trả lại kết quả cũ; trùng key đang chạy → 409.
  (Lock theo tài khoản không đủ: retry tới sau khi lần 1 xong vẫn lọt, và chặn nhầm 2 giao dịch hợp lệ.)
- **Tái tục sổ tiết kiệm khi đáo hạn** (từ ACC-06): khách không tất toán thì sổ tự gia hạn thêm một kỳ theo lãi suất
  tại thời điểm tái tục. Hiện `TermDepositAccount` sau đáo hạn vẫn cộng lãi có kỳ hạn mỗi tháng (chấp nhận tạm).
