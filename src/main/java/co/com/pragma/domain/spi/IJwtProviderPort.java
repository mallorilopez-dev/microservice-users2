package co.com.pragma.domain.spi;

import co.com.pragma.domain.model.UserModel;
import io.jsonwebtoken.Claims;

public interface IJwtProviderPort {

    String generateToken(UserModel userModel);
    Claims validateAndGetClaims(String token);
}