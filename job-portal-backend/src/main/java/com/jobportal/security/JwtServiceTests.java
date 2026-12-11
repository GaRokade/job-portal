//package com.jobportal.security;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertThrows;
//
//import org.junit.jupiter.api.Test;
//
//import io.jsonwebtoken.JwtException;
//import io.jsonwebtoken.Jwts;
//import io.jsonwebtoken.io.Encoders;
//
//class JwtServiceTests {
//
//    private String randomSecret() {
//        return Encoders.BASE64.encode(Jwts.SIG.HS256.key().build().getEncoded());
//    }
//
//    @Test
//    void shouldGenerateAndReadBackEmail() {
//        JwtService service = new JwtService(randomSecret(), 60_000);
//
//        String token = service.generateToken(4L, "asha@test.com", "ROLE_CANDIDATE");
//
//        assertEquals("asha@test.com", service.extractEmail(token));
//    }
//
//    @Test
//    void shouldRejectTokenSignedWithAnotherKey() {
//        JwtService issuer = new JwtService(randomSecret(), 60_000);
//        JwtService verifier = new JwtService(randomSecret(), 60_000);
//
//        String forged = issuer.generateToken(1L, "evil@test.com", "ROLE_ADMIN");
//
//        assertThrows(JwtException.class, () -> verifier.extractEmail(forged));
//    }
//
//    @Test
//    void shouldRejectExpiredToken() {
//        JwtService service = new JwtService(randomSecret(), -1000);   // already expired
//
//        String token = service.generateToken(4L, "asha@test.com", "ROLE_CANDIDATE");
//
//        assertThrows(JwtException.class, () -> service.extractEmail(token));
//    }
//
//    @Test
//    void shouldRejectGarbageToken() {
//        JwtService service = new JwtService(randomSecret(), 60_000);
//
//        assertThrows(JwtException.class, () -> service.extractEmail("not.a.jwt"));
//    }
//}