package pe.golazo.reservas.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import pe.golazo.reservas.entity.Usuario;

import java.util.Collection;
import java.util.List;

public class UsuarioPrincipal implements UserDetails {
    private final Long id;
    private final String correo;
    private final String password;
    private final String rol;
    private final boolean activo;

    public UsuarioPrincipal(Usuario u) {
        this.id = u.getId(); this.correo = u.getCorreo(); this.password = u.getPassword();
        this.rol = u.getRol().name(); this.activo = u.isActivo();
    }

    public Long getId() { return id; }
    public String getRol() { return rol; }
    public boolean esAdmin() { return "ADMIN".equals(rol); }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return List.of(new SimpleGrantedAuthority("ROLE_" + rol)); }
    @Override public String getPassword() { return password; }
    @Override public String getUsername() { return correo; }
    @Override public boolean isEnabled() { return activo; }
}
