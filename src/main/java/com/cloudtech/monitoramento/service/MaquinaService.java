package com.cloudtech.monitoramento.service;

import com.cloudtech.monitoramento.exception.RecursoNaoEncontradoException;
import com.cloudtech.monitoramento.models.Maquina;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Armazena as máquinas em memória (os dados são reiniciados quando a aplicação reinicia).
 */
@Service
public class MaquinaService {

    private final Map<Long, Maquina> maquinas = new ConcurrentHashMap<>();
    private final AtomicLong sequencia = new AtomicLong(0);

    public MaquinaService() {
        // Dados iniciais para demonstração
        cadastrar(new Maquina(null, "Máquina CNC 01", "CNC", "Usinagem", "em operação"));
        cadastrar(new Maquina(null, "Prensa Hidráulica 02", "Prensa", "Estamparia", "parada"));
    }

    public List<Maquina> listar() {
        return new ArrayList<>(maquinas.values()).stream()
                .sorted((a, b) -> a.getId().compareTo(b.getId()))
                .toList();
    }

    public Maquina buscarPorId(Long id) {
        Maquina maquina = maquinas.get(id);
        if (maquina == null) {
            throw new RecursoNaoEncontradoException("Máquina com id " + id + " não encontrada");
        }
        return maquina;
    }

    public Maquina cadastrar(Maquina maquina) {
        maquina.setId(sequencia.incrementAndGet());
        maquinas.put(maquina.getId(), maquina);
        return maquina;
    }

    public Maquina atualizar(Long id, Maquina dados) {
        Maquina existente = buscarPorId(id);
        existente.setNome(dados.getNome());
        existente.setTipo(dados.getTipo());
        existente.setSetor(dados.getSetor());
        existente.setStatus(dados.getStatus());
        return existente;
    }

    public void excluir(Long id) {
        buscarPorId(id);
        maquinas.remove(id);
    }
}
