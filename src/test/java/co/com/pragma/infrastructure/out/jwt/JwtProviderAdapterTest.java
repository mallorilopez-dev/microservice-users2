package co.com.pragma.infrastructure.out.jwt;

import co.com.pragma.domain.model.UserModel;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtProviderAdapterTest {

    private JwtProviderAdapter jwtProviderAdapter;

    private final String base64Secret = "qBTmG18IuxF8N1vR4c4wF9j/A+d/G+K/L+N/P+S/V+Y=";

    private final long expirationSeconds = 3600L;

    @BeforeEach
    void setUp() {
        jwtProviderAdapter = new JwtProviderAdapter();

        ReflectionTestUtils.setField(jwtProviderAdapter, "base64Secret", base64Secret);
        ReflectionTestUtils.setField(jwtProviderAdapter, "expirationSeconds", expirationSeconds);

        jwtProviderAdapter.init();
    }

    @Test
    void shouldGenerateAndValidateTokenSuccessfully() {
        UserModel userModel = new UserModel();
        userModel.setId(1L);
        userModel.setEmail("test@propietario.com");
        userModel.setRole("PROPIETARIO");

        String token = jwtProviderAdapter.generateToken(userModel);

        Claims claims = jwtProviderAdapter.validateAndGetClaims(token);

        assertNotNull(token);
        assertNotNull(claims);

        assertEquals("1", claims.getSubject());
        assertEquals("test@propietario.com", claims.get("email", String.class));
        assertEquals("PROPIETARIO", claims.get("rol", String.class));

        assertTrue(claims.getExpiration().after(new Date()));
    }

    @Test
    void shouldThrowExceptionForInvalidSignature() {

        String tokenConFirmaInvalida = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjMifQ.E_81bF-4-bViUPY-b9U-pQ8PzINb200R32qP2v30YNs";

        assertThrows(SignatureException.class, () -> {
            jwtProviderAdapter.validateAndGetClaims(tokenConFirmaInvalida);
        });
    }

    @Test
    void shouldThrowExceptionForExpiredToken() {

        JwtProviderAdapter expiredAdapter = new JwtProviderAdapter();
        ReflectionTestUtils.setField(expiredAdapter, "base64Secret", base64Secret);
        ReflectionTestUtils.setField(expiredAdapter, "expirationSeconds", -5000L);
        expiredAdapter.init();

        UserModel userModel = new UserModel();
        userModel.setId(1L);
        userModel.setEmail("test@test.com");
        userModel.setRole("PROPIETARIO");

        String expiredToken = expiredAdapter.generateToken(userModel);

        assertThrows(ExpiredJwtException.class, () -> {
            jwtProviderAdapter.validateAndGetClaims(expiredToken);
        });
    }
}
