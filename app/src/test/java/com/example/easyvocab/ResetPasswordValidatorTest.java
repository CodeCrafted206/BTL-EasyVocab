package com.example.easyvocab;

import com.example.easyvocab.auth.ResetPasswordValidator;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class ResetPasswordValidatorTest {
    @Test
    public void validate_rejectsMissingValues() {
        assertEquals("Vui lòng nhập đầy đủ thông tin",
                ResetPasswordValidator.validate("user", "", "secret", "secret"));
    }

    @Test
    public void validate_rejectsShortPassword() {
        assertEquals("Mật khẩu cần ít nhất 6 ký tự",
                ResetPasswordValidator.validate("user", "7", "short", "short"));
    }

    @Test
    public void validate_rejectsDifferentPasswords() {
        assertEquals("Mật khẩu nhập lại chưa khớp",
                ResetPasswordValidator.validate("user", "7", "secret", "different"));
    }

    @Test
    public void validate_acceptsValidValues() {
        assertNull(ResetPasswordValidator.validate("user", "7", "secret", "secret"));
    }
}
