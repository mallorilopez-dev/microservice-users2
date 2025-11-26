package co.com.pragma.domain.spi;

public interface IPasswordEncryptPort {
    String encrypt(String plainPassword);
}

