package org.yearup.security.jwt;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.Base64;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class TokenProviderTest {
    private TokenProvider provider(long seconds, byte value) {
        byte[] key = new byte[64];
        java.util.Arrays.fill(key, value);
        TokenProvider provider = new TokenProvider(Base64.getEncoder().encodeToString(key), seconds);
        provider.afterPropertiesSet();
        return provider;
    }
    private String token(TokenProvider provider) {
        return provider.createToken(new UsernamePasswordAuthenticationToken("alice", "",
                List.of(new SimpleGrantedAuthority("ROLE_USER"))), false);
    }
    @Test void validTokenPreservesIdentityAndRole() {
        TokenProvider provider = provider(60, (byte) 1);
        String token = token(provider);
        assertTrue(provider.validateToken(token));
        assertEquals("alice", provider.getAuthentication(token).getName());
        assertTrue(provider.getAuthentication(token).getAuthorities().contains(new SimpleGrantedAuthority("ROLE_USER")));
    }
    @Test void expiredTokenIsRejected() {
        TokenProvider provider = provider(-60, (byte) 1);
        assertFalse(provider.validateToken(token(provider)));
    }
    @Test void wrongSigningKeyIsRejected() {
        assertFalse(provider(60, (byte) 2).validateToken(token(provider(60, (byte) 1))));
    }
}
