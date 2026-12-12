package com.cloudtech.monitoramento.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes automatizados dos endpoints da API com JUnit 5 e MockMvc.
 */
@SpringBootTest
@AutoConfigureMockMvc
class MaquinaControllerTest {

    private static final String MAQUINA_JSON = """
            {
              "nome": "Torno CNC 05",
              "tipo": "CNC",
              "setor": "Usinagem",
              "status": "em operação"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    private long cadastrarMaquina() throws Exception {
        MvcResult resultado = mockMvc.perform(post("/maquinas/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(MAQUINA_JSON))
                .andExpect(status().isCreated())
                .andReturn();
        return ((Number) JsonPath.read(resultado.getResponse().getContentAsString(), "$.id")).longValue();
    }

    private String producaoJson(long maquinaId) {
        return """
                {
                  "maquinaId": %d,
                  "consumoKw": 12.5,
                  "horarioAcionamento": "08:30",
                  "pecasProduzidas": 150
                }
                """.formatted(maquinaId);
    }

    // a) Página inicial
    @Test
    @DisplayName("GET / deve responder com HTTP 200 e mensagem de boas-vindas")
    void paginaInicialRespondeCorretamente() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.mensagem", notNullValue()))
                .andExpect(jsonPath("$.endpoints").isArray());
    }

    // b) Status
    @Test
    @DisplayName("GET /status deve retornar aplicação online com HTTP 200")
    void statusRetornaOnline() throws Exception {
        mockMvc.perform(get("/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("online"))
                .andExpect(jsonPath("$.mensagem").value("Aplicação de monitoramento em execução"));
    }

    @Test
    @DisplayName("GET /versao deve retornar a versão da aplicação")
    void versaoRetornaVersao() throws Exception {
        mockMvc.perform(get("/versao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.versao").value("1.0.0"));
    }

    // c) Cadastro de máquina
    @Test
    @DisplayName("POST /maquinas/cadastro deve cadastrar máquina e retornar HTTP 201")
    void cadastrarMaquina_retorna201() throws Exception {
        mockMvc.perform(post("/maquinas/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(MAQUINA_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.nome").value("Torno CNC 05"))
                .andExpect(jsonPath("$.tipo").value("CNC"))
                .andExpect(jsonPath("$.setor").value("Usinagem"))
                .andExpect(jsonPath("$.status").value("em operação"));
    }

    @Test
    @DisplayName("POST /maquinas/cadastro com dados faltando deve retornar HTTP 400")
    void cadastrarMaquinaInvalida_retorna400() throws Exception {
        mockMvc.perform(post("/maquinas/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes").isArray());
    }

    // d) Listagem de máquinas
    @Test
    @DisplayName("GET /maquinas deve listar as máquinas cadastradas")
    void listarMaquinas() throws Exception {
        long id = cadastrarMaquina();

        mockMvc.perform(get("/maquinas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$[*].id", hasItem((int) id)));
    }

    @Test
    @DisplayName("GET /maquinas/{id} deve retornar a máquina e 404 se não existir")
    void buscarMaquinaPorId() throws Exception {
        long id = cadastrarMaquina();

        mockMvc.perform(get("/maquinas/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));

        mockMvc.perform(get("/maquinas/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /maquinas/alterar/{id} deve atualizar a máquina")
    void atualizarMaquina() throws Exception {
        long id = cadastrarMaquina();

        mockMvc.perform(put("/maquinas/alterar/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Torno CNC 05",
                                  "tipo": "CNC",
                                  "setor": "Usinagem",
                                  "status": "em manutenção"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("em manutenção"));
    }

    @Test
    @DisplayName("DELETE /maquinas/deletar/{id} deve excluir e retornar HTTP 204")
    void excluirMaquina() throws Exception {
        long id = cadastrarMaquina();

        mockMvc.perform(delete("/maquinas/deletar/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/maquinas/" + id))
                .andExpect(status().isNotFound());
    }

    // e) Registro de produção
    @Test
    @DisplayName("POST /producao deve registrar consumo, horário e peças produzidas")
    void registrarProducao() throws Exception {
        long id = cadastrarMaquina();

        mockMvc.perform(post("/producao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(producaoJson(id)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.maquinaId").value(id))
                .andExpect(jsonPath("$.consumoKw").value(12.5))
                .andExpect(jsonPath("$.horarioAcionamento").value("08:30"))
                .andExpect(jsonPath("$.pecasProduzidas").value(150));
    }

    @Test
    @DisplayName("POST /producao para máquina inexistente deve retornar HTTP 404")
    void registrarProducaoMaquinaInexistente() throws Exception {
        mockMvc.perform(post("/producao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(producaoJson(99999)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /producao com horário inválido deve retornar HTTP 400")
    void registrarProducaoHorarioInvalido() throws Exception {
        long id = cadastrarMaquina();

        mockMvc.perform(post("/producao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(producaoJson(id).replace("08:30", "25:99")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /producao e histórico devem consolidar produção e consumo")
    void consultarProducaoEHistorico() throws Exception {
        long id = cadastrarMaquina();
        for (int i = 0; i < 2; i++) {
            mockMvc.perform(post("/producao")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(producaoJson(id)))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/producao").param("maquinaId", String.valueOf(id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(get("/maquinas/" + id + "/historico"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRegistros").value(2))
                .andExpect(jsonPath("$.totalPecasProduzidas").value(300))
                .andExpect(jsonPath("$.consumoTotalKw").value(25.0));
    }

    @Test
    @DisplayName("PUT e DELETE /producao/{id} devem atualizar e excluir o registro")
    void atualizarEExcluirProducao() throws Exception {
        long maquinaId = cadastrarMaquina();
        MvcResult resultado = mockMvc.perform(post("/producao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(producaoJson(maquinaId)))
                .andExpect(status().isCreated())
                .andReturn();
        long id = ((Number) JsonPath.read(resultado.getResponse().getContentAsString(), "$.id")).longValue();

        mockMvc.perform(put("/producao/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(producaoJson(maquinaId).replace("150", "200")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pecasProduzidas").value(200));

        mockMvc.perform(delete("/producao/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/producao/" + id))
                .andExpect(status().isNotFound());
    }
}
