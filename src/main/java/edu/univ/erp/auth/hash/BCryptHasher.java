package edu.univ.erp.auth.hash;

// Requires jBCrypt dependency in pom.xml:
// <dependency>
//     <groupId>org.mindrot</groupId>
//     <artifactId>jbcrypt</artifactId>
//     <version>0.4</version>
// </dependency>
import org.mindrot.jbcrypt.BCrypt;

public class BCryptHasher implements PasswordHasher {

    @Override
    public String hashPassword(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt());
    }

    @Override
    public boolean checkPassword(String rawPassword, String storedHash) {
        if (storedHash == null || !storedHash.startsWith("$2a$")) {
            return false; // Invalid or empty hash
        }
        return BCrypt.checkpw(rawPassword, storedHash);
    }
}