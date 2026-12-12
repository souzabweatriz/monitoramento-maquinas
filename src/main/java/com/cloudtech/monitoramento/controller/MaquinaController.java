package com.cloudtech.monitoramento.controller;

import com.cloudtech.monitoramento.models.HistoricoMaquina;
import com.cloudtech.monitoramento.models.Maquina;
import com.cloudtech.monitoramento.service.MaquinaService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * CRUD de máquinas industriais (RF01 e RF03).
 */
@RestController
@RequestMapping("/maquinas")
public class MaquinaController {

    private final MaquinaService maquinaService;
    private final ProducaoService producaoService;

    public MaquinaController(MaquinaService maquinaService, ProducaoService producaoService) {
        this.maquinaService = maquinaService;
        this.producaoService = producaoService;
    }

    @GetMapping
    public List<Maquina> listar() {
        return maquinaService.listar();
    }

    @GetMapping("/{id}")
    public Maquina buscarPorId(@PathVariable Long id) {
        return maquinaService.buscarPorId(id);
    }

    @PostMapping("/cadastro")
    public ResponseEntity<Maquina> cadastrar(@Valid @RequestBody Maquina maquina) {
        return ResponseEntity.status(HttpStatus.CREATED).body(maquinaService.cadastrar(maquina));
    }

    @PutMapping({"/alterar/{id}", "/{id}"})
    public Maquina atualizar(@PathVariable Long id, @Valid @RequestBody Maquina maquina) {
        return maquinaService.atualizar(id, maquina);
    }

    @DeleteMapping({"/deletar/{id}", "/{id}"})
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        maquinaService.excluir(id);
        producaoService.excluirPorMaquina(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/historico")
    public HistoricoMaquina historico(@PathVariable Long id) {
        return producaoService.historico(id);
    }
}
