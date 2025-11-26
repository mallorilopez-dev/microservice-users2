package co.com.pragma.infrastructure.out.jpa.adapter;

import co.com.pragma.domain.spi.IPasswordEncryptPort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BCryptPasswordEncryptor implements IPasswordEncryptPort {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public String encrypt(String plainPassword) {
        return encoder.encode(plainPassword);
    }
}

