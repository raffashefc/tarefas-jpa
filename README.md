# Tarefas JPA

API de tarefas em Spring Boot feita na trilha Elas Tech para treinar a persistência com JPA: entidade, repository, service e controller, com o banco H2 gravando em arquivo.

**Stack:** Java 21 · Spring Boot 3.5 · Spring Web · Spring Data JPA · H2 · JUnit 5

## Demonstração

![Demonstração da API](docs/demonstracao.gif)

## Como rodar

```powershell
git clone https://github.com/raffashefc/tarefas-jpa.git
```

Abra a pasta no IntelliJ ou no VS Code (com o Extension Pack for Java) e rode `TarefasApplication`. A API sobe em http://localhost:8080/tarefas.

Pelo terminal, com Maven instalado: `mvn spring-boot:run`. Testes: `mvn test`.

## Rotas

| Método | Rota | O que faz |
|---|---|---|
| GET | `/tarefas` | lista as tarefas |
| POST | `/tarefas` | cadastra uma tarefa e responde 201 |

Exemplo de corpo do POST:

```json
{ "titulo": "Estudar JPA", "feita": false }
```

## Banco de dados

Os dados ficam na pasta `./dados` e continuam lá depois de reiniciar. Para ver as tabelas, abra http://localhost:8080/h2-console com a JDBC URL `jdbc:h2:file:./dados/tarefas`, usuário `sa` e senha vazia.

O passo a passo completo está em [DOC.md](DOC.md).
