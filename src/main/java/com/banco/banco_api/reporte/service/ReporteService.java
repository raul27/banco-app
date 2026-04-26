package com.banco.banco_api.reporte.service;

import com.banco.banco_api.cliente.repo.ClienteRepository;
import com.banco.banco_api.common.entity.NotFoundException;
import com.banco.banco_api.cuenta.entity.Cuenta;
import com.banco.banco_api.cuenta.repo.CuentaRepository;
import com.banco.banco_api.movimiento.entity.Movimiento;
import com.banco.banco_api.movimiento.repo.MovimientoRepository;
import com.banco.banco_api.reporte.controller.dto.ReporteCuentaItem;
import com.banco.banco_api.reporte.controller.dto.ReporteResponse;
import com.banco.banco_api.reporte.mapper.ReporteMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Base64;
import java.util.List;

/**
 * Construye el reporte consolidado de cuentas y movimientos para un cliente y
 * delega la generación del PDF a un componente especializado.
 */
@Service
@RequiredArgsConstructor
public class ReporteService implements ReporteServicePort {

    private final ClienteRepository clienteRepo;
    private final CuentaRepository cuentaRepo;
    private final MovimientoRepository movimientoRepo;
    private final PdfReporteRenderer pdfRenderer;
    private final ReporteMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public ReporteResponse generar(Integer clienteId, LocalDate desde, LocalDate hasta) {
        String clienteNombre = clienteRepo.findById(clienteId)
                .map(cliente -> cliente.getNombre())
                .orElseThrow(() -> new NotFoundException("Cliente no encontrado"));

        LocalDateTime desdeTs = desde.atStartOfDay();
        LocalDateTime hastaTs = hasta.atTime(LocalTime.MAX);

        List<Cuenta> cuentas = cuentaRepo.findByClientePersonaId(clienteId);

        List<ReporteCuentaItem> items = cuentas.stream().map(cuenta -> {
            List<Movimiento> movimientos = movimientoRepo.findByCuentaNumeroCuentaAndFechaBetweenOrderByFechaAscMovimientoIdAsc(
                    cuenta.getNumeroCuenta(), desdeTs, hastaTs
            );

            MovimientoRepository.TotalesCuenta sums = movimientoRepo.sumCreditosDebitosByCuentaAndRango(cuenta.getNumeroCuenta(), desdeTs, hastaTs);
            BigDecimal totalCreditos = sums == null ? BigDecimal.ZERO : sums.getCreditos();
            BigDecimal totalDebitos = sums == null ? BigDecimal.ZERO : sums.getDebitos();

            BigDecimal saldoAlCorte = movimientoRepo
                    .findFirstByCuentaNumeroCuentaAndFechaLessThanEqualOrderByFechaDescMovimientoIdDesc(cuenta.getNumeroCuenta(), hastaTs)
                    .map(Movimiento::getSaldo)
                    .orElse(cuenta.getSaldoInicial());

            return mapper.toCuentaItem(cuenta, saldoAlCorte, totalCreditos, totalDebitos, movimientos);
        }).toList();

        ReporteResponse sinPdf = new ReporteResponse(clienteId, clienteNombre, desde, hasta, items, null);
        byte[] pdf = pdfRenderer.render(sinPdf);
        String pdfBase64 = Base64.getEncoder().encodeToString(pdf);

        return new ReporteResponse(clienteId, clienteNombre, desde, hasta, items, pdfBase64);
    }
}
