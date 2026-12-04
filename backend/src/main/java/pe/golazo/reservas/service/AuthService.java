package pe.golazo.reservas.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.golazo.reservas.dto.AuthDtos.*;
import pe.golazo.reservas.entity.Usuario;
import pe.golazo.reservas.enums.Rol;
import pe.golazo.reservas.exception.BusinessException;
import pe.golazo.reservas.repository.UsuarioRepository;
import pe.golazo.reservas.security.JwtService;
import pe.golazo.reservas.security.SecurityUtils;

@Service
public class AuthService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtService jwt;
    private final Mapper mapper;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder, AuthenticationManager authManager, JwtService jwt, Mapper mapper) {
        this.usuarios = usuarios; this.encoder = encoder; this.authManager = authManager; this.jwt = jwt; this.mapper = mapper;
    }

    @Transactional(rollbackFor = Exception.class)
    public AuthResponse registrar(RegistroRequest r) {
        String correo = r.correo().trim().toLowerCase();
        if (usuarios.existsByCorreoIgnoreCase(correo)) throw BusinessException.conflict("El correo ya esta registrado");
        if (usuarios.existsByDni(r.dni())) throw BusinessException.conflict("El DNI ya esta registrado");
        Usuario u = usuarios.save(Usuario.builder().nombres(r.nombres().trim()).apellidos(r.apellidos().trim())
                .dni(r.dni()).celular(r.celular()).correo(correo).password(encoder.encode(r.password()))
                .rol(Rol.CLIENTE).build());
        return respuesta(u);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest r) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(r.correo().trim().toLowerCase(), r.password()));
        Usuario u = usuarios.findByCorreoIgnoreCase(r.correo().trim()).orElseThrow();
        return respuesta(u);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse yo() {
        return usuarios.findById(SecurityUtils.actual().getId()).map(mapper::usuario)
                .orElseThrow(() -> BusinessException.notFound("Usuario no encontrado"));
    }

    private AuthResponse respuesta(Usuario u) {
        return new AuthResponse(jwt.generarToken(u), "Bearer", jwt.getExpirationMs(), mapper.usuario(u));
    }
}
