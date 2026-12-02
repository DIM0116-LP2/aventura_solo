package com.lpii.aventura_solo;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class AventuraSoloApiTests {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void deveListarDadosIniciaisDoSeeder() throws Exception {
        mockMvc.perform(get("/players"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].dados.name", is("Aventureiro")))
                .andExpect(jsonPath("$[0].dados.classe", is("Guerreiro")));

        mockMvc.perform(get("/inimigos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));

        mockMvc.perform(get("/itens"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));

        mockMvc.perform(get("/missoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(2))));
    }

    @Test
    void deveExecutarFluxoCompletoDeJogoViaApi() throws Exception {
        // 1. Criar novo item consumível
        String itemJson = """
                {
                  "nome": "Elixir Maior",
                  "tipo": "CONSUMIVEL",
                  "raridade": "EPIC",
                  "quantidade": 2,
                  "heal": 40
                }
                """;

        String itemResponse = mockMvc.perform(post("/itens")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(itemJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dados.name", is("Elixir Maior")))
                .andExpect(jsonPath("$.dados.heal", is(40)))
                .andReturn().getResponse().getContentAsString();
        Long itemId = extractId(itemResponse);

        // 2. Criar nova missão com o item
        String missaoJson = """
                {
                  "titulo": "Derrotar o Goblin da Caverna",
                  "itemId": %d,
                  "gold": 250
                }
                """.formatted(itemId);

        String missaoResponse = mockMvc.perform(post("/missoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(missaoJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dados.state", is("INATIVO")))
                .andReturn().getResponse().getContentAsString();
        Long missaoId = extractId(missaoResponse);

        // 3. Criar player Mago e inimigo Goblin
        String playerResponse = mockMvc.perform(post("/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Merlin",
                                  "classe": "MAGO",
                                  "vida": 100,
                                  "atributoPrincipal": 25
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dados.classe", is("Mago")))
                .andExpect(jsonPath("$.dados.mana", is(25)))
                .andReturn().getResponse().getContentAsString();
        Long playerId = extractId(playerResponse);

        String inimigoResponse = mockMvc.perform(post("/inimigos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Goblin Chefe",
                                  "tipo": "GOBLIN",
                                  "vida": 60,
                                  "forca": 15
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dados.tipo", is("Goblin")))
                .andReturn().getResponse().getContentAsString();
        Long inimigoId = extractId(inimigoResponse);

        // 4. Aceitar missão, combater, usar item e concluir missão
        mockMvc.perform(post("/players/{id}/missao/{missaoId}", playerId, missaoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dados.mission.state", is("ATIVO")));

        mockMvc.perform(post("/players/{id}/atacar/{inimigoId}", playerId, inimigoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dados.life", is(35)));

        mockMvc.perform(post("/inimigos/{id}/atacar/{playerId}", inimigoId, playerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dados.life", is(85)));

        mockMvc.perform(post("/players/{id}/inventario/adicionar/{itemId}", playerId, itemId))
                .andExpect(status().isOk());

        mockMvc.perform(get("/players/{id}/inventario", playerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(post("/players/{id}/inventario/usar/0", playerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dados.life", is(100)));

        mockMvc.perform(post("/players/{id}/missao/concluir", playerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dados.gold", is(250)))
                .andExpect(jsonPath("$.dados.mission", nullValue()));
    }

    @Test
    void deveRetornarErrosPadronizadosParaRequisicoesInvalidas() throws Exception {
        mockMvc.perform(get("/players/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));

        mockMvc.perform(post("/itens")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "",
                                  "tipo": "CONSUMIVEL",
                                  "raridade": "COMUM",
                                  "heal": 10
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));

        mockMvc.perform(post("/players/1/missao/concluir"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));

        // ItemIndisponivelException -> 400
        mockMvc.perform(post("/players/1/inventario/usar/99"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    void deveExecutarAventuraNaArvoreBinariaEValidarFiltrosComStreams() throws Exception {
        // 1. Consultar estrutura da árvore binária AVL e lista de cenários
        mockMvc.perform(get("/aventura/arvore"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo", is(40)))
                .andExpect(jsonPath("$.altura", is(3)))
                .andExpect(jsonPath("$.esquerda.codigo", is(20)))
                .andExpect(jsonPath("$.direita.codigo", is(60)));

        mockMvc.perform(get("/aventura/cenarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(7)));

        // 2. Criar player dedicado e percorrer a árvore até uma folha
        String playerResponse = mockMvc.perform(post("/players")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Arwen",
                                  "classe": "ARQUEIRO",
                                  "vida": 90,
                                  "atributoPrincipal": 18
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long playerId = extractId(playerResponse);

        mockMvc.perform(post("/aventura/{playerId}/iniciar", playerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cenarioAtual.codigo", is(40)))
                .andExpect(jsonPath("$.aventuraConcluida", is(false)));

        mockMvc.perform(get("/aventura/{playerId}/cenario-atual", playerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cenarioAtual.nome", is("Entrada da Floresta Sombria")));

        mockMvc.perform(post("/aventura/{playerId}/escolher/DIREITA", playerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cenarioAtual.codigo", is(60)));

        mockMvc.perform(post("/aventura/{playerId}/escolher/DIREITA", playerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cenarioAtual.codigo", is(70)))
                .andExpect(jsonPath("$.aventuraConcluida", is(true)));

        // Tentar avançar após cenário final -> CaminhoInvalidoException (400)
        mockMvc.perform(post("/aventura/{playerId}/escolher/ESQUERDA", playerId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));

        // 3. Validar filtros com Streams e lambdas
        mockMvc.perform(get("/players").param("classe", "ARQUEIRO").param("vivo", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.dados.name == 'Arwen')]", hasSize(greaterThanOrEqualTo(1))));

        mockMvc.perform(get("/players/{id}/inventario", playerId).param("tipo", "CONSUMIVEL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Elixir da Fonte")));

        mockMvc.perform(get("/itens").param("tipo", "ARMAMENTO").param("raridade", "LENDARIO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        mockMvc.perform(get("/inimigos").param("tipo", "GOBLIN").param("vivo", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));

        // 4. VidaInsuficienteException (409) ao tentar atacar com player morto
        mockMvc.perform(post("/players/{id}/dano/999", playerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dados.alive", is(false)));

        mockMvc.perform(post("/players/{id}/atacar/1", playerId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));
    }

    private Long extractId(String json) {
        int start = json.indexOf("\"id\":") + 5;
        int end = json.indexOf(",", start);
        return Long.parseLong(json.substring(start, end).trim());
    }
}
