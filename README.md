# Aventura Solo — Spring Boot REST API

Trabalho Final da disciplina **Linguagem de Programação II (Java)** — evolução do projeto **Aventura Solo** com Programação Orientada a Objetos, Collections, Streams/Lambdas, tratamento de exceções, **Árvore Binária AVL** de decisões, **API REST com Spring Boot** e testes automatizados.

### Integrantes
- Clecio Gabriel
- Lucas Ribeiro

---

## 1. Proposta e História da Aventura

O jogador cria seu aventureiro (**Guerreiro**, **Mago** ou **Arqueiro**), gerencia seu inventário de itens (**Armamento**, **Armadura** e **Consumível**), aceita missões, enfrenta inimigos (**Goblin** e **Esqueleto**) e explora os caminhos da **Floresta Sombria** por meio de uma **árvore binária AVL de decisões** onde cada escolha (`ESQUERDA` ou `DIREITA`) leva a novos cenários, armadilhas, curas, itens ou encontros com chefes.

Todos os dados são mantidos em memória utilizando Collections do Java (`ConcurrentSkipListMap`, `ConcurrentHashMap`, `LinkedList` e `ArrayList`), sem necessidade de banco de dados.

---

## 2. Tecnologias e Requisitos Atendidos

- **Java 21** + **Maven** (Maven Wrapper `mvnw` / `mvnw.cmd`)
- **Spring Boot 4.1.1** (`spring-boot-starter-webmvc`, `spring-boot-starter-webmvc-test`)
- **Lombok** e **JUnit 5 + MockMvc**

| Conteúdo da disciplina | Onde está aplicado no projeto |
| :--- | :--- |
| **Classes e objetos** | `Personagem`, `Player`, `Inimigo`, `Item`, `Missao`, `Cenario` |
| **Encapsulamento** | Atributos `private` e mutação controlada via `heal()` e `takeDamage()` em `Personagem` |
| **Herança** | `Guerreiro`, `Mago`, `Arqueiro` → `Player` → `Personagem`; `Goblin`, `Esqueleto` → `Inimigo` → `Personagem` |
| **Polimorfismo** | `attack(Combatente)`, `die()` e `interact(Personagem)` sobrescritos nas subclasses |
| **Interfaces** | Interface `Combatente` implementada por `Personagem` |
| **Exceções** | `ResourceNotFoundException` (404), `VidaInsuficienteException` (409), `ItemIndisponivelException` (400), `CaminhoInvalidoException` (400), `ItemCreationException` (400) + `GlobalExceptionHandler` |
| **Collections** | `LinkedList<Item>` em `Inventario`; `ConcurrentSkipListMap` nos repositórios; `ConcurrentHashMap` em `AventuraService` |
| **Streams e lambdas** | Filtragem de players, inventário, itens e inimigos com `.stream().filter(...)` nos services |
| **Árvore Binária (AVL)** | `AVLtree<T extends Comparable<T>>` com rotações LL/RR/LR/RL armazenando `Cenario` |
| **Testes** | `ArvoreDecisaoTests`, `CombatenteAndExceptionsTests`, `AventuraSoloApiTests`, `ModelBugFixesTests` |

---

## 3. Estrutura de Pacotes

```text
src/main/java/com/lpii/aventura_solo/
├── AventuraSoloApplication.java   # Ponto de entrada Spring Boot
├── Main.java                      # Modo CLI legado preservado
├── config/                        # DataSeeder (dados iniciais em memória)
├── controller/                    # Controllers REST (/players, /inimigos, /itens, /missoes, /aventura)
│   └── exception/                 # GlobalExceptionHandler e exceções de domínio
├── dto/                           # Records de requisição e resposta da API
├── game/gamemaster/               # Motor legado do modo console
├── model/
│   ├── arvore/                    # AVLtree<T extends Comparable<T>>
│   ├── cenario/                   # Cenario (implements Comparable<Cenario>)
│   ├── item/                      # Item, ItemBuilder, Armadura, Armamento, Consumivel
│   ├── missao/                    # Missao, Recompensa, EstadoMissao
│   └── personagem/                # Combatente, Personagem, Player, Inimigo, Inventario
├── repository/                    # Repositórios em memória
└── service/                       # Regras de negócio, Streams/filtros e AventuraService
```

---

## 4. Árvore Binária AVL de Decisões

Os 7 cenários (`codigos 10, 20, 30, 40, 50, 60, 70`) são inseridos na `AVLtree<Cenario>`. O balanceamento automático AVL (rotações LL, RR, LR e RL) organiza a árvore com **altura 3** e **raiz `40`**:

```text
                [40] Entrada da Floresta Sombria (Raiz)
                /                                      \
     (ESQUERDA)                                         (DIREITA)
  [20] Caverna dos Goblins                        [60] Ruínas Antigas
       /              \                              /             \
[10] Câmara do    [30] Emboscada              [50] Cripta de    [70] Santuário
   Tesouro          do Abismo                   Brás Cubas         da Fonte
  (Item + Fim)    (Armadilha + Fim)           (Chefe + Fim)      (Cura + Fim)
```

---

## 5. Como Executar e Testar

### Pré-requisitos
- **Java 21** instalado (`java -version`).

### Executar a aplicação Spring Boot
No Windows (PowerShell):
```powershell
.\mvnw.cmd spring-boot:run
```
No Linux / macOS:
```bash
./mvnw spring-boot:run
```
A API ficará disponível em `http://localhost:8080` já populada pelo `DataSeeder` (1 Guerreiro, 2 Inimigos, 2 Itens e 2 Missões).

### Executar a suíte de testes automatizados
```powershell
.\mvnw.cmd test
```

---

## 6. Principais Endpoints da API REST

### Aventura e Árvore Binária (`/aventura`)
- `GET /aventura/arvore` — retorna a árvore binária AVL completa em JSON (com alturas e subárvores)
- `GET /aventura/cenarios` — lista todos os 7 cenários em ordem (`inOrderList`)
- `POST /aventura/{playerId}/iniciar` — posiciona o jogador na raiz (`Entrada da Floresta Sombria`)
- `GET /aventura/{playerId}/cenario-atual` — consulta cenário atual, escolhas disponíveis e histórico
- `POST /aventura/{playerId}/escolher/{direcao}` — avança para `ESQUERDA` ou `DIREITA`

### Players (`/players`)
- `POST /players` — cria player (`GUERREIRO`, `MAGO` ou `ARQUEIRO`)
- `GET /players` — lista players (filtros opcionais com Streams: `?classe=GUERREIRO&vivo=true&vidaMinima=50`)
- `GET /players/{id}` — busca player por ID
- `POST /players/{id}/atacar/{inimigoId}` — ataca um inimigo
- `POST /players/{id}/dano/{dano}` — aplica dano ao player
- `POST /players/{id}/recuperar/{quantidade}` — recupera vida do player
- `GET /players/{id}/inventario` — lista inventário (filtros opcionais: `?tipo=CONSUMIVEL&raridade=RARO`)
- `POST /players/{id}/inventario/adicionar/{itemId}` — adiciona item ao inventário
- `POST /players/{id}/inventario/usar/{indice}` — usa item do inventário
- `POST /players/{id}/missao/{missaoId}` / `POST /players/{id}/missao/concluir` — aceita/conclui missão

### Inimigos (`/inimigos`), Itens (`/itens`) e Missões (`/missoes`)
- `GET /inimigos?tipo=GOBLIN&vivo=true` | `POST /inimigos` | `POST /inimigos/{id}/atacar/{playerId}`
- `GET /itens?tipo=CONSUMIVEL&raridade=RARO&nome=poção` | `POST /itens`
- `GET /missoes` | `POST /missoes` | `POST /missoes/{id}/iniciar` | `POST /missoes/{id}/concluir`

---

## 7. Roteiro Rápido de Demonstração (`curl` / Postman)

```bash
# 1. Consultar players iniciais e filtrar por classe (Streams + lambda)
curl "http://localhost:8080/players?classe=GUERREIRO&vivo=true"

# 2. Combate e cura
curl -X POST http://localhost:8080/players/1/atacar/1
curl -X POST http://localhost:8080/inimigos/1/atacar/1
curl -X POST http://localhost:8080/players/1/recuperar/10

# 3. Visualizar a árvore binária AVL e percorrer a aventura
curl http://localhost:8080/aventura/arvore
curl -X POST http://localhost:8080/aventura/1/iniciar
curl -X POST http://localhost:8080/aventura/1/escolher/ESQUERDA
curl -X POST http://localhost:8080/aventura/1/escolher/ESQUERDA

# 4. Filtrar itens por raridade (Streams + lambda)
curl "http://localhost:8080/itens?raridade=RARO"

# 5. Demonstrar tratamento de exceções (404 e 400)
curl http://localhost:8080/players/999
curl -X POST http://localhost:8080/players/1/inventario/usar/99
```
