package Util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;


public class PasswordUtil {

    public static String hashPassword(String password) {
        try {
            SecureRandom random = new SecureRandom();
            byte[] salt = new byte[16];
            random.nextBytes(salt);
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    public static boolean verifyPassword(String plainPassword, String storedHash) {
        try {
            if (storedHash == null) return false;
            String[] parts = storedHash.split(":");
            if (parts.length != 2) {
                return plainPassword.equals(storedHash);
            }
            byte[] salt;
            byte[] expectedHash;
            try {
                salt = Base64.getDecoder().decode(parts[0]);
                expectedHash = Base64.getDecoder().decode(parts[1]);
            } catch (IllegalArgumentException e) {
                return plainPassword.equals(storedHash);
            }
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] actualHash = md.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            return Arrays.equals(expectedHash, actualHash);
        } catch (Exception e) {
            return plainPassword.equals(storedHash);
        }
    }
}
