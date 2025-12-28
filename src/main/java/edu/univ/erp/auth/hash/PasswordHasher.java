package edu.univ.erp.auth.hash;

public interface PasswordHasher {
    String hashPassword(String rawPassword);
    boolean checkPassword(String rawPassword, String storedHash);
}