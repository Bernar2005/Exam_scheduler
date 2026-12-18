package org.example.exam_schedule.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.exam_schedule.model.SessionUser;
import org.example.exam_schedule.config.DatabaseConfig;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

/** Signed, expiring API sessions shared across container instances. */
public final class ApiSession {
    private static final String COOKIE = "EXAM_API_SESSION";
    private static final int LIFETIME = 8 * 60 * 60;
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();

    public record State(int userId, String name, String email, String role, String nonce, long expiresAt) {
        public SessionUser user() {
            return userId > 0 ? new SessionUser(userId, name, email, role) : null;
        }
    }

    private ApiSession() {}

    private static volatile byte[] signingKey;

    // Keep one randomly generated key in PostgreSQL so every instance can verify
    // the same cookies. The advisory lock serializes first-time initialization.
    private static byte[] signingKey() {
        byte[] existing = signingKey;
        if (existing != null) return existing;
        synchronized (ApiSession.class) {
            if (signingKey != null) return signingKey;
            try (Connection connection = DatabaseConfig.getConnection()) {
                connection.setAutoCommit(false);
                try {
                    try (Statement statement = connection.createStatement()) {
                        statement.execute("SELECT pg_advisory_xact_lock(7143069821451)");
                        statement.execute("CREATE TABLE IF NOT EXISTS api_session_signing_key (key_id INTEGER PRIMARY KEY CHECK (key_id = 1), secret BYTEA NOT NULL)");
                    }
                    byte[] candidate = new byte[32];
                    RANDOM.nextBytes(candidate);
                    try (PreparedStatement insert = connection.prepareStatement(
                            "INSERT INTO api_session_signing_key (key_id, secret) VALUES (1, ?) ON CONFLICT (key_id) DO NOTHING")) {
                        insert.setBytes(1, candidate);
                        insert.executeUpdate();
                    }
                    byte[] key;
                    try (PreparedStatement query = connection.prepareStatement(
                            "SELECT secret FROM api_session_signing_key WHERE key_id = 1");
                         ResultSet result = query.executeQuery()) {
                        if (!result.next()) throw new IllegalStateException("API signing key is missing.");
                        key = result.getBytes(1);
                    }
                    if (key == null || key.length < 32) throw new IllegalStateException("Invalid API signing key.");
                    connection.commit();
                    signingKey = key;
                    return key;
                } catch (Exception e) {
                    connection.rollback();
                    throw e;
                }
            } catch (Exception e) {
                throw new IllegalStateException("Could not initialize API signing key.", e);
            }
        }
    }

    private static byte[] sign(String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(signingKey(), "HmacSHA256"));
            return mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException("Could not sign API session.", e);
        }
    }
    private static boolean matches(String a, String b) {
        if (a == null || b == null) return false;
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }

    public static State read(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        for (Cookie cookie : cookies) {
            if (!COOKIE.equals(cookie.getName())) continue;
            String value = cookie.getValue();
            if (value == null || value.length() > 4096) return null;
            int separator = value.lastIndexOf('.');
            if (separator < 1) return null;
            String payload = value.substring(0, separator);
            if (!matches(ENCODER.encodeToString(sign("session:" + payload)), value.substring(separator + 1))) return null;
            try {
                State state = JSON.readValue(DECODER.decode(payload), State.class);
                return state.expiresAt() > Instant.now().getEpochSecond() && state.nonce() != null ? state : null;
            } catch (Exception ignored) {
                return null;
            }
        }
        return null;
    }

    public static State issue(HttpServletRequest request, HttpServletResponse response, SessionUser user) {
        byte[] random = new byte[32];
        RANDOM.nextBytes(random);
        State state = new State(user == null ? 0 : user.getUserId(),
                user == null ? null : user.getName(), user == null ? null : user.getEmail(),
                user == null ? null : user.getRole(), ENCODER.encodeToString(random),
                Instant.now().getEpochSecond() + LIFETIME);
        try {
            String payload = ENCODER.encodeToString(JSON.writeValueAsBytes(state));
            setCookie(request, response, payload + "." + ENCODER.encodeToString(sign("session:" + payload)), LIFETIME);
            return state;
        } catch (Exception e) {
            throw new IllegalStateException("Could not create API session.", e);
        }
    }

    public static String csrf(State state) {
        return state == null ? null : ENCODER.encodeToString(sign("csrf:" + state.nonce()));
    }

    public static boolean validCsrf(HttpServletRequest request) {
        return matches(csrf(read(request)), request.getHeader("X-CSRF-Token"));
    }

    public static void clear(HttpServletRequest request, HttpServletResponse response) {
        setCookie(request, response, "", 0);
    }

    private static void setCookie(HttpServletRequest request, HttpServletResponse response, String value, int age) {
        String path = request.getContextPath() + "/api/v1";
        boolean secure = request.isSecure() || "https".equalsIgnoreCase(request.getHeader("X-Forwarded-Proto"));
        response.addHeader("Set-Cookie", COOKIE + "=" + value + "; Path=" + path
                + "; Max-Age=" + age + "; HttpOnly; SameSite=Lax" + (secure ? "; Secure" : ""));
        response.setHeader("Cache-Control", "no-store");
    }
}
