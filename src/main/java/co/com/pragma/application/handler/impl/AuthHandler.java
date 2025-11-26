package co.com.pragma.application.handler.impl;

import co.com.pragma.application.dto.request.LoginRequestDto;
import co.com.pragma.application.dto.response.JwtResponseDto;
import co.com.pragma.application.handler.IAuthHandler;
import co.com.pragma.domain.model.UserModel;
import co.com.pragma.domain.spi.IJwtProviderPort;
import co.com.pragma.domain.spi.IUserPersistencePort;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthHandler implements IAuthHandler {

    private final AuthenticationManager authenticationManager;

    private final IJwtProviderPort jwtProviderPort;

    private final IUserPersistencePort userPersistencePort;

    @Override
    public JwtResponseDto login(LoginRequestDto loginRequestDto) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequestDto.getEmail(),
                        loginRequestDto.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        UserModel userModel = userPersistencePort.findByEmail(authentication.getName());
        if (userModel == null) {
            throw new UsernameNotFoundException("Usuario no encontrado después de la autenticación.");
        }

        String jwt = jwtProviderPort.generateToken(userModel);

        return new JwtResponseDto(jwt);
    }
}