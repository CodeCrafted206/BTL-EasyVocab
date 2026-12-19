package com.example.easyvocab.auth;

/** Kiểm tra dữ liệu đầu vào của màn hình đặt lại mật khẩu. */
public final class ResetPasswordValidator {
    private ResetPasswordValidator() {
    }

    public static String validate(String username, String favoriteNumber,
                                  String password, String confirmation) {
        if (isBlank(username) || isBlank(favoriteNumber) || isBlank(password)
                || isBlank(confirmation)) {
            return "Vui lòng nhập đầy đủ thông tin";
        }
        if (password.length() < 6) {
            return "Mật khẩu cần ít nhất 6 ký tự";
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
