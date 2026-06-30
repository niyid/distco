package com.techducat.ibedc.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Dual-algorithm password encoder for the Java EE → Spring Boot migration.
 *
 * <p>Legacy passwords were stored as plain SHA-512 hex strings (no salt, no prefix).
 * New passwords are BCrypt-encoded by Spring Security (they begin with "$2a$" or "$2b$").
 *
 * <p>Behaviour at login:
 * <ol>
 *   <li>If the stored hash looks like BCrypt → delegate to the real BCrypt encoder.</li>
 *   <li>Otherwise assume SHA-512 → verify with SHA-512.
 *       If it matches, signal the service to re-hash with BCrypt and persist.</li>
 * </ol>
 *
 * <p><strong>This class is intentionally NOT a Spring bean.</strong>
 * It is used only inside {@link AgentServiceImpl#login} where the service
 * can react to a successful SHA-512 match by persisting the upgraded hash.
 * Register {@code BCryptPasswordEncoder} as the primary {@code PasswordEncoder} bean
 * so all new passwords (registration, reset) are BCrypt from day one.
 */
@Slf4j
@RequiredArgsConstructor
public class Sha512MigrationPasswordEncoder implements PasswordEncoder {

    /** BCrypt hashes always start with this prefix. */
    private static final String BCRYPT_PREFIX = "$2";

    private final PasswordEncoder bcryptEncoder;

    // ── PasswordEncoder contract ─────────────────────────────────────────────

    /**
     * Encodes a new (plain-text) password using BCrypt.
     * Only called for new/reset passwords; never for migration verification.
     */
    @Override
    public String encode(CharSequence rawPassword) {
        return bcryptEncoder.encode(rawPassword);
    }

    /**
     * Returns {@code true} when the raw password matches the stored hash,
     * regardless of which algorithm produced the hash.
     */
    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        if (isBcrypt(encodedPassword)) {
            return bcryptEncoder.matches(rawPassword, encodedPassword);
        }
        return sha512Hex(rawPassword.toString()).equalsIgnoreCase(encodedPassword);
    }

    /**
     * Spring Security calls this after a successful {@link #matches} to ask
     * whether the hash should be upgraded. We upgrade whenever the stored
     * password is <em>not</em> already BCrypt.
     */
    @Override
    public boolean upgradeEncoding(String encodedPassword) {
        return !isBcrypt(encodedPassword);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    /** Returns {@code true} when the hash looks like a BCrypt hash. */
    public boolean isBcrypt(String hash) {
        return hash != null && hash.startsWith(BCRYPT_PREFIX);
    }

    /** Computes the SHA-512 hex digest of the given plain-text password. */
    public String sha512Hex(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            byte[] digest = md.digest(password.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);   // Java 17+
        } catch (NoSuchAlgorithmException e) {
            // SHA-512 is mandated by the JVM spec — this can never happen.
            throw new IllegalStateException("SHA-512 not available", e);
        }
    }
}
