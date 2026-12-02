# Trabalho Final - Aventura Solo com Spring Boot

- **Disciplina:** Linguagem de Programação II (Java)
- **Modalidade:** Trabalho em grupo
- **Data de apresentação:** 02/12/2026
- **Valor:** 4,0 pontos

---

## 1. Objetivo

Evoluir o projeto **Aventura Solo**, desenvolvido nas unidades anteriores, incorporando os conhecimentos de orientação a objetos, Java avançado, Spring Boot, APIs REST, tratamento de exceções e árvores binárias.

O objetivo é aprimorar o funcionamento e a organização do jogo, aplicando os conceitos estudados durante a disciplina.

Não será necessário utilizar banco de dados. As informações poderão ser armazenadas temporariamente em memória, utilizando Collections do Java.

---

## 2. Requisitos obrigatórios

1. Reaproveitar e aprimorar as classes e funcionalidades do projeto Aventura Solo desenvolvido anteriormente.
2. Implementar personagens, inimigos, itens e pelo menos três cenários diferentes.
3. Aplicar encapsulamento, herança, polimorfismo e interfaces.
4. Utilizar Collections para armazenar personagens, itens ou informações do jogo.
5. Implementar pelo menos uma operação utilizando Streams e expressões lambda.
6. Utilizar Spring Boot para executar a aplicação.
7. Desenvolver uma API REST que permita realizar ações do jogo, como atacar, recuperar vida, consultar personagens e avançar nos cenários.
8. Implementar uma árvore binária de decisões, permitindo ao jogador escolher diferentes caminhos durante a aventura.
9. Implementar tratamento de exceções para situações como personagem inexistente, vida insuficiente ou item indisponível.
10. Organizar o código em pacotes, separando as responsabilidades das classes.
11. Entregar o projeto Maven completo, acompanhado de um arquivo `README` com instruções para execução.

---

## 3. Aplicação dos conteúdos da disciplina

| Conteúdo | Aplicação na Aventura Solo |
| :--- | :--- |
| **Classes e objetos** | Personagem, Inimigo, Item e Cenário |
| **Encapsulamento** | Controle dos atributos do personagem |
| **Herança** | Guerreiro e Mago herdando de Personagem |
| **Polimorfismo** | Diferentes formas de atacar |
| **Interfaces** | Interface `Combatente` |
| **Exceções** | Personagem inexistente, vida insuficiente ou item indisponível |
| **Collections** | Inventário e lista de personagens |
| **Streams e lambdas** | Filtragem de itens e personagens |
| **Maven** | Organização e gerenciamento do projeto |
| **Spring Boot** | Inicialização e execução da aplicação |
| **API REST** | Execução das ações do jogo por endpoints |
| **Árvores binárias** | Representação das escolhas e dos caminhos |
| **Testes** | Verificação de ataques, cura e movimentação |

---

## 4. Apresentação final

Cada grupo terá **6 minutos** para apresentar o projeto.

Durante a apresentação, os integrantes deverão:

1. Explicar a proposta e a história da aventura.
2. Apresentar as principais funcionalidades do projeto.
3. Demonstrar as requisições da API REST.
4. Explicar o funcionamento da árvore binária utilizada no jogo.
5. Apresentar os testes implementados.

Todos os integrantes deverão participar da apresentação e demonstrar conhecimento sobre o código desenvolvido.

---

## 5. Entrega

Cada grupo deverá entregar:

- Código-fonte completo do projeto.
- Arquivo `pom.xml` com as dependências necessárias.
- Arquivo `README` com as instruções para executar e testar o jogo.
- Projeto organizado e funcional para apresentação.

### Observações importantes

- Não será obrigatório utilizar banco de dados.
- Não será obrigatório desenvolver uma interface gráfica.
- O jogo poderá ser demonstrado por meio de requisições HTTP utilizando Postman ou ferramenta equivalente.
- As informações poderão permanecer armazenadas em memória durante a execução.
- O projeto deverá representar uma evolução da Aventura Solo desenvolvida anteriormente, e não uma aplicação totalmente diferente.