package com.locaobra.service;

import com.locaobra.dto.request.PagamentoRequest;
import com.locaobra.dto.response.PagamentoResponse;
import com.locaobra.entity.Aluguel;
import com.locaobra.entity.Pagamento;
import com.locaobra.enums.StatusAluguel;
import com.locaobra.enums.StatusPagamento;
import com.locaobra.exception.BusinessException;
import com.locaobra.exception.ResourceNotFoundException;
import com.locaobra.repository.AluguelRepository;
import com.locaobra.repository.PagamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PagamentoService {

    private final PagamentoRepository pagamentoRepository;
    private final AluguelRepository aluguelRepository;

    public PagamentoService(PagamentoRepository pagamentoRepository,
                            AluguelRepository aluguelRepository) {
        this.pagamentoRepository = pagamentoRepository;
        this.aluguelRepository = aluguelRepository;
    }

    @Transactional
    public PagamentoResponse registrar(PagamentoRequest request) {
        Aluguel aluguel = aluguelRepository.findById(request.getAluguelId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aluguel não encontrado: " + request.getAluguelId()));

        if (aluguel.getStatus() == StatusAluguel.CANCELADO) {
            throw new BusinessException("Não é possível registrar pagamento em aluguel CANCELADO.");
        }

        Pagamento pagamento = new Pagamento();
        pagamento.setAluguel(aluguel);
        pagamento.setValor(request.getValor());
        pagamento.setFormaPagamento(request.getFormaPagamento());
        pagamento.setDataPagamento(request.getDataPagamento());
        pagamento.setObservacoes(request.getObservacoes());
        pagamento.setStatus(StatusPagamento.PAGO);

        return PagamentoResponse.from(pagamentoRepository.save(pagamento));
    }

    @Transactional(readOnly = true)
    public List<PagamentoResponse> listarTodos() {
        return pagamentoRepository.findAll()
                .stream()
                .map(PagamentoResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PagamentoResponse> listarPorAluguel(Long aluguelId) {
        return pagamentoRepository.findByAluguelId(aluguelId)
                .stream()
                .map(PagamentoResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PagamentoResponse buscarPorId(Long id) {
        return PagamentoResponse.from(findOrThrow(id));
    }

    @Transactional
    public PagamentoResponse cancelar(Long id) {
        Pagamento pagamento = findOrThrow(id);

        if (pagamento.getStatus() == StatusPagamento.CANCELADO) {
            throw new BusinessException("Pagamento já está cancelado.");
        }

        pagamento.setStatus(StatusPagamento.CANCELADO);
        return PagamentoResponse.from(pagamentoRepository.save(pagamento));
    }

    private Pagamento findOrThrow(Long id) {
        return pagamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pagamento não encontrado: " + id));
    }
}
