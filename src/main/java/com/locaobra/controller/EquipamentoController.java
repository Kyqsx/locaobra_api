package com.locaobra.controller;

import com.locaobra.dto.request.EquipamentoRequest;
import com.locaobra.dto.response.EquipamentoResponse;
import com.locaobra.enums.StatusEquipamento;
import com.locaobra.service.EquipamentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/equipamentos")
public class EquipamentoController {

    private final EquipamentoService equipamentoService;

    public EquipamentoController(EquipamentoService equipamentoService) {
        this.equipamentoService = equipamentoService;
    }

    @PostMapping
    public ResponseEntity<EquipamentoResponse> criar(@Valid @RequestBody EquipamentoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(equipamentoService.criar(request));
    }

    @GetMapping
    public ResponseEntity<List<EquipamentoResponse>> listar(
            @RequestParam(required = false) StatusEquipamento status,
            @RequestParam(required = false) String nome) {

        if (nome != null && !nome.isBlank()) {
            return ResponseEntity.ok(equipamentoService.buscarPorNome(nome));
        }
        if (status != null) {
            return ResponseEntity.ok(equipamentoService.listarPorStatus(status));
        }
        return ResponseEntity.ok(equipamentoService.listarTodos());
    }

    @GetMapping("/disponiveis")
    public ResponseEntity<List<EquipamentoResponse>> listarDisponiveis() {
        return ResponseEntity.ok(equipamentoService.listarDisponiveis());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipamentoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(equipamentoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EquipamentoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody EquipamentoRequest request) {
        return ResponseEntity.ok(equipamentoService.atualizar(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<EquipamentoResponse> atualizarStatus(
            @PathVariable Long id,
            @RequestParam StatusEquipamento status) {
        return ResponseEntity.ok(equipamentoService.atualizarStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        equipamentoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
