package com.example.easyvocab;

import com.example.easyvocab.auth.PasswordUtils;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/**
 * Kiểm tra hàm tạo salt, băm mật khẩu và xác minh mật khẩu.
 */
public class PasswordUtilsTest {
    @Test
    public void hashAndVerify_worksCorrectly() {
        String salt1 = PasswordUtils.generateSalt();
        String salt2 = PasswordUtils.generateSalt();
        assertNotEquals(salt1, salt2);

        String hash = PasswordUtils.hashPassword("MatKhau123", salt1);
        assertTrue(PasswordUtils.verifyPassword("MatKhau123", salt1, hash));
        assertFalse(PasswordUtils.verifyPassword("SaiMatKhau", salt1, hash));
    }
}
