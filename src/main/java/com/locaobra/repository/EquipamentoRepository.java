package com.locaobra.repository;

import com.locaobra.entity.Equipamento;
import com.locaobra.enums.StatusEquipamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EquipamentoRepository extends JpaRepository<Equipamento, Long> {

    List<Equipamento> findByStatus(StatusEquipamento status);

    List<Equipamento> findByCategoria(String categoria);

    List<Equipamento> findByNomeContainingIgnoreCase(String nome);

    boolean existsByNumeroDeSerie(String numeroDeSerie);
}
