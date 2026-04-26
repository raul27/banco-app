package com.banco.banco_api.cuenta.service;

import com.banco.banco_api.cliente.entity.Cliente;
import com.banco.banco_api.cliente.repo.ClienteRepository;
import com.banco.banco_api.common.entity.BusinessRuleException;
import com.banco.banco_api.common.entity.NotFoundException;
import com.banco.banco_api.cuenta.controller.dto.CuentaPatchRequest;
import com.banco.banco_api.cuenta.controller.dto.CuentaRequest;
import com.banco.banco_api.cuenta.controller.dto.CuentaResponse;
import com.banco.banco_api.cuenta.entity.Cuenta;
import com.banco.banco_api.cuenta.mapper.CuentaMapper;
import com.banco.banco_api.cuenta.repo.CuentaRepository;
import com.banco.banco_api.movimiento.repo.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Orquesta la creación y mantenimiento de cuentas validando la existencia del
 * cliente asociado y la unicidad del número de cuenta.
 */
@Service
@RequiredArgsConstructor
public class CuentaService implements CuentaServicePort {
    private final CuentaRepository repo;
    private final ClienteRepository clienteRepo;
    private final MovimientoRepository movimientoRepo;
    private final CuentaMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<CuentaResponse> listar() {
        return repo.findAll().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CuentaResponse obtener(String numeroCuenta) {
        return mapper.toResponse(getEntity(numeroCuenta));
    }

    @Override
    @Transactional
    public CuentaResponse crear(CuentaRequest req) {
        if (repo.existsByNumeroCuenta(req.numeroCuenta())) {
            throw new BusinessRuleException("Numero de cuenta ya registrado");
        }

        Cliente cliente = clienteRepo.findById(req.clienteId())
                .orElseThrow(() -> new NotFoundException("Cliente no encontrado"));

        Cuenta cuenta = mapper.toNewEntity(req, cliente);
        return mapper.toResponse(repo.save(cuenta));
    }

    @Override
    @Transactional
    public CuentaResponse actualizar(String numeroCuentaActual, CuentaRequest req) {
        Cuenta cuenta = getEntity(numeroCuentaActual);
        if (!cuenta.getNumeroCuenta().equals(req.numeroCuenta()) && repo.existsByNumeroCuenta(req.numeroCuenta())) {
            throw new BusinessRuleException("Numero de cuenta ya registrado");
        }

        Cliente cliente = clienteRepo.findById(req.clienteId())
                .orElseThrow(() -> new NotFoundException("Cliente no encontrado"));

        mapper.apply(cuenta, req, cliente);
        return mapper.toResponse(repo.save(cuenta));
    }

    @Override
    @Transactional
    public CuentaResponse actualizarParcial(String numeroCuentaActual, CuentaPatchRequest req) {
        Cuenta cuenta = getEntity(numeroCuentaActual);

        if (req.numeroCuenta() != null
                && !cuenta.getNumeroCuenta().equals(req.numeroCuenta())
                && repo.existsByNumeroCuenta(req.numeroCuenta())) {
            throw new BusinessRuleException("Numero de cuenta ya registrado");
        }

        if (req.numeroCuenta() != null) {
            cuenta.setNumeroCuenta(req.numeroCuenta());
        }
        if (req.tipoCuenta() != null) {
            cuenta.setTipoCuenta(req.tipoCuenta());
        }
        if (req.saldoInicial() != null) {
            cuenta.setSaldoInicial(req.saldoInicial());
        }
        if (req.estado() != null) {
            cuenta.setEstado(req.estado());
        }
        if (req.clienteId() != null) {
            Cliente cliente = clienteRepo.findById(req.clienteId())
                    .orElseThrow(() -> new NotFoundException("Cliente no encontrado"));
            cuenta.setCliente(cliente);
        }

        return mapper.toResponse(repo.save(cuenta));
    }

    @Override
    @Transactional
    public void eliminar(String numeroCuenta) {
        Cuenta cuenta = getEntity(numeroCuenta);
        if (!movimientoRepo.findByCuentaNumeroCuentaOrderByFechaAscMovimientoIdAsc(numeroCuenta).isEmpty()) {
            throw new BusinessRuleException(
                    "No se puede eliminar la cuenta porque tiene movimientos relacionados. Debes eliminar primero esos movimientos"
            );
        }
        repo.delete(cuenta);
    }

    private Cuenta getEntity(String numeroCuenta) {
        return repo.findById(numeroCuenta).orElseThrow(() -> new NotFoundException("Cuenta no encontrada"));
    }
}
