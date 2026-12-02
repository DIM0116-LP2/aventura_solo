package com.lpii.aventura_solo.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.lpii.aventura_solo.controller.exception.CaminhoInvalidoException;
import com.lpii.aventura_solo.controller.exception.ResourceNotFoundException;
import com.lpii.aventura_solo.controller.exception.VidaInsuficienteException;
import com.lpii.aventura_solo.dto.EstadoAventuraResponse;
import com.lpii.aventura_solo.dto.NoArvoreResponse;
import com.lpii.aventura_solo.model.arvore.AVLtree;
import com.lpii.aventura_solo.model.cenario.Cenario;
import com.lpii.aventura_solo.model.item.Item;
import com.lpii.aventura_solo.model.item.ItemBuilder;
import com.lpii.aventura_solo.model.item.Raridade;
import com.lpii.aventura_solo.model.item.TipoItem;
import com.lpii.aventura_solo.model.item.types.Armadura;
import com.lpii.aventura_solo.model.item.types.Armamento;
import com.lpii.aventura_solo.model.item.types.Consumivel;
import com.lpii.aventura_solo.model.personagem.inimigo.Esqueleto;
import com.lpii.aventura_solo.model.personagem.inimigo.Goblin;
import com.lpii.aventura_solo.model.personagem.player.Player;
import com.lpii.aventura_solo.repository.PlayerRepository;

@Service
public class AventuraService {

    private final PlayerRepository playerRepository;
    private final AVLtree<Cenario> arvoreCenarios;
    private final Map<Long, AVLtree.Node<Cenario>> posicoesPlayers = new ConcurrentHashMap<>();
    private final Map<Long, List<String>> historicosPlayers = new ConcurrentHashMap<>();

    public AventuraService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
        this.arvoreCenarios = construirArvorePadrao();
    }

    public NoArvoreResponse obterArvore() {
        return mapearNo(arvoreCenarios.getRoot());
    }

    public List<Cenario> listarCenarios() {
        return arvoreCenarios.inOrderList();
    }

    public EstadoAventuraResponse iniciarAventura(Long playerId) {
        Player player = buscarPlayer(playerId);
        if (!player.isAlive()) {
            throw new VidaInsuficienteException("Vida insuficiente: um player morto não pode iniciar a aventura.");
        }

        AVLtree.Node<Cenario> raiz = arvoreCenarios.getRoot();
        posicoesPlayers.put(playerId, raiz);

        List<String> historico = new ArrayList<>();
        historico.add(raiz.get_data().getNome());
        historicosPlayers.put(playerId, historico);

        return montarEstado(playerId, player, raiz, "Aventura iniciada! Escolha ESQUERDA ou DIREITA para avançar.");
    }

    public EstadoAventuraResponse consultarCenarioAtual(Long playerId) {
        Player player = buscarPlayer(playerId);
        AVLtree.Node<Cenario> atual = obterNoAtual(playerId);
        return montarEstado(playerId, player, atual, "Você está em: " + atual.get_data().getNome());
    }

    public EstadoAventuraResponse escolherCaminho(Long playerId, String direcao) {
        Player player = buscarPlayer(playerId);
        if (!player.isAlive()) {
            throw new VidaInsuficienteException("Vida insuficiente: um player morto não pode avançar nos cenários.");
        }

        AVLtree.Node<Cenario> atual = obterNoAtual(playerId);
        if (atual.isLeaf()) {
            throw new CaminhoInvalidoException(
                    "A aventura já chegou ao cenário final (" + atual.get_data().getNome() + "). Reinicie para jogar novamente."
            );
        }

        if (direcao == null || direcao.isBlank()) {
            throw new CaminhoInvalidoException("A direção é obrigatória. Use ESQUERDA ou DIREITA.");
        }

        AVLtree.Node<Cenario> proximo = switch (direcao.trim().toUpperCase()) {
            case "ESQUERDA" -> atual.left();
            case "DIREITA" -> atual.right();
            default -> throw new CaminhoInvalidoException("Direção inválida: " + direcao + ". Use ESQUERDA ou DIREITA.");
        };

        if (proximo == null) {
            throw new CaminhoInvalidoException("Não existe caminho disponível para a direção: " + direcao);
        }

        posicoesPlayers.put(playerId, proximo);
        historicosPlayers.computeIfAbsent(playerId, id -> new ArrayList<>())
                .add(proximo.get_data().getNome());

        String evento = aplicarEventoDoCenario(player, proximo.get_data());
        return montarEstado(playerId, player, proximo, evento);
    }

    private AVLtree<Cenario> construirArvorePadrao() {
        AVLtree<Cenario> arvore = new AVLtree<>();

        Item espadaTesouro = new ItemBuilder("Espada Solar", TipoItem.ARMAMENTO, Raridade.LENDARIO)
                .with_strength(25)
                .build();
        Item pocaoSantuario = new ItemBuilder("Elixir da Fonte", TipoItem.CONSUMIVEL, Raridade.RARO)
                .with_heal(40)
                .build();
        Item escudoRuinas = new ItemBuilder("Escudo das Ruínas", TipoItem.ARMADURA, Raridade.INCOMUM)
                .with_defense(15)
                .build();

        // Inserindo em ordem crescente (10..70) para demonstrar o balanceamento automático AVL (altura 3, raiz 40)
        arvore.insert(new Cenario(
                10,
                "Câmara do Tesouro",
                "Você encontra um baú antigo guardado por runas douradas e conquista a relíquia da floresta!",
                null,
                null,
                null,
                espadaTesouro,
                0,
                true
        ));
        arvore.insert(new Cenario(
                20,
                "Caverna dos Goblins",
                "O ar fica úmido e tochas iluminam o esconderijo de Jorge, o Goblin sentinela.",
                "Abrir a passagem secreta à esquerda",
                "Atravessar a ponte frágil sobre o abismo",
                new Goblin("Jorge", 80, 12),
                null,
                0,
                false
        ));
        arvore.insert(new Cenario(
                30,
                "Emboscada do Abismo",
                "A ponte cede parcialmente e dardos ocultos disparam das paredes da caverna!",
                null,
                null,
                null,
                null,
                -25,
                true
        ));
        arvore.insert(new Cenario(
                40,
                "Entrada da Floresta Sombria",
                "Você chega a uma bifurcação cercada por névoa antiga. Dois caminhos se abrem diante de você.",
                "Entrar na Caverna dos Goblins",
                "Seguir pela trilha das Ruínas Antigas",
                null,
                null,
                0,
                false
        ));
        arvore.insert(new Cenario(
                50,
                "Cripta de Brás Cubas",
                "Um esqueleto lendário se ergue do sarcófago empunhando uma lâmina enferrujada.",
                null,
                null,
                new Esqueleto("Brás Cubas", 100, 10),
                null,
                -10,
                true
        ));
        arvore.insert(new Cenario(
                60,
                "Ruínas Antigas",
                "Colunas de pedra cobertas de musgo revelam um escudo esquecido e duas passagens.",
                "Descer as escadas para a cripta",
                "Subir até o altar iluminado",
                null,
                escudoRuinas,
                0,
                false
        ));
        arvore.insert(new Cenario(
                70,
                "Santuário da Fonte",
                "Uma fonte cristalina restaura suas forças e encerra sua jornada em paz.",
                null,
                null,
                null,
                pocaoSantuario,
                30,
                true
        ));

        return arvore;
    }

    private String aplicarEventoDoCenario(Player player, Cenario cenario) {
        List<String> eventos = new ArrayList<>();

        if (cenario.getEfeitoVida() < 0) {
            int dano = Math.abs(cenario.getEfeitoVida());
            player.takeDamage(dano);
            eventos.add("Armadilha! Você sofreu " + dano + " de dano.");
        } else if (cenario.getEfeitoVida() > 0) {
            player.heal(cenario.getEfeitoVida());
            eventos.add("Você recuperou " + cenario.getEfeitoVida() + " de vida.");
        }

        if (cenario.getItemRecompensa() != null) {
            Item copia = clonarItem(cenario.getItemRecompensa());
            player.add_item(copia);
            eventos.add("Você obteve o item: " + copia.get_name() + ".");
        }

        if (cenario.getInimigo() != null) {
            eventos.add("Um inimigo apareceu: " + cenario.getInimigo().get_name() + "!");
        }

        if (cenario.isCenarioFinal()) {
            eventos.add(player.isAlive() ? "Fim da aventura alcançado!" : "Você foi derrotado neste cenário.");
        }

        return eventos.isEmpty() ? "Você avançou para " + cenario.getNome() + "." : String.join(" ", eventos);
    }

    private Item clonarItem(Item original) {
        if (original instanceof Consumivel consumivel) {
            return new ItemBuilder(consumivel.get_name(), TipoItem.CONSUMIVEL, consumivel.get_raridade())
                    .totalQuantity(consumivel.get_quantity())
                    .with_heal(consumivel.getHeal())
                    .build();
        }
        if (original instanceof Armamento armamento) {
            return new ItemBuilder(armamento.get_name(), TipoItem.ARMAMENTO, armamento.get_raridade())
                    .totalQuantity(armamento.get_quantity())
                    .with_strength(armamento.getStrength())
                    .build();
        }
        if (original instanceof Armadura armadura) {
            return new ItemBuilder(armadura.get_name(), TipoItem.ARMADURA, armadura.get_raridade())
                    .totalQuantity(armadura.get_quantity())
                    .with_defense(armadura.getDefense())
                    .build();
        }
        return original;
    }

    private NoArvoreResponse mapearNo(AVLtree.Node<Cenario> no) {
        if (no == null) {
            return null;
        }
        Cenario cenario = no.get_data();
        return new NoArvoreResponse(
                cenario.getCodigo(),
                cenario.getNome(),
                cenario.getDescricao(),
                no.get_height(),
                no.isLeaf(),
                cenario.getOpcaoEsquerda(),
                cenario.getOpcaoDireita(),
                mapearNo(no.left()),
                mapearNo(no.right())
        );
    }

    private EstadoAventuraResponse montarEstado(
            Long playerId,
            Player player,
            AVLtree.Node<Cenario> noAtual,
            String mensagemEvento
    ) {
        Cenario cenario = noAtual.get_data();
        List<String> historico = List.copyOf(historicosPlayers.getOrDefault(playerId, List.of()));
        return new EstadoAventuraResponse(
                playerId,
                player.get_name(),
                player.get_life(),
                player.isAlive(),
                cenario,
                cenario.getOpcaoEsquerda(),
                cenario.getOpcaoDireita(),
                noAtual.isLeaf() || !player.isAlive(),
                historico,
                mensagemEvento
        );
    }

    private Player buscarPlayer(Long playerId) {
        return playerRepository.findById(playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Player não encontrado com id: " + playerId));
    }

    private AVLtree.Node<Cenario> obterNoAtual(Long playerId) {
        AVLtree.Node<Cenario> atual = posicoesPlayers.get(playerId);
        if (atual == null) {
            throw new IllegalStateException(
                    "Aventura ainda não iniciada para o player " + playerId + ". Inicie em POST /aventura/" + playerId + "/iniciar."
            );
        }
        return atual;
    }
}
