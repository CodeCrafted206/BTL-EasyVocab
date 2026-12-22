package com.example.easyvocab.auth;

/** Kiểm tra dữ liệu đầu vào của màn hình đặt lại mật khẩu. */
public final class ResetPasswordValidator {
    private ResetPasswordValidator() {
    }

    public static String validate(String username, String favoriteNumber,
                                  String password, String confirmation) {
        if (isBlank(username)) {
            return "Vui lòng nhập tên đăng nhập";
        }
        if (isBlank(favoriteNumber)) {
            return "Vui lòng nhập con số yêu thích";
        }
        if (!favoriteNumber.trim().matches("\\d{4,}")) {
            return "Con số yêu thích phải gồm ít nhất 4 chữ số";
        }
        if (isBlank(password)) {
            return "Vui lòng nhập mật khẩu mới";
        }
        if (password.length() < 6) {
            return "Mật khẩu cần ít nhất 6 ký tự";
        }
        if (isBlank(confirmation)) {
            return "Vui lòng xác nhận mật khẩu mới";
        }
        if (!password.equals(confirmation)) {
            return "Mật khẩu nhập lại chưa khớp";
        }
        return null;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
