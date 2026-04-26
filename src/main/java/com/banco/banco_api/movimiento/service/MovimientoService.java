package com.banco.banco_api.movimiento.service;

import com.banco.banco_api.common.entity.BusinessRuleException;
import com.banco.banco_api.common.entity.NotFoundException;
import com.banco.banco_api.cuenta.entity.Cuenta;
import com.banco.banco_api.cuenta.repo.CuentaRepository;
import com.banco.banco_api.movimiento.controller.dto.MovimientoRequest;
import com.banco.banco_api.movimiento.controller.dto.MovimientoResponse;
import com.banco.banco_api.movimiento.entity.Movimiento;
import com.banco.banco_api.movimiento.entity.TipoMovimiento;
import com.banco.banco_api.movimiento.mapper.MovimientoMapper;
import com.banco.banco_api.movimiento.repo.MovimientoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Aplica las reglas de negocio de movimientos:
 * normalizacion del signo, validacion de saldo y limite diario de retiros.
 */
@Service
@RequiredArgsConstructor
public class MovimientoService implements MovimientoServicePort {

    private static final BigDecimal LIMITE_DIARIO_RETIRO = new BigDecimal("1000.00");

    private final MovimientoRepository repo;
    private final CuentaRepository cuentaRepo;
    private final MovimientoMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoResponse> listar() {
        return repo.findAll().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MovimientoResponse obtener(Integer id) {
        return mapper.toResponse(getEntity(id));
    }

    @Override
    @Transactional
    public MovimientoResponse crear(MovimientoRequest req) {
        Cuenta cuenta = cuentaRepo.findById(req.numeroCuenta())
                .orElseThrow(() -> new NotFoundException("Cuenta no encontrada"));

        LocalDateTime fecha = req.fecha() == null ? LocalDateTime.now() : req.fecha();
        TipoMovimiento tipo = req.tipoMovimiento() == null ? TipoMovimiento.CREDITO : req.tipoMovimiento();
        BigDecimal valor = normalizarValor(tipo, req.valor());

        Movimiento movimiento = mapper.toNewEntity(cuenta, fecha, tipo, valor, BigDecimal.ZERO);
        Movimiento saved = repo.save(movimiento);
        recalcularCuenta(cuenta.getNumeroCuenta());
        return mapper.toResponse(saved);
    }

    @Override
    @Transactional
    public MovimientoResponse actualizar(Integer id, MovimientoRequest req) {
        Movimiento movimiento = getEntity(id);
        String cuentaOriginal = movimiento.getCuenta().getNumeroCuenta();
        Cuenta cuentaNueva = cuentaRepo.findById(req.numeroCuenta())
                .orElseThrow(() -> new NotFoundException("Cuenta no encontrada"));

        movimiento.setCuenta(cuentaNueva);
        movimiento.setFecha(req.fecha() == null ? movimiento.getFecha() : req.fecha());
        movimiento.setTipoMovimiento(req.tipoMovimiento() == null ? movimiento.getTipoMovimiento() : req.tipoMovimiento());
        movimiento.setValor(normalizarValor(movimiento.getTipoMovimiento(), req.valor()));

        Set<String> cuentasARecalcular = new LinkedHashSet<>();
        cuentasARecalcular.add(cuentaOriginal);
        cuentasARecalcular.add(cuentaNueva.getNumeroCuenta());
        recalcularCuentas(cuentasARecalcular);

        return mapper.toResponse(movimiento);
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        Movimiento movimiento = getEntity(id);
        String numeroCuenta = movimiento.getCuenta().getNumeroCuenta();
        repo.delete(movimiento);
        recalcularCuenta(numeroCuenta);
    }

    private Movimiento getEntity(Integer id) {
        return repo.findById(id).orElseThrow(() -> new NotFoundException("Movimiento no encontrado"));
    }

    private BigDecimal normalizarValor(TipoMovimiento tipo, BigDecimal valor) {
        BigDecimal abs = valor.abs();
        return tipo == TipoMovimiento.DEBITO ? abs.negate() : abs;
    }

    private void recalcularCuentas(Set<String> numerosCuenta) {
        for (String numeroCuenta : numerosCuenta) {
            recalcularCuenta(numeroCuenta);
        }
    }

    private void recalcularCuenta(String numeroCuenta) {
        Cuenta cuenta = cuentaRepo.findById(numeroCuenta)
                .orElseThrow(() -> new NotFoundException("Cuenta no encontrada"));
        List<Movimiento> movimientos = repo.findByCuentaNumeroCuentaOrderByFechaAscMovimientoIdAsc(numeroCuenta);
        BigDecimal saldo = cuenta.getSaldoInicial();
        Map<LocalDate, BigDecimal> debitosPorDia = new HashMap<>();

        for (Movimiento movimiento : movimientos) {
            BigDecimal valorNormalizado = normalizarValor(movimiento.getTipoMovimiento(), movimiento.getValor());

            if (movimiento.getTipoMovimiento() == TipoMovimiento.DEBITO) {
                BigDecimal acumuladoDia = debitosPorDia.getOrDefault(movimiento.getFecha().toLocalDate(), BigDecimal.ZERO);
                BigDecimal nuevoAcumulado = acumuladoDia.add(valorNormalizado.abs());
                if (nuevoAcumulado.compareTo(LIMITE_DIARIO_RETIRO) > 0) {
                    throw new BusinessRuleException("Cupo diario excedido");
                }
                debitosPorDia.put(movimiento.getFecha().toLocalDate(), nuevoAcumulado);
            }

            saldo = saldo.add(valorNormalizado);
            if (saldo.compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessRuleException("Saldo no disponible");
            }

            movimiento.setValor(valorNormalizado);
            movimiento.setSaldo(saldo);
        }
    }
}
