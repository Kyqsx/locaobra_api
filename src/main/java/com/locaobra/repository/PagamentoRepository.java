package com.locaobra.repository;

import com.locaobra.entity.Pagamento;
import com.locaobra.enums.StatusPagamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PagamentoRepository extends JpaRepository<Pagamento, Long> {

    List<Pagamento> findByAluguelId(Long aluguelId);

    List<Pagamento> findByStatus(StatusPagamento status);
}
