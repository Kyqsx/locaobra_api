package com.locaobra.dto.response;

import com.locaobra.entity.Pagamento;
import com.locaobra.enums.FormaPagamento;
import com.locaobra.enums.StatusPagamento;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class PagamentoResponse {

    private Long id;
    private Long aluguelId;
    private BigDecimal valor;
    private FormaPagamento formaPagamento;
    private StatusPagamento status;
    private LocalDate dataPagamento;
    private String observacoes;
    private LocalDateTime criadoEm;

    public static PagamentoResponse from(Pagamento p) {
        PagamentoResponse r = new PagamentoResponse();
        r.id = p.getId();
        r.aluguelId = p.getAluguel().getId();
        r.valor = p.getValor();
        r.formaPagamento = p.getFormaPagamento();
        r.status = p.getStatus();
        r.dataPagamento = p.getDataPagamento();
        r.observacoes = p.getObservacoes();
        r.criadoEm = p.getCriadoEm();
        return r;
    }

    public Long getId() { return id; }
    public Long getAluguelId() { return aluguelId; }
    public BigDecimal getValor() { return valor; }
    public FormaPagamento getFormaPagamento() { return formaPagamento; }
    public StatusPagamento getStatus() { return status; }
    public LocalDate getDataPagamento() { return dataPagamento; }
    public String getObservacoes() { return observacoes; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
}
