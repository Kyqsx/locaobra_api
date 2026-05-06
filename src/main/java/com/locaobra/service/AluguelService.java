package com.locaobra.service;

import com.locaobra.dto.request.AluguelRequest;
import com.locaobra.dto.response.AluguelResponse;
import com.locaobra.entity.Aluguel;
import com.locaobra.entity.Cliente;
import com.locaobra.entity.Equipamento;
import com.locaobra.entity.Usuario;
import com.locaobra.enums.StatusAluguel;
import com.locaobra.enums.StatusEquipamento;
import com.locaobra.exception.BusinessException;
import com.locaobra.exception.ResourceNotFoundException;
import com.locaobra.repository.AluguelRepository;
import com.locaobra.repository.ClienteRepository;
import com.locaobra.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AluguelService {

    private final AluguelRepository aluguelRepository;
    private final ClienteRepository clienteRepository;
    private final EquipamentoService equipamentoService;
    private final UsuarioRepository usuarioRepository;

    public AluguelService(AluguelRepository aluguelRepository,
                          ClienteRepository clienteRepository,
                          EquipamentoService equipamentoService,
                          UsuarioRepository usuarioRepository) {
        this.aluguelRepository = aluguelRepository;
        this.clienteRepository = clienteRepository;
        this.equipamentoService = equipamentoService;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public AluguelResponse criar(AluguelRequest request, String loginUsuario) {

        // Buscar e validar cliente
        Cliente cliente = clienteRepository.findById(request.getClienteId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente não encontrado: " + request.getClienteId()));

        if (!cliente.getAtivo()) {
            throw new BusinessException("Cliente inativo. Não é possível realizar aluguel.");
        }

        // Buscar e validar equipamento
        Equipamento equipamento = equipamentoService.findOrThrow(request.getEquipamentoId());

        if (equipamento.getStatus() != StatusEquipamento.DISPONIVEL) {
            throw new BusinessException(
                "Equipamento não está disponível para aluguel. Status atual: " + equipamento.getStatus());
        }

        // Validar datas
        if (!request.getDataFimPrevista().isAfter(request.getDataInicio())) {
            throw new BusinessException(
                "A data de fim prevista deve ser posterior à data de início.");
        }

        // Buscar usuário responsável pelo login do token
        Usuario usuario = usuarioRepository.findByLogin(loginUsuario)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuário responsável não encontrado: " + loginUsuario));

        // Calcular valor total
        long dias = ChronoUnit.DAYS.between(request.getDataInicio(), request.getDataFimPrevista());
        BigDecimal valorTotal = equipamento.getValorDiaria().multiply(BigDecimal.valueOf(dias));

        // Criar aluguel
        Aluguel aluguel = new Aluguel();
        aluguel.setCliente(cliente);
        aluguel.setEquipamento(equipamento);
        aluguel.setUsuarioResponsavel(usuario);
        aluguel.setDataInicio(request.getDataInicio());
        aluguel.setDataFimPrevista(request.getDataFimPrevista());
        aluguel.setValorTotal(valorTotal);
        aluguel.setObservacoes(request.getObservacoes());
        aluguel.setStatus(StatusAluguel.ATIVO);

        // Alterar status do equipamento
        equipamento.setStatus(StatusEquipamento.ALUGADO);

        return AluguelResponse.from(aluguelRepository.save(aluguel));
    }

    @Transactional(readOnly = true)
    public List<AluguelResponse> listarTodos() {
        return aluguelRepository.findAll()
                .stream()
                .map(AluguelResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AluguelResponse> listarAtivos() {
        return aluguelRepository.findByStatusOrderByCriadoEmDesc(StatusAluguel.ATIVO)
                .stream()
                .map(AluguelResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AluguelResponse> listarPorStatus(StatusAluguel status) {
        return aluguelRepository.findByStatus(status)
                .stream()
                .map(AluguelResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AluguelResponse> listarPorCliente(Long clienteId) {
        return aluguelRepository.findByClienteId(clienteId)
                .stream()
                .map(AluguelResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AluguelResponse buscarPorId(Long id) {
        return AluguelResponse.from(findOrThrow(id));
    }

    @Transactional
    public AluguelResponse finalizar(Long id) {
        Aluguel aluguel = findOrThrow(id);

        if (aluguel.getStatus() != StatusAluguel.ATIVO) {
            throw new BusinessException(
                "Somente aluguéis ATIVOS podem ser finalizados. Status atual: " + aluguel.getStatus());
        }

        LocalDate hoje = LocalDate.now();
        long diasReais = ChronoUnit.DAYS.between(aluguel.getDataInicio(), hoje);
        if (diasReais < 1) diasReais = 1;

        BigDecimal valorReal = aluguel.getEquipamento()
                .getValorDiaria()
                .multiply(BigDecimal.valueOf(diasReais));

        aluguel.setStatus(StatusAluguel.FINALIZADO);
        aluguel.setDataFimReal(hoje);
        aluguel.setValorTotal(valorReal);
        aluguel.getEquipamento().setStatus(StatusEquipamento.DISPONIVEL);

        return AluguelResponse.from(aluguelRepository.save(aluguel));
    }

    @Transactional
    public AluguelResponse cancelar(Long id) {
        Aluguel aluguel = findOrThrow(id);

        if (aluguel.getStatus() != StatusAluguel.ATIVO) {
            throw new BusinessException(
                "Somente aluguéis ATIVOS podem ser cancelados. Status atual: " + aluguel.getStatus());
        }

        aluguel.setStatus(StatusAluguel.CANCELADO);
        aluguel.setDataFimReal(LocalDate.now());
        aluguel.getEquipamento().setStatus(StatusEquipamento.DISPONIVEL);

        return AluguelResponse.from(aluguelRepository.save(aluguel));
    }

    private Aluguel findOrThrow(Long id) {
        return aluguelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aluguel não encontrado: " + id));
    }
}
