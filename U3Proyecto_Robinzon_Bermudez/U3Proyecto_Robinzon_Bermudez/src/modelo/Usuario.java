/**
 * Modelo de usuario para autenticación
 */
package modelo;

public class Usuario {
    private String username;
    private String passwordHash;  // En producción debería ser hash real

    public Usuario(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
    }
    
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
}