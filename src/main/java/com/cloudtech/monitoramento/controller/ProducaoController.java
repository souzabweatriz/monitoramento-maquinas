package com.cloudtech.monitoramento.controller;

import com.cloudtech.monitoramento.models.Producao;
import com.cloudtech.monitoramento.service.ProducaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Registro e consulta dos dados de produção e consumo (RF02 e RF04).
 */
@RestController
@RequestMapping("/producao")
public class ProducaoController {

    private final ProducaoService producaoService;

    public ProducaoController(ProducaoService producaoService) {
        this.producaoService = producaoService;
    }

    @GetMapping
    public List<Producao> listar(@RequestParam(required = false) Long maquinaId) {
        return producaoService.listar(maquinaId);
    }

    @GetMapping("/{id}")
    public Producao buscarPorId(@PathVariable Long id) {
        return producaoService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<Producao> registrar(@Valid @RequestBody Producao producao) {
        return ResponseEntity.status(HttpStatus.CREATED).body(producaoService.registrar(producao));
    }

    @PutMapping("/{id}")
    public Producao atualizar(@PathVariable Long id, @Valid @RequestBody Producao producao) {
        return producaoService.atualizar(id, producao);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        producaoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
