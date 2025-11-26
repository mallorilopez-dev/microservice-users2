package co.com.pragma.domain.model;

public enum Role {
    ADMINISTRADOR(1L),
    PROPIETARIO(2L),
    EMPLEADO(3L),
    CLIENTE(4L);

    private final Long id;

    Role(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}

