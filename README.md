# 📱 EasyVocab - Ứng Dụng Học Từ Vựng Tiếng Anh Bằng Flashcard

**EasyVocab** là ứng dụng Android native hỗ trợ học từ vựng tiếng Anh hiệu quả thông qua thẻ ghi nhớ (Flashcard) 3D, bài kiểm tra trắc nghiệm thông minh và hệ thống theo dõi tiến độ chi tiết. Dự án được thiết kế theo phong cách giao diện Material Design 3 hiện đại, tối ưu cho người dùng và tuân thủ các quy chuẩn lập trình Android Java.

---

## 🌟 Tính Năng Nổi Bật

### 🔐 1. Quản Lý Tài Khoản & Bảo Mật (Auth & Security)
* **Đăng ký tài khoản**: Nhập Tên đăng nhập (duy nhất, không phân biệt hoa/thường), Tuổi, Mật khẩu (tối thiểu 6 ký tự) và Con số yêu thích (tối thiểu 4 chữ số).
* **Đăng nhập hệ thống**: Xác thực mật khẩu được băm an toàn (`PBKDF2WithHmacSHA256` + `Salt` ngẫu nhiên). Lưu phiên làm việc tự động qua `SharedPreferences`.
* **Quên / Đặt lại mật khẩu**: Xác minh thông qua Tên đăng nhập và Con số yêu thích.
* **Cơ chế chống dò mật khẩu**:
  * Nhập sai con số yêu thích quá **5 lần** ➔ Khóa chức năng khôi phục trong **15 phút**.
  * Tự động mở khóa và reset bộ đếm khi hết 15 phút.
  * Thông báo chi tiết số lần thử còn lại (`X/5 lần thử`).

### 📚 2. Quản Lý Bộ Từ Vựng (Deck Management)
* **Phân quyền dữ liệu theo người dùng**: Mỗi tài khoản chỉ xem và quản lý bộ từ của riêng mình (`user_id`).
* **Thêm / Sửa / Xóa bộ từ**: Nhập tên, mô tả và xem tiến độ hoàn thành theo từng bộ.
* **Tìm kiếm bộ từ**: Tìm kiếm nhanh theo tên hoặc mô tả bộ từ.
* **Xóa liên hoàn (CASCADE Delete)**: Tự động dọn dẹp các từ vựng và lịch sử kiểm tra liên quan khi xóa bộ từ.

### 🃏 3. Quản Lý Từ Vựng & Học Flashcard 3D
* **Quản lý từ vựng**: Thêm, sửa, xóa từ tiếng Anh, nghĩa tiếng Việt, phiên âm IPA và ví dụ câu.
* **Đánh dấu trạng thái**: Đánh dấu từ **Đã thuộc / Chưa thuộc** và **Yêu thích** ngay trên danh sách.
* **Lật thẻ Flashcard 3D**:
  * Hiệu ứng xoay 3D theo trục Y mượt mà (`150ms`).
  * Mặt trước: **Chỉ hiển thị Từ tiếng Anh** kèm nhãn `ENGLISH`.
  * Mặt sau: Tự động chuyển nhãn `TIẾNG VIỆT`, hiển thị Phiên âm IPA, Nghĩa tiếng Việt và Ví dụ câu.
  * Đổi động màu sắc Chip trạng thái (*Xanh lá* cho *Đã thuộc*, *Cam* cho *Chưa thuộc*).
  * Chống lỗi bấm quá nhanh bằng cờ khóa animation.

### 📝 4. Kiểm Tra Trắc Nghiệm (Quiz & Scoring)
* **Kiểm tra điều kiện bắt buộc**: Chỉ cho phép làm bài khi bộ từ có **tối thiểu 4 từ có nghĩa tiếng Việt khác nhau**.
* **Tạo câu hỏi tự động**: 1 đáp án đúng + 3 đáp án sai ngẫu nhiên không trùng nghĩa.
* **Chuẩn hóa chuỗi so sánh**: Loại bỏ lỗi trùng đáp án do khoảng trắng thừa hay chữ hoa/thường (`normalize`).
* **Phản hồi trực quan**: Đổi màu xanh lá cho đáp án đúng (`✓ Chính xác!`) và màu đỏ hồng cho đáp án sai (`✕ Chưa đúng!`).
* **Thang điểm 10**: Chấm điểm tự động và lưu lịch sử làm bài vào cơ sở dữ liệu.

### 📊 5. Kết Quả & Thống Kê Học Tập (Statistics)
* **Màn hình Kết quả Kiểm tra**:
  * Hiển thị điểm số theo thang điểm 10 (`7.5 đ`, `10.0 đ`...).
  * Chip đánh giá tự động đổi màu (*Rất tốt! 🎉*, *Khá tốt! 👍*, *Cố gắng hơn nhé! 💪*).
  * Thẻ chi tiết câu trả lời đúng / sai.
* **Thống kê Học tập tổng quan**:
  * Thẻ tổng quan số từ vựng kèm % hoàn thành.
  * 3 Thẻ chỉ số màu sắc sinh động: **✓ Đã học**, **○ Chưa học**, **♥ Yêu thích**.
  * Bảng kết quả Quiz 3 cột: Bài đã làm, Điểm cao nhất, Điểm trung bình.
  * Tiến độ hoàn thành chi tiết của từng bộ từ và Lịch sử Quiz gần đây.

---

## 🛠️ Công Nghệ Sử Dụng

* **Ngôn ngữ**: Java 21
* **Kiến trúc Android**: Android Native (Activities, ViewBinding/XML Layouts, BaseActivity, NavigationHelper)
* **Giao diện (UI/UX)**: Material Design 3 (MaterialCardView, MaterialButton, TextInputLayout, ScrollView, ColorStateList)
* **Cơ sở dữ liệu**: SQLite (`DatabaseHelper.java` - `SQLiteOpenHelper`)
* **Lưu trữ phiên**: `SharedPreferences` (`SessionManager.java`)
* **Kiểm thử tự động**: JUnit 4 (`ResetPasswordValidatorTest.java` - **100% Passed**)

---

## 📂 Cấu Trúc Dự Án

```
EasyVocab/
├── app/src/main/
│   ├── java/com/example/easyvocab/
│   │   ├── auth/
│   │   │   ├── LoginActivity.java          # Màn hình Đăng nhập
│   │   │   ├── RegisterActivity.java       # Màn hình Đăng ký
│   │   │   ├── ResetPasswordActivity.java  # Màn hình Quên/Đặt lại mật khẩu
│   │   │   ├── ResetPasswordValidator.java # Kiểm tra hợp lệ dữ liệu khôi phục
│   │   │   ├── PasswordUtils.java          # Mã hóa băm PBKDF2 & tạo Salt
│   │   │   └── SessionManager.java         # Quản lý phiên đăng nhập SharedPreferences
│   │   ├── database/
│   │   │   └── DatabaseHelper.java         # Quản lý SQLite Database & Queries
│   │   ├── deck/
│   │   │   ├── DeckListActivity.java       # Màn hình Danh sách bộ từ
│   │   │   ├── DeckDetailActivity.java     # Màn hình Chi tiết bộ từ
│   │   │   └── AddEditDeckActivity.java    # Thêm/Sửa bộ từ
│   │   ├── flashcard/
│   │   │   ├── FlashcardActivity.java      # Màn hình Học Flashcard 3D
│   │   │   └── AddEditWordActivity.java    # Thêm/Sửa từ vựng
│   │   ├── quiz/
│   │   │   ├── QuizActivity.java           # Màn hình Kiểm tra trắc nghiệm
│   │   │   ├── ResultActivity.java         # Màn hình Kết quả kiểm tra
│   │   │   └── StatisticsActivity.java     # Màn hình Thống kê học tập
│   │   ├── model/                          # Các lớp đối tượng dữ liệu
│   │   │   ├── User.java
│   │   │   ├── Deck.java
│   │   │   ├── Flashcard.java
│   │   │   └── StudySession.java
│   │   ├── BaseActivity.java               # Activity cơ sở xử lý WindowInsets
│   │   ├── NavigationHelper.java           # Điều hướng Bottom Navigation Bar
│   │   └── MainActivity.java               # Màn hình Trang chủ
│   └── res/
│       ├── layout/                         # Màn hình XML & Items
│       ├── drawable/                       # Shapes, Backgrounds & Logos
│       └── values/                         # Colors, Styles & Themes
└── app/src/test/java/com/example/easyvocab/
    └── ResetPasswordValidatorTest.java     # Unit Tests kiểm tra khôi phục mật khẩu
```

---

## 🚀 Hướng Dẫn Cài Đặt & Chạy Dự Án

1. **Clone Repository**:
   ```bash
   git clone https://github.com/CodeCrafted206/BTL-EasyVocab.git
   ```
2. **Mở dự án trong Android Studio**:
   * Chọn `File` -> `Open...` -> Trỏ tới thư mục `BTL-EasyVocab`.
3. **Đồng bộ Gradle**:
   * Nhấn `File` -> `Sync Project with Gradle Files`.
4. **Chạy ứng dụng**:
   * Chọn thiết bị giả lập (Emulator) hoặc điện thoại Android thật (Android 8.0 trở lên).
   * Nhấn nút **Run App (▶️)** hoặc dùng tổ hợp phím **`Shift + F10`**.

---

## 🧪 Kiểm Thử Tự Động (Unit Testing)

Chạy các lệnh Unit Test có sẵn trong dự án:
```bash
./gradlew testDebugUnitTest
```
* **Kết quả**: `9 passed, 0 failed` (100% bài test đạt chuẩn).

---

## 📝 Thông Tin Bài Tập Lớn

* **Môn học**: Lập trình Thiết bị Di động (Android)
* **Đề tài**: Ứng dụng Học tiếng Anh bằng Flashcard - **EasyVocab**
* **Ngôn ngữ & Nền tảng**: Java, XML, SQLite, Android Studio
