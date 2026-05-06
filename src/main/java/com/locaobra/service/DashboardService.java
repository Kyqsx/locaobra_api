package com.locaobra.service;

import com.locaobra.dto.response.DashboardResponse;
import com.locaobra.enums.StatusAluguel;
import com.locaobra.enums.StatusEquipamento;
import com.locaobra.repository.AluguelRepository;
import com.locaobra.repository.ClienteRepository;
import com.locaobra.repository.EquipamentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class DashboardService {

    private final ClienteRepository clienteRepository;
    private final EquipamentoRepository equipamentoRepository;
    private final AluguelRepository aluguelRepository;

    public DashboardService(ClienteRepository clienteRepository,
                            EquipamentoRepository equipamentoRepository,
                            AluguelRepository aluguelRepository) {
        this.clienteRepository = clienteRepository;
        this.equipamentoRepository = equipamentoRepository;
        this.aluguelRepository = aluguelRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDados() {
        DashboardResponse dash = new DashboardResponse();

        // Clientes
        dash.setTotalClientes(clienteRepository.count());

        // Equipamentos
        dash.setTotalEquipamentos(equipamentoRepository.count());
        dash.setEquipamentosDisponiveis(
                (long) equipamentoRepository.findByStatus(StatusEquipamento.DISPONIVEL).size());
        dash.setEquipamentosAlugados(
                (long) equipamentoRepository.findByStatus(StatusEquipamento.ALUGADO).size());
        dash.setEquipamentosEmManutencao(
                (long) equipamentoRepository.findByStatus(StatusEquipamento.EM_MANUTENCAO).size());

        // Aluguéis
        dash.setAlugueisAtivos(aluguelRepository.countByStatus(StatusAluguel.ATIVO));
        dash.setAlugueisFinalizados(aluguelRepository.countByStatus(StatusAluguel.FINALIZADO));
        dash.setAlugueisCancelados(aluguelRepository.countByStatus(StatusAluguel.CANCELADO));

        // Receita total
        BigDecimal receita = aluguelRepository.sumValorTotalFinalizados();
        dash.setReceitaTotal(receita != null ? receita : BigDecimal.ZERO);

        return dash;
    }
}
