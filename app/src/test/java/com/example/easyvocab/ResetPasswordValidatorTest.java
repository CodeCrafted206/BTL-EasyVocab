package com.example.easyvocab;

import com.example.easyvocab.auth.ResetPasswordValidator;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class ResetPasswordValidatorTest {

    @Test
    public void validate_rejectsMissingUsername() {
        assertEquals("Vui lòng nhập tên đăng nhập",
                ResetPasswordValidator.validate("", "1234", "secret", "secret"));
    }

    @Test
    public void validate_rejectsMissingFavoriteNumber() {
        assertEquals("Vui lòng nhập con số yêu thích",
                ResetPasswordValidator.validate("user", "", "secret", "secret"));
    }

    @Test
    public void validate_rejectsShortFavoriteNumber() {
        assertEquals("Con số yêu thích phải gồm ít nhất 4 chữ số",
                ResetPasswordValidator.validate("user", "123", "secret", "secret"));
    }

    @Test
    public void validate_rejectsNonDigitFavoriteNumber() {
        assertEquals("Con số yêu thích phải gồm ít nhất 4 chữ số",
                ResetPasswordValidator.validate("user", "abcd", "secret", "secret"));
    }

    @Test
    public void validate_rejectsShortPassword() {
        assertEquals("Mật khẩu cần ít nhất 6 ký tự",
                ResetPasswordValidator.validate("user", "1234", "short", "short"));
    }

    @Test
    public void validate_rejectsDifferentPasswords() {
        assertEquals("Mật khẩu nhập lại chưa khớp",
                ResetPasswordValidator.validate("user", "1234", "secret", "different"));
    }

    @Test
    public void validate_acceptsValidValues() {
        assertNull(ResetPasswordValidator.validate("user", "1234", "secret", "secret"));
        assertNull(ResetPasswordValidator.validate("user", "0123", "secret", "secret"));
    }
}
