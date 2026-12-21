package com.invoiceguard;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import com.invoiceguard.util.FileHashUtil;

class FileHashUtilTest {

    @Test
    void shouldGenerateCorrectSHA256Hash() {

        // Arrange
        byte[] content =
                "hello".getBytes(StandardCharsets.UTF_8);

        String expected =
            "2cf24dba5fb0a30e26e83b2ac5b9e29e"
            + "1b161e5c1fa7425e73043362938b9824";

        // Act
        String actual =
                FileHashUtil.generateSHA256(content);

        // Assert
        assertEquals(expected, actual);
    }

    @Test
    void sameContentShouldProduceSameHash() {

        byte[] first = {1, 2, 3};

        byte[] second = {1, 2, 3};

        assertEquals(
                FileHashUtil.generateSHA256(first),
                FileHashUtil.generateSHA256(second)
        );
    }

    @Test
    void differentContentShouldProduceDifferentHash() {

        byte[] first = {1, 2, 3};

        byte[] second = {1, 2, 4};

        assertNotEquals(
                FileHashUtil.generateSHA256(first),
                FileHashUtil.generateSHA256(second)
        );
    }

    @Test
    void hashShouldContain64HexadecimalCharacters() {

        String hash =
                FileHashUtil.generateSHA256(
                        new byte[]{1, 2, 3}
                );

        assertEquals(64, hash.length());

        assertTrue(hash.matches("[a-f0-9]{64}"));
    }
}