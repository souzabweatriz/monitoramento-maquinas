package com.cloudtech.monitoramento.service;

import com.cloudtech.monitoramento.exception.RecursoNaoEncontradoException;
import com.cloudtech.monitoramento.models.HistoricoMaquina;
import com.cloudtech.monitoramento.models.Maquina;
import com.cloudtech.monitoramento.models.Producao;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Registros de produção e consumo das máquinas, armazenados em memória.
 */
@Service
public class ProducaoService {

    private final Map<Long, Producao> registros = new ConcurrentHashMap<>();
    private final AtomicLong sequencia = new AtomicLong(0);
    private final MaquinaService maquinaService;

    public ProducaoService(MaquinaService maquinaService) {
        this.maquinaService = maquinaService;
        // Registro inicial para demonstração (máquina 1)
        registrar(new Producao(null, 1L, 12.5, "08:30", 150));
    }

    public List<Producao> listar(Long maquinaId) {
        return registros.values().stream()
                .filter(p -> maquinaId == null || p.getMaquinaId().equals(maquinaId))
                .sorted(Comparator.comparing(Producao::getId))
                .toList();
    }

    public Producao buscarPorId(Long id) {
        Producao producao = registros.get(id);
        if (producao == null) {
            throw new RecursoNaoEncontradoException("Registro de produção com id " + id + " não encontrado");
        }
        return producao;
    }

    public Producao registrar(Producao producao) {
        maquinaService.buscarPorId(producao.getMaquinaId()); // garante que a máquina existe (404 se não)
        producao.setId(sequencia.incrementAndGet());
        producao.setDataRegistro(LocalDateTime.now());
        registros.put(producao.getId(), producao);
        return producao;
    }

    public Producao atualizar(Long id, Producao dados) {
        Producao existente = buscarPorId(id);
        maquinaService.buscarPorId(dados.getMaquinaId());
        existente.setMaquinaId(dados.getMaquinaId());
        existente.setConsumoKw(dados.getConsumoKw());
        existente.setHorarioAcionamento(dados.getHorarioAcionamento());
        existente.setPecasProduzidas(dados.getPecasProduzidas());
        return existente;
    }

    public void excluir(Long id) {
        buscarPorId(id);
        registros.remove(id);
    }

    public void excluirPorMaquina(Long maquinaId) {
        registros.values().removeIf(p -> p.getMaquinaId().equals(maquinaId));
    }

    public HistoricoMaquina historico(Long maquinaId) {
        Maquina maquina = maquinaService.buscarPorId(maquinaId);
        List<Producao> lista = listar(maquinaId);
        int totalPecas = lista.stream().mapToInt(Producao::getPecasProduzidas).sum();
        double consumoTotal = lista.stream().mapToDouble(Producao::getConsumoKw).sum();
        double consumoMedio = lista.isEmpty() ? 0.0 : consumoTotal / lista.size();
        return new HistoricoMaquina(maquina, lista.size(), totalPecas, consumoTotal, consumoMedio, lista);
    }
}
