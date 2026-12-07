# Quest Tracker

O **Quest Tracker** é uma API REST em **Spring Boot (Java 21)** para gerenciamento de tarefas (*quests*), subtarefas e fila de execução priorizada, construída sobre **estruturas de dados implementadas manualmente** (`ArvoreAVL`, `ListaEncadeada` e `FilaDePrioridade`).

Além das operações CRUD e de fluxo, o backend expõe endpoints de **inspeção estrutural (Modo Raio-X)** para visualizar em tempo real os nós balanceados da Árvore AVL, o caminho percorrido em buscas $O(\log n)$ e o array interno do Max-Heap com desempate FIFO.

---

## Arquitetura e Onde Cada Estrutura Atua

```text
backend/src/main/java/com/ads/quest_tracker/
├── QuestTrackerApplication.java        # Ponto de entrada Spring Boot
├── controller/                         # Endpoints REST e tratamento global de erros
│   ├── TarefaController.java           # /api/tasks (inclui /tree e /{id}/trace)
│   ├── SubtarefaController.java        # /api/tasks/{taskId}/subtasks
│   ├── FilaExecucaoController.java     # /api/execution-queue (inclui /heap)
│   └── ManipuladorGlobalExcecoes.java  # Mapeia exceções para 400 / 404 / 409
├── dto/                                # Records de resposta JSON
├── model/                              # Entidades de domínio (Tarefa, Subtarefa, enums)
├── service/                            # Regras de negócio e persistência em snapshot
└── structures/                         # Estruturas de dados implementadas do zero
    ├── avl/                            # ArvoreAVL e NoAVL
    ├── linkedlist/                     # ListaEncadeada e No
    └── priorityqueue/                  # FilaDePrioridade (Max-Heap)
```

### 1. `ArvoreAVL` (`TarefaService`)
* **Onde atua:** armazena e indexa todas as `Tarefa`s pelo `id` (`Comparator.comparing(Tarefa::obterId)`).
* **Como funciona:** mantém o balanceamento automático com rotações simples (LL, RR) e duplas (LR, RL), garantindo busca, inserção e remoção em $O(\log n)$.
* **Recursos expostos:**
  * Listagem ordenada por ID via percurso **em-ordem** (`GET /api/tasks`).
  * Exportação recursiva da árvore (`valor`, `altura`, `fatorBalanceamento`, `esquerda`, `direita`) em `GET /api/tasks/tree`.
  * Rastreamento passo a passo dos IDs visitados da raiz até o alvo em `GET /api/tasks/{id}/trace`.

### 2. `ListaEncadeada` (`Tarefa` e `SubtarefaService`)
* **Onde atua:** cada `Tarefa` mantém suas `Subtarefa`s em uma `ListaEncadeada<Subtarefa>` própria, preservando a ordem encadeada das etapas (`inicio → ... → fim`).
* **Regras de fluxo implementadas:**
  * Uma tarefa **só pode ser finalizada (`COMPLETED`) quando não houver subtarefas pendentes** — tanto na atualização direta (`PUT /api/tasks/{id}`, `PATCH /api/tasks/{id}/status`) quanto na execução pela fila (`POST /api/execution-queue/execute`). Caso contrário, a API retorna **HTTP `409 Conflict`**.
  * Concluir todas as subtarefas de uma tarefa `PENDING` ou `IN_PROGRESS` **mantém o status manual** (não conclui a tarefa automaticamente).
  * Reabrir ou alternar para pendente uma subtarefa de uma tarefa `COMPLETED` retorna automaticamente a tarefa pai para `IN_PROGRESS`.

### 3. `FilaDePrioridade` (`FilaExecucaoService`)
* **Onde atua:** organiza as tarefas enfileiradas para execução em um **Max-Heap binário** baseado em array (`Object[] heap`).
* **Critério de ordenação:** nível da `Prioridade` (`URGENT(4) > HIGH(3) > MEDIUM(2) > LOW(1)`), usando um contador `sequencia` crescente para garantir **desempate FIFO** (quem entrou primeiro na mesma prioridade executa antes).
* **Sincronização com tarefas:** concluir uma tarefa remove-a da fila; alterar a prioridade de uma tarefa já enfileirada reorganiza o heap; excluir uma tarefa também a remove da fila.
* **Inspeção do Heap:** `GET /api/execution-queue/heap` retorna os elementos na ordem exata do array interno (`0..n-1`) com `index`, `sequence` e `task`.

---

## Pré-requisitos e Como Executar

### Pré-requisitos
* **Java Development Kit (JDK) 21** instalado e configurado no `PATH` (`JAVA_HOME`).
* Não é necessário instalar Gradle ou banco de dados externo: o projeto usa **Gradle Wrapper** e persistência local em arquivo JSON.

### Subir o Backend

Na pasta `backend/`:

* **Windows (PowerShell / CMD):**
  ```powershell
  cd backend
  .\gradlew.bat bootRun
  ```
* **Linux / macOS:**
  ```bash
  cd backend
  ./gradlew bootRun
  ```

A aplicação sobe por padrão na porta **8080** (`http://localhost:8080`).

### Rodar os Testes Automatizados

Na pasta `backend/`:

* **Windows:**
  ```powershell
  cd backend
  .\gradlew.bat test
  ```
* **Linux / macOS:**
  ```bash
  cd backend
  ./gradlew test
  ```

Os testes cobrem as estruturas (`AVLTreeTest`, `AVLNodeTest`, `LinkedListTest`, `NodeTest`, `PriorityQueueTest`), os serviços (`TaskServiceTest`, `SubtaskServiceTest`, `ExecutionQueueServiceTest`, `SnapshotPersistenceServiceTest`, `QuestTrackerIntegrationTest`) e a camada HTTP (`QuestTrackerApiTest`).

---

## Persistência em Snapshot (`data/questtracker-snapshot.json`)

O `PersistenciaSnapshotService` mantém o estado em disco sem necessidade de banco de dados:

* **Caminho padrão:** `data/questtracker-snapshot.json` (relativo ao diretório de execução; configurável via propriedade `questtracker.snapshot-path` no `application.yaml` ou variável/argumento Spring).
* **Inicialização:** ao subir a aplicação (`@PostConstruct`), se o arquivo existir, as tarefas, suas subtarefas e os IDs da fila de execução são restaurados na `ArvoreAVL`, `ListaEncadeada` e `FilaDePrioridade`.
* **Salvamento automático:** toda mutação nos serviços `TarefaService`, `SubtarefaService` e `FilaExecucaoService` grava o snapshot de forma atômica (arquivo temporário + substituição).

---

## Principais Endpoints da API REST

### Tarefas & Árvore AVL (`/api/tasks`)

| Método | Endpoint | Descrição |
| :--- | :--- | :--- |
| `POST` | `/api/tasks` | Cadastra uma nova tarefa (`id` opcional; gerado automaticamente se omitido) |
| `GET` | `/api/tasks` | Lista todas as tarefas ordenadas por `id` (percurso em-ordem da AVL) |
| `GET` | `/api/tasks/pending` | Lista apenas tarefas com status `PENDING` |
| `GET` | `/api/tasks/{id}` | Busca uma tarefa por `id` na `ArvoreAVL` (`404` se não existir) |
| `PUT` | `/api/tasks/{id}` | Atualiza `title`, `description`, `priority` e/ou `status` (`409` se tentar concluir com subtarefas pendentes) |
| `PATCH` | `/api/tasks/{id}/status` | Atualiza somente o `status` (`PENDING`, `IN_PROGRESS`, `COMPLETED`) |
| `DELETE` | `/api/tasks/{id}` | Remove a tarefa da AVL e da fila de execução, se enfileirada |
| `GET` | `/api/tasks/count` | Retorna a quantidade total de tarefas na AVL |
| `GET` | `/api/tasks/empty` | Retorna `true` se a AVL estiver vazia |
| `GET` | `/api/tasks/tree` | **(Raio-X)** Retorna `size`, `height` e a árvore recursiva com `value`, `height`, `balanceFactor`, `left` e `right` |
| `GET` | `/api/tasks/{id}/trace` | **(Raio-X)** Rastreia a busca por `id` retornando `targetId`, `found`, `comparisons`, `visitedIds` e `task` |

#### Exemplo de criação de tarefa (`POST /api/tasks`)
```json
{
  "title": "Implementar Modo Raio-X",
  "description": "Expor estrutura da AVL e do Heap",
  "priority": "HIGH",
  "status": "PENDING"
}
```
> **Valores aceitos:**
> * `priority`: `LOW`, `MEDIUM`, `HIGH`, `URGENT`
> * `status`: `PENDING`, `IN_PROGRESS`, `COMPLETED`

---

### Subtarefas & Lista Encadeada (`/api/tasks/{taskId}/subtasks`)

| Método | Endpoint | Descrição |
| :--- | :--- | :--- |
| `POST` | `/api/tasks/{taskId}/subtasks` | Adiciona subtarefa ao final da `ListaEncadeada` (`id` opcional) |
| `GET` | `/api/tasks/{taskId}/subtasks` | Lista todas as subtarefas da tarefa na ordem da lista encadeada |
| `GET` | `/api/tasks/{taskId}/subtasks/pending` | Lista apenas as subtarefas não concluídas |
| `PUT` | `/api/tasks/{taskId}/subtasks/{subtaskId}` | Atualiza `title` e/ou `description` da subtarefa |
| `PATCH` | `/api/tasks/{taskId}/subtasks/{subtaskId}/complete` | Marca a subtarefa como concluída (`completed: true`) |
| `PATCH` | `/api/tasks/{taskId}/subtasks/{subtaskId}/toggle` | Alterna conclusão; se voltar a pendente em tarefa `COMPLETED`, reabre a tarefa para `IN_PROGRESS` |
| `PATCH` | `/api/tasks/{taskId}/subtasks/{subtaskId}/reopen` | Reabre explicitamente uma subtarefa concluída (`completed: false`) |
| `DELETE` | `/api/tasks/{taskId}/subtasks/{subtaskId}` | Remove a subtarefa da `ListaEncadeada` |

---

### Fila de Execução & Heap (`/api/execution-queue`)

| Método | Endpoint | Descrição |
| :--- | :--- | :--- |
| `POST` | `/api/execution-queue/{taskId}` | Enfileira uma tarefa não concluída na `FilaDePrioridade` |
| `GET` | `/api/execution-queue/next` | Consulta a próxima tarefa no topo do heap (`204 No Content` se vazia) |
| `POST` | `/api/execution-queue/execute` | Executa e conclui (`COMPLETED`) a próxima tarefa (`204` se vazia; `409` se tiver subtarefas pendentes) |
| `GET` | `/api/execution-queue` | Lista as tarefas na ordem efetiva de execução (prioridade + FIFO) |
| `GET` | `/api/execution-queue/heap` | **(Raio-X)** Retorna o array interno do heap (`index`, `sequence`, `task`) na posição `0..n-1` |
| `GET` | `/api/execution-queue/size` | Retorna o tamanho atual da fila |
| `GET` | `/api/execution-queue/pending` | Retorna `true` se houver tarefas na fila |

---

### Tratamento Padrão de Erros

Todas as exceções tratadas pelo `ManipuladorGlobalExcecoes` retornam JSON padronizado:

```json
{
  "status": 409,
  "error": "Conflict",
  "message": "Não é possível concluir a tarefa 1 enquanto houver subtarefas pendentes."
}
```

* **`400 Bad Request`:** parâmetros nulos/inválidos, título em branco ou JSON malformado.
* **`404 Not Found`:** tarefa ou subtarefa inexistente.
* **`409 Conflict`:** violação de estado (ex.: concluir tarefa com subtarefas pendentes ou enfileirar tarefa duplicada).
