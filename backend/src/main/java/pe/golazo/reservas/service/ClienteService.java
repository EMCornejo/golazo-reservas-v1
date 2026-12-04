package pe.golazo.reservas.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.golazo.reservas.dto.AuthDtos.UsuarioResponse;
import pe.golazo.reservas.enums.Rol;
import pe.golazo.reservas.repository.UsuarioRepository;

/** RF-16 / HU-13: consulta de clientes registrados con busqueda y paginacion. */
@Service
public class ClienteService {
    private final UsuarioRepository repo;
    private final Mapper mapper;

    public ClienteService(UsuarioRepository repo, Mapper mapper) { this.repo = repo; this.mapper = mapper; }

    @Transactional(readOnly = true)
    public Page<UsuarioResponse> listar(String texto, Pageable pageable) {
        var page = (texto == null || texto.isBlank()) ? repo.findByRol(Rol.CLIENTE, pageable) : repo.buscarClientes(texto.trim(), pageable);
        return page.map(mapper::usuario);
    }
}
