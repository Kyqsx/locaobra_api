package com.locaobra.dto.response;

import com.locaobra.entity.Aluguel;
import com.locaobra.enums.StatusAluguel;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class AluguelResponse {

    private Long id;
    private Long clienteId;
    private String clienteNome;
    private Long equipamentoId;
    private String equipamentoNome;
    private String usuarioResponsavelNome;
    private LocalDate dataInicio;
    private LocalDate dataFimPrevista;
    private LocalDate dataFimReal;
    private BigDecimal valorTotal;
    private StatusAluguel status;
    private String observacoes;
    private LocalDateTime criadoEm;

    public static AluguelResponse from(Aluguel a) {
        AluguelResponse r = new AluguelResponse();
        r.id = a.getId();
        r.clienteId = a.getCliente().getId();
        r.clienteNome = a.getCliente().getNome();
        r.equipamentoId = a.getEquipamento().getId();
        r.equipamentoNome = a.getEquipamento().getNome();
        r.usuarioResponsavelNome = a.getUsuarioResponsavel().getNome();
        r.dataInicio = a.getDataInicio();
        r.dataFimPrevista = a.getDataFimPrevista();
        r.dataFimReal = a.getDataFimReal();
        r.valorTotal = a.getValorTotal();
        r.status = a.getStatus();
        r.observacoes = a.getObservacoes();
        r.criadoEm = a.getCriadoEm();
        return r;
    }

    public Long getId() { return id; }
    public Long getClienteId() { return clienteId; }
    public String getClienteNome() { return clienteNome; }
    public Long getEquipamentoId() { return equipamentoId; }
    public String getEquipamentoNome() { return equipamentoNome; }
    public String getUsuarioResponsavelNome() { return usuarioResponsavelNome; }
    public LocalDate getDataInicio() { return dataInicio; }
    public LocalDate getDataFimPrevista() { return dataFimPrevista; }
    public LocalDate getDataFimReal() { return dataFimReal; }
    public BigDecimal getValorTotal() { return valorTotal; }
    public StatusAluguel getStatus() { return status; }
    public String getObservacoes() { return observacoes; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
}
