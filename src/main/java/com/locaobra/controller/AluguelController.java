package com.locaobra.controller;

import com.locaobra.dto.request.AluguelRequest;
import com.locaobra.dto.response.AluguelResponse;
import com.locaobra.enums.StatusAluguel;
import com.locaobra.service.AluguelService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/alugueis")
public class AluguelController {

    private final AluguelService aluguelService;

    public AluguelController(AluguelService aluguelService) {
        this.aluguelService = aluguelService;
    }

    @PostMapping
    public ResponseEntity<AluguelResponse> criar(
            @Valid @RequestBody AluguelRequest request,
            Authentication authentication) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(aluguelService.criar(request, authentication.getName()));
    }

    @GetMapping
    public ResponseEntity<List<AluguelResponse>> listar(
            @RequestParam(required = false) StatusAluguel status) {
        if (status != null) {
            return ResponseEntity.ok(aluguelService.listarPorStatus(status));
        }
        return ResponseEntity.ok(aluguelService.listarTodos());
    }

    @GetMapping("/ativos")
    public ResponseEntity<List<AluguelResponse>> listarAtivos() {
        return ResponseEntity.ok(aluguelService.listarAtivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AluguelResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(aluguelService.buscarPorId(id));
    }

    @GetMapping("/cliente/{clienteId}")
    public ResponseEntity<List<AluguelResponse>> listarPorCliente(@PathVariable Long clienteId) {
        return ResponseEntity.ok(aluguelService.listarPorCliente(clienteId));
    }

    @PatchMapping("/{id}/finalizar")
    public ResponseEntity<AluguelResponse> finalizar(@PathVariable Long id) {
        return ResponseEntity.ok(aluguelService.finalizar(id));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<AluguelResponse> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(aluguelService.cancelar(id));
    }
}
