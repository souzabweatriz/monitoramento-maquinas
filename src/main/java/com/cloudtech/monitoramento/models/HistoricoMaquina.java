package com.cloudtech.monitoramento.models;

import java.util.List;

/**
 * Histórico básico de produção e consumo de uma máquina.
 */
public record HistoricoMaquina(
        Maquina maquina,
        int totalRegistros,
        int totalPecasProduzidas,
        double consumoTotalKw,
        double consumoMedioKw,
        List<Producao> registros
) {
}
