package com.banco.banco_api.cliente.service;

import com.banco.banco_api.cliente.controller.dto.ClienteRequest;
import com.banco.banco_api.cliente.controller.dto.ClientePatchRequest;
import com.banco.banco_api.cliente.controller.dto.ClienteResponse;
import com.banco.banco_api.cliente.entity.Cliente;
import com.banco.banco_api.cliente.mapper.ClienteMapper;
import com.banco.banco_api.cliente.repo.ClienteRepository;
import com.banco.banco_api.common.entity.BusinessRuleException;
import com.banco.banco_api.common.entity.NotFoundException;
import com.banco.banco_api.cuenta.repo.CuentaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementa los casos de uso de clientes y aplica reglas de unicidad
 * y protección de contraseñas antes de persistir.
 */
@Service
@RequiredArgsConstructor
public class ClienteService implements ClienteServicePort {
    private final ClienteRepository repo;
    private final CuentaRepository cuentaRepo;
    private final ClienteMapper mapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return repo.findAll().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponse obtener(Integer id) {
        return mapper.toResponse(getEntity(id));
    }

    @Override
    @Transactional
    public ClienteResponse crear(ClienteRequest req) {
        if (repo.existsByIdentificacion(req.identificacion())) {
            throw new BusinessRuleException("Identificacion ya registrada");
        }

        Cliente cliente = mapper.toNewEntity(req);
        // Nunca se persiste la contraseña recibida en texto plano.
        cliente.setContrasena(passwordEncoder.encode(req.contrasena()));
        return mapper.toResponse(repo.save(cliente));
    }

    @Override
    @Transactional
    public ClienteResponse actualizar(Integer id, ClienteRequest req) {
        Cliente cliente = getEntity(id);
        if (!cliente.getIdentificacion().equals(req.identificacion()) && repo.existsByIdentificacion(req.identificacion())) {
            throw new BusinessRuleException("Identificacion ya registrada");
        }

        mapper.apply(cliente, req);
        // Se rehace el hash para mantener el dato almacenado siempre protegido.
        cliente.setContrasena(passwordEncoder.encode(req.contrasena()));
        return mapper.toResponse(repo.save(cliente));
    }

    @Override
    @Transactional
    public ClienteResponse actualizarParcial(Integer id, ClientePatchRequest req) {
        Cliente cliente = getEntity(id);

        if (req.identificacion() != null
                && !cliente.getIdentificacion().equals(req.identificacion())
                && repo.existsByIdentificacion(req.identificacion())) {
            throw new BusinessRuleException("Identificacion ya registrada");
        }

        if (req.nombre() != null) {
            cliente.setNombre(req.nombre());
        }
        if (req.genero() != null) {
            cliente.setGenero(req.genero());
        }
        if (req.edad() != null) {
            cliente.setEdad(req.edad());
        }
        if (req.identificacion() != null) {
            cliente.setIdentificacion(req.identificacion());
        }
        if (req.direccion() != null) {
            cliente.setDireccion(req.direccion());
        }
        if (req.telefono() != null) {
            cliente.setTelefono(req.telefono());
        }
        if (req.estado() != null) {
            cliente.setEstado(req.estado());
        }
        if (req.contrasena() != null) {
            cliente.setContrasena(passwordEncoder.encode(req.contrasena()));
        }

        return mapper.toResponse(repo.save(cliente));
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        Cliente cliente = getEntity(id);
        if (!cuentaRepo.findByClientePersonaId(id).isEmpty()) {
            throw new BusinessRuleException(
                    "No se puede eliminar el cliente porque tiene al menos una cuenta relacionada"
            );
        }
        repo.delete(cliente);
    }

    private Cliente getEntity(Integer id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Cliente no encontrado"));
    }
}
