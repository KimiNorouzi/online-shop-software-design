package org.example.service.security;

import java.security.SecureRandom;
import java.util.HexFormat;

/** Generates codes with a cryptographically strong random number generator. */
public class SecureCodeGenerator implements CodeGenerator {

    private final SecureRandom random = new SecureRandom();

    @Override
    public String digits(int count) {
        StringBuilder code = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }

    @Override
    public String hex(int byteCount) {
        byte[] bytes = new byte[byteCount];
        random.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }
}
