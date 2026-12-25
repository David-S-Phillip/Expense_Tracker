package za.co.gabos.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The hashed output of every password is random theres no way we can predict a expected outcome
 * But the behaviour is the same ?
 * What do we mean by behaviour?
 * We take in a String, after we call the hash method the String first recieves a salt and then becomes hashed
 * Test if the String is a hashed valued -- type not the exact values
 */
public class PasswordHasherTest {

    /**
     * Tests where the String changes value after calling the hash method
     */
    @Test
    void hashShouldNotEqualPlainPassword(){
        String plainPassword = "mySecret123";
        String hashed = PasswordHasher.hash(plainPassword);

        assertNotEquals(plainPassword, hashed);
        assertTrue(hashed.startsWith("$2a$"));
    }

    /**
     * Since we add the salt at the beginning or the end no 2 passwords after hashing should be the same
     */
    @Test
    void hashingSamePasswordTwiceShouldProduceDifferentHashes() {
        String plain = "mySecret123";
        String hash1 = PasswordHasher.hash(plain);
        String hash2 = PasswordHasher.hash(plain);

        // Proves a unique random salt is generated each time
        assertNotEquals(hash1, hash2);
    }

    /**
     * Testing if the correct password tested against the hashed password returns a true
     */
    @Test
    void verificationShouldReturnTrueForCorrectPassword() {
        String plain = "mySecret123";
        String hashed = PasswordHasher.hash(plain);

        assertTrue(PasswordHasher.verification(plain, hashed));
    }

    /**
     * Testing if incorrect password is inputed and tested.
     */
    @Test
    void verificationShouldReturnFalseForWrongPassword() {
        String hashed = PasswordHasher.hash("mySecret123");

        assertFalse(PasswordHasher.verification("wrongPassword", hashed));
    }


}
