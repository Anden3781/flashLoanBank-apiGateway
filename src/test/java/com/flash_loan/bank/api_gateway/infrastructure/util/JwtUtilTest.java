package com.flash_loan.bank.api_gateway.infrastructure.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

class JwtUtilTest {

    private final String secret = "flashloanbank_secret_key_32_chars_long_!!";

    private JwtUtil newUtil() throws Exception {
        JwtUtil util = new JwtUtil();
        Field f = JwtUtil.class.getDeclaredField("secret");
        f.setAccessible(true);
        f.set(util, secret);
        return util;
    }

    private String tokenWithExpiration(Date exp) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .subject("user-123")
                .expiration(exp)
                .signWith(key)
                .compact();
    }

    @Test
    void getAllClaimsFromToken_ShouldReturnSubject() throws Exception {
        JwtUtil util = newUtil();
        String token = tokenWithExpiration(new Date(System.currentTimeMillis() + 60_000));
        assertThat(util.getAllClaimsFromToken(token).getSubject()).isEqualTo("user-123");
    }

    @Test
    void isTokenExpired_False_WhenFutureExpiration() throws Exception {
        JwtUtil util = newUtil();
        String token = tokenWithExpiration(new Date(System.currentTimeMillis() + 60_000));
        assertThat(util.isTokenExpired(token)).isFalse();
    }

    @Test
    void isTokenExpired_ExpiredJwt_ShouldThrow() throws Exception {
        JwtUtil util = newUtil();
        String token = tokenWithExpiration(new Date(System.currentTimeMillis() - 60_000));
        try {
            util.isTokenExpired(token);
            assertThat(false).isTrue();
        } catch (io.jsonwebtoken.ExpiredJwtException ex) {
            assertThat(ex.getMessage()).contains("JWT expired");
        }
    }
}
