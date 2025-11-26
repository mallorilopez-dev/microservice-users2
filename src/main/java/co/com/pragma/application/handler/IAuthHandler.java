package co.com.pragma.application.handler;

import co.com.pragma.application.dto.request.LoginRequestDto;
import co.com.pragma.application.dto.response.JwtResponseDto;

public interface IAuthHandler {

    JwtResponseDto login(LoginRequestDto loginRequestDto);
}
