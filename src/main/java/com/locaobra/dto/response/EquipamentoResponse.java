package com.locaobra.dto.response;

import com.locaobra.entity.Equipamento;
import com.locaobra.enums.StatusEquipamento;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class EquipamentoResponse {

    private Long id;
    private String nome;
    private String descricao;
    private String categoria;
    private BigDecimal valorDiaria;
    private StatusEquipamento status;
    private String numeroDeSerie;
    private LocalDateTime criadoEm;

    public static EquipamentoResponse from(Equipamento e) {
        EquipamentoResponse r = new EquipamentoResponse();
        r.id = e.getId();
        r.nome = e.getNome();
        r.descricao = e.getDescricao();
        r.categoria = e.getCategoria();
        r.valorDiaria = e.getValorDiaria();
        r.status = e.getStatus();
        r.numeroDeSerie = e.getNumeroDeSerie();
        r.criadoEm = e.getCriadoEm();
        return r;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public String getCategoria() { return categoria; }
    public BigDecimal getValorDiaria() { return valorDiaria; }
    public StatusEquipamento getStatus() { return status; }
    public String getNumeroDeSerie() { return numeroDeSerie; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
}
