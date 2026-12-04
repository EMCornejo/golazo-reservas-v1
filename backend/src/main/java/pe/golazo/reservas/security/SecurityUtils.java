package pe.golazo.reservas.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import pe.golazo.reservas.exception.BusinessException;

public final class SecurityUtils {
    private SecurityUtils() {}

    public static UsuarioPrincipal actual() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || !(a.getPrincipal() instanceof UsuarioPrincipal p)) {
            throw new BusinessException(org.springframework.http.HttpStatus.UNAUTHORIZED, "Debe iniciar sesion");
        }
        return p;
    }

    public static String correoActualOSistema() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return (a != null && a.getPrincipal() instanceof UsuarioPrincipal p) ? p.getUsername() : "SISTEMA";
    }
}
