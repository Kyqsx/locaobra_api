package com.locaobra.repository;

import com.locaobra.entity.Aluguel;
import com.locaobra.enums.StatusAluguel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AluguelRepository extends JpaRepository<Aluguel, Long> {

    List<Aluguel> findByClienteId(Long clienteId);

    List<Aluguel> findByEquipamentoId(Long equipamentoId);

    List<Aluguel> findByStatus(StatusAluguel status);

    List<Aluguel> findByStatusOrderByCriadoEmDesc(StatusAluguel status);

    @Query("SELECT a FROM Aluguel a WHERE a.equipamento.id = :equipamentoId AND a.status = 'ATIVO'")
    List<Aluguel> findAtivosByEquipamento(@Param("equipamentoId") Long equipamentoId);

    @Query("SELECT COUNT(a) FROM Aluguel a WHERE a.status = :status")
    Long countByStatus(@Param("status") StatusAluguel status);

    @Query("SELECT SUM(a.valorTotal) FROM Aluguel a WHERE a.status = 'FINALIZADO'")
    java.math.BigDecimal sumValorTotalFinalizados();
}
