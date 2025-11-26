package co.com.pragma.infrastructure.out.jwt;

import co.com.pragma.domain.model.UserModel;
import co.com.pragma.domain.spi.IJwtProviderPort;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

@Component
public class JwtProviderAdapter implements IJwtProviderPort {

    @Value("${security.jwt.secret}")
    private String base64Secret;

    @Value("${security.jwt.expiration-seconds}")
    private long expirationSeconds;

    private SecretKey secretKey;

    @PostConstruct
    protected void init() {

        byte[] keyBytes = Base64.getDecoder().decode(this.base64Secret);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    @Override
    public String generateToken(UserModel userModel) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + (expirationSeconds * 1000));

        return Jwts.builder()
                .setSubject(userModel.getId().toString())
                .claim("email", userModel.getEmail())
                .claim("rol", userModel.getRole())
                .setIssuedAt(now)
                .setExpiration(expirationDate)
                .signWith(this.secretKey, SignatureAlgorithm.HS256)
                .compact();
    }

    @Override
    public Claims validateAndGetClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(this.secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}