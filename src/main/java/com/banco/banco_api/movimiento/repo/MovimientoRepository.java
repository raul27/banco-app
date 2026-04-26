package com.banco.banco_api.movimiento.repo;

import com.banco.banco_api.movimiento.entity.Movimiento;
import com.banco.banco_api.movimiento.entity.TipoMovimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Acceso a persistencia para movimientos y consultas agregadas usadas por las
 * reglas de negocio de saldo y reportes.
 */
public interface MovimientoRepository extends JpaRepository<Movimiento, Integer> {

    /**
     * Proyección cerrada para totales por cuenta en reportes.
     */
    interface TotalesCuenta {
        BigDecimal getCreditos();
        BigDecimal getDebitos();
    }

    List<Movimiento> findByCuentaNumeroCuentaAndFechaBetweenOrderByFechaAscMovimientoIdAsc(String numeroCuenta,
                                                                                          LocalDateTime desde,
                                                                                          LocalDateTime hasta);

    List<Movimiento> findByCuentaNumeroCuentaOrderByFechaAscMovimientoIdAsc(String numeroCuenta);

    Optional<Movimiento> findFirstByCuentaNumeroCuentaAndFechaLessThanEqualOrderByFechaDescMovimientoIdDesc(String numeroCuenta,
                                                                                                           LocalDateTime hasta);

    @Query("""
            select coalesce(sum(abs(m.valor)), 0)
            from Movimiento m
            where m.cuenta.numeroCuenta = :numeroCuenta
              and m.fecha between :desde and :hasta
              and m.tipoMovimiento = :tipo
            """)
    BigDecimal sumAbsValorByCuentaAndRangoAndTipo(@Param("numeroCuenta") String numeroCuenta,
                                                 @Param("desde") LocalDateTime desde,
                                                 @Param("hasta") LocalDateTime hasta,
                                                 @Param("tipo") TipoMovimiento tipo);

    @Query("""
            select
              coalesce(sum(case when m.valor > 0 then m.valor else 0 end), 0) as creditos,
              coalesce(sum(case when m.valor < 0 then abs(m.valor) else 0 end), 0) as debitos
            from Movimiento m
            where m.cuenta.numeroCuenta = :numeroCuenta
              and m.fecha between :desde and :hasta
            """)
    TotalesCuenta sumCreditosDebitosByCuentaAndRango(@Param("numeroCuenta") String numeroCuenta,
                                                     @Param("desde") LocalDateTime desde,
                                                     @Param("hasta") LocalDateTime hasta);
}
