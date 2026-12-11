# Atividade Spring 2: Tarefas com JPA e H2 — passo a passo

Uma API de tarefas com as quatro camadas (model → repository → service → controller) e os dados guardados num banco H2 **em arquivo**, que continuam lá depois de reiniciar.

## Como rodar

1. Abrir a pasta `tarefas-jpa` no IntelliJ e dar play em `TarefasApplication`.
2. Testar no Postman (o navegador só faz GET).
3. Console do H2: `http://localhost:8080/h2-console`. JDBC URL `jdbc:h2:file:./dados/tarefas`, usuário e senha **vazios**.

## Estrutura

```
tarefas-jpa/
├── pom.xml                 web + data-jpa + h2
└── src/main/
    ├── java/com/elastech/tarefas/
    │   ├── TarefasApplication.java
    │   ├── model/Tarefa.java
    │   ├── repository/TarefaRepository.java
    │   ├── service/TarefaService.java
    │   └── controller/TarefaController.java
    └── resources/application.properties
```

Fluxo de uma requisição: **Postman → Controller → Service → Repository → banco H2**, e a resposta volta pelo mesmo caminho como JSON.

---

## Questão 1 — O model `Tarefa`

```java
@Entity
public class Tarefa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private boolean feita;

    public Tarefa() { }                                  // o JPA precisa dele
    public Tarefa(String titulo, boolean feita) { ... }

    public Long getId() { ... }        public void setId(Long id) { ... }
    public String getTitulo() { ... }  public void setTitulo(String titulo) { ... }
    public boolean isFeita() { ... }   public void setFeita(boolean feita) { ... }
}
```

O que cada peça faz:
- `@Entity` (de `jakarta.persistence`): "esta classe vira uma tabela". A tabela se chama `TAREFA`.
- `@Id`: a chave primária.
- `@GeneratedValue(strategy = GenerationType.IDENTITY)`: quem gera o número do id é o próprio banco (1, 2, 3...).
- O id é `Long`, e não `long`: começa `null`, e id `null` faz o JPA entender que é um cadastro novo (INSERT).
- **Construtor vazio:** como escrevemos um construtor com parâmetros, o Java para de criar o vazio sozinho. Sem ele o POST até funciona, mas o GET quebra, porque o JPA usa o construtor vazio pra montar os objetos que lê do banco.
- **Getter de boolean:** é `isFeita()`, não `getFeita()`. No JSON o campo continua aparecendo como `"feita"`.

## Questão 2 — O repository

```java
public interface TarefaRepository extends JpaRepository<Tarefa, Long> {
}
```

- É uma **interface**, sem corpo nenhum.
- `JpaRepository<Tarefa, Long>`: o primeiro tipo é a entidade, o segundo é o tipo do id. Com isso já vêm prontos `save`, `findAll`, `findById`, `deleteById`, `existsById`...
- **Ordem importa:** `JpaRepository<Long, Tarefa>` compila, mas a aplicação não sobe, porque o Spring tenta tratar o `Long` como entidade.
- Não precisa de `@Repository`: o Spring encontra a interface sozinho e cria a implementação.

## Questão 3 — O service

```java
@Service
public class TarefaService {

    private final TarefaRepository repository;

    public TarefaService(TarefaRepository repository) {   // injeção pelo construtor
        this.repository = repository;
    }

    public List<Tarefa> listar() { return repository.findAll(); }

    public Tarefa cadastrar(Tarefa tarefa) { return repository.save(tarefa); }
}
```

- `@Service`: avisa o Spring que esta classe é uma peça gerenciada por ele (a mesma do `RecadoService`).
- O service **não fala com o banco direto**: ele fala com o repository.
- O repository chega **pelo construtor**, e não com `new`. O Spring cria o objeto e entrega pronto (é o D do SOLID).
- `save` devolve a tarefa **já com o id** que o banco gerou.

## Questão 4 — O controller

```java
@RestController
@RequestMapping("/tarefas")
public class TarefaController {

    private final TarefaService service;

    public TarefaController(TarefaService service) { this.service = service; }

    @GetMapping
    public List<Tarefa> listar() { return service.listar(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Tarefa cadastrar(@RequestBody Tarefa tarefa) { return service.cadastrar(tarefa); }
}
```

- `@RestController` + `@RequestMapping("/tarefas")`: tudo devolve JSON, e todas as rotas começam com `/tarefas`.
- `@GetMapping`: buscar dados. `@PostMapping`: enviar dados.
- `@RequestBody`: converte o JSON do corpo num objeto `Tarefa`.
- `@ResponseStatus(HttpStatus.CREATED)`: o POST responde **201** em vez do 200 padrão.
- **Imports:** as anotações vêm de `org.springframework.web.bind.annotation`; o `HttpStatus` vem de `org.springframework.http`.

## Configuração do banco (`application.properties`)

```properties
spring.datasource.url=jdbc:h2:file:./dados/tarefas
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.h2.console.enabled=true
server.error.include-message=always
```

- `jdbc:h2:file:./dados/tarefas`: o banco é um **arquivo** na pasta `dados`. Com `jdbc:h2:mem:...` ele mora só na memória, e "reiniciou, sumiu".
- `ddl-auto=update`: cria a tabela se ela não existir, **sem apagar** o que já tem. Com `create`, ela seria recriada vazia a cada start.
- `show-sql=true`: mostra no console o SQL que o JPA gerou (dá pra ver o `insert into tarefa ...`).

## Questão 5 — Subindo e conferindo

1. Rodar e conferir no console que não houve erro.
2. `POST /tarefas` (Body → raw → JSON):
   ```json
   { "titulo": "Estudar JPA", "feita": false }
   ```
   → **201** com `{"id":1,"titulo":"Estudar JPA","feita":false}`
3. Cadastrar mais duas, uma com `"feita": true`.
4. `GET /tarefas` → as três.
5. Parar o servidor, rodar de novo, `GET /tarefas` → **as três continuam lá**.
6. No H2 console: `SELECT * FROM TAREFA;`

O que se vê no H2: o JPA deu à tabela o nome da classe em maiúsculas (`TAREFA`) e às colunas os nomes dos atributos (`ID`, `TITULO`, `FEITA`). Se um atributo tivesse nome composto, como `dataCriacao`, a coluna viraria `DATA_CRIACAO`.

**Resultado conferido de verdade** (o jar rodou num container, ganhou 3 POSTs e foi reiniciado):

```
POST 201 {"id":1,"titulo":"Estudar JPA","feita":false}
POST 201 {"id":2,"titulo":"Fazer o repository","feita":true}
POST 201 {"id":3,"titulo":"Testar no Postman","feita":false}
Depois de reiniciar: [{"id":1,...},{"id":2,...},{"id":3,...}]
```

Se as tarefas sumirem, o problema está na configuração do banco (URL `mem` ou `ddl-auto=create`), não no código.

## Erros comuns

| Sintoma | Causa |
|---|---|
| GET quebra com `No default constructor for entity` | faltou o construtor vazio |
| App não sobe com `Not a managed type: class java.lang.Long` | ordem trocada no `JpaRepository<...>` |
| POST dá 415 | Postman mandando Text em vez de JSON |
| `"feita"` sempre `false` | chave escrita diferente no JSON (`"Feita"`) |
| Dados somem ao reiniciar | URL `jdbc:h2:mem` ou `ddl-auto=create` |

O teste automático `TarefaApiTest` sobe a aplicação (num banco em memória, pra não sujar o arquivo), faz o POST e o GET e confere o 201 e o id.
