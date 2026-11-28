package com.loopin.identity_service.security;

import java.security.SecureRandom;
import java.util.Base64;

public class GenerateJwtSecret {

    public static void main(String[] args) {

        // Generate 256-bit (32-byte) cryptographically secure key
        byte[] secretKey = new byte[32];

        SecureRandom secureRandom = new SecureRandom();
        secureRandom.nextBytes(secretKey);

        // Convert the key into Base64 format
        String base64Secret = Base64.getEncoder()
                .encodeToString(secretKey);

        System.out.println("Generated JWT Secret Key:");
        System.out.println(base64Secret);
    }
}
