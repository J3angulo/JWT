package ec.edu.proyectojwt.model;

/** Modelo de usuario autenticable. */
public final class Usuario {
    private final String username;
    private final String hash;
    private final String rol;
    private final boolean activo;

    public Usuario(String username, String hash, String rol, boolean activo) {
        this.username = username;
        this.hash = hash;
        this.rol = rol;
        this.activo = activo;
    }

    public String username() { return username; }
    public String hash() { return hash; }
    public String rol() { return rol; }
    public boolean activo() { return activo; }
}
