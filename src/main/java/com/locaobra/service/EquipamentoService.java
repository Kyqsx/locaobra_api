package com.locaobra.service;

import com.locaobra.dto.request.EquipamentoRequest;
import com.locaobra.dto.response.EquipamentoResponse;
import com.locaobra.entity.Equipamento;
import com.locaobra.enums.StatusEquipamento;
import com.locaobra.exception.BusinessException;
import com.locaobra.exception.ResourceNotFoundException;
import com.locaobra.repository.EquipamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EquipamentoService {

    private final EquipamentoRepository equipamentoRepository;

    public EquipamentoService(EquipamentoRepository equipamentoRepository) {
        this.equipamentoRepository = equipamentoRepository;
    }

    @Transactional
    public EquipamentoResponse criar(EquipamentoRequest request) {
        if (request.getNumeroDeSerie() != null && !request.getNumeroDeSerie().isBlank() &&
                equipamentoRepository.existsByNumeroDeSerie(request.getNumeroDeSerie())) {
            throw new BusinessException("Número de série já cadastrado: " + request.getNumeroDeSerie());
        }

        Equipamento equipamento = new Equipamento();
        preencherEquipamento(equipamento, request);
        return EquipamentoResponse.from(equipamentoRepository.save(equipamento));
    }

    @Transactional(readOnly = true)
    public List<EquipamentoResponse> listarTodos() {
        return equipamentoRepository.findAll()
                .stream()
                .map(EquipamentoResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EquipamentoResponse> listarDisponiveis() {
        return equipamentoRepository.findByStatus(StatusEquipamento.DISPONIVEL)
                .stream()
                .map(EquipamentoResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EquipamentoResponse> listarPorStatus(StatusEquipamento status) {
        return equipamentoRepository.findByStatus(status)
                .stream()
                .map(EquipamentoResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EquipamentoResponse> buscarPorNome(String nome) {
        return equipamentoRepository.findByNomeContainingIgnoreCase(nome)
                .stream()
                .map(EquipamentoResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EquipamentoResponse buscarPorId(Long id) {
        return EquipamentoResponse.from(findOrThrow(id));
    }

    @Transactional
    public EquipamentoResponse atualizar(Long id, EquipamentoRequest request) {
        Equipamento equipamento = findOrThrow(id);

        if (request.getNumeroDeSerie() != null && !request.getNumeroDeSerie().isBlank() &&
                !request.getNumeroDeSerie().equals(equipamento.getNumeroDeSerie()) &&
                equipamentoRepository.existsByNumeroDeSerie(request.getNumeroDeSerie())) {
            throw new BusinessException("Número de série já cadastrado: " + request.getNumeroDeSerie());
        }

        preencherEquipamento(equipamento, request);
        return EquipamentoResponse.from(equipamentoRepository.save(equipamento));
    }

    @Transactional
    public EquipamentoResponse atualizarStatus(Long id, StatusEquipamento novoStatus) {
        Equipamento equipamento = findOrThrow(id);

        if (equipamento.getStatus() == StatusEquipamento.ALUGADO &&
                novoStatus == StatusEquipamento.DISPONIVEL) {
            throw new BusinessException(
                "Não é possível alterar para DISPONIVEL manualmente. Finalize o aluguel.");
        }

        equipamento.setStatus(novoStatus);
        return EquipamentoResponse.from(equipamentoRepository.save(equipamento));
    }

    @Transactional
    public void deletar(Long id) {
        Equipamento equipamento = findOrThrow(id);
        if (equipamento.getStatus() == StatusEquipamento.ALUGADO) {
            throw new BusinessException("Não é possível deletar equipamento com status ALUGADO.");
        }
        equipamentoRepository.deleteById(id);
    }

    private void preencherEquipamento(Equipamento equipamento, EquipamentoRequest request) {
        equipamento.setNome(request.getNome());
        equipamento.setDescricao(request.getDescricao());
        equipamento.setCategoria(request.getCategoria());
        equipamento.setValorDiaria(request.getValorDiaria());
        equipamento.setNumeroDeSerie(request.getNumeroDeSerie());
    }

    public Equipamento findOrThrow(Long id) {
        return equipamentoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipamento não encontrado: " + id));
    }
}
