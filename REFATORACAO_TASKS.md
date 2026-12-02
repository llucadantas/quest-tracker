# Plano de Refatoração e Divisão de Tasks — Quest Tracker

Este documento organiza a refatoração do projeto **Quest Tracker** com base no estado atual do repositório (`backend/` em Spring Boot com `ArvoreAVL`, `ListaEncadeada` e `FilaDePrioridade` + `PersistenciaSnapshotService`), preparando o sistema para ter um **frontend funcional** com **visualização das estruturas de dados (Modo Raio-X)**.

---

## Visão Geral da Divisão

| Responsável | Foco Principal |
| :--- | :--- |
| **Lucas** | DTOs/Models, CORS/Eventos de Persistência e Frontend (Workspace + Drawer + Modo Raio-X) |
| **Yezus** | Fluxo de Subtarefas, Documentação (`README.MD`) e Endpoints de Inspeção das Estruturas (AVL e Heap) |

---

## Tasks do Lucas

### L1. Separar Models de Domínio dos DTOs de Resposta
* **Contexto atual:** `Tarefa` e `Subtarefa` possuem anotações Jackson (`@JsonProperty`, `@JsonIgnore`, `@JsonCreator`) misturadas com a lógica de domínio, e os controllers retornam as entidades diretamente.
* **O que fazer:**
  * Criar records/DTOs de resposta (`TarefaResponse`, `SubtarefaResponse`) no pacote de controller ou `dto`.
  * Remover a dependência de serialização JSON direta de `Tarefa` e `Subtarefa`, mantendo os models puros.
  * Atualizar `TarefaController`, `SubtarefaController` e `FilaExecucaoController` para retornar os DTOs.
* **Critério de aceite:** Todos os endpoints continuam retornando o mesmo contrato JSON esperado pelos testes atuais (`QuestTrackerIntegrationTest` passando).

### L2. Configuração de CORS e Desacoplamento de Eventos de Persistência
* **Contexto atual:** Não há configuração explícita de CORS para um frontend local; `TarefaService`, `SubtarefaService` e `FilaExecucaoService` usam callbacks manuais (`volatile Runnable aoAlterar`) ligados ao `PersistenciaSnapshotService`.
* **O que fazer:**
  * Configurar CORS global (`WebMvcConfigurer`) liberando a origem do frontend em desenvolvimento (ex.: `http://localhost:5173` ou `3000`).
  * *(Opcional/Desejável)* Substituir o callback `definirAoAlterar` por eventos do Spring (`ApplicationEventPublisher` + `@EventListener`) para reduzir acoplamento entre os serviços e a persistência.
* **Critério de aceite:** Requisições do navegador local funcionam sem bloqueio de CORS e o snapshot em `data/questtracker-snapshot.json` continua sendo salvo após cada mutação.

### L3. Setup do Frontend + Tela Principal (Workspace)
* **Contexto atual:** O repositório possui apenas `backend/`.
* **O que fazer:**
  * Criar a estrutura inicial do frontend (ex.: `frontend/` com React/Vite ou HTML+JS modular, conforme preferência da dupla).
  * Implementar o **Workspace Principal** consumindo os endpoints já prontos:
    * **Coluna Fila de Execução:** card de destaque "Próxima Quest" (`GET /api/execution-queue/next`), botão "Executar Próxima" (`POST /api/execution-queue/execute`) e lista da fila (`GET /api/execution-queue`).
    * **Coluna Catálogo de Tarefas:** listagem da AVL (`GET /api/tasks`), busca por ID (`GET /api/tasks/{id}`), filtros de status, criação/edição e botão "Enfileirar".
* **Critério de aceite:** É possível gerenciar tarefas e executar a fila de prioridade ponta a ponta pela interface web.

### L4. Drawer de Subtarefas (Lista Encadeada) + Tela/Modo Raio-X
* **Contexto atual:** Depende dos endpoints de inspeção das tasks **Y3** e **Y4** para a parte do Raio-X (pode começar com mocks até o Yezus finalizar).
* **O que fazer:**
  * **Detalhe da Tarefa (Drawer/Modal):** exibir subtarefas em formato de trilha/cadeia conectada, com toggle para visualizar os nós encadeados (`head → nó → nó → null`).
  * **Modo Raio-X (Aba ou Toggle):**
    * Visualizador da **Árvore AVL** (`GET /api/tasks/tree`) destacando o caminho da busca por ID (`GET /api/tasks/{id}/trace`).
    * Visualizador do **Heap** (`GET /api/execution-queue/heap`) alternando entre lista e árvore binária.
* **Critério de aceite:** Todas as ações do usuário no Workspace atualizam visualmente a AVL, a Lista Encadeada e o Heap no Modo Raio-X.

---

## Tasks do Yezus

### Y1. Completar Operações de `Subtarefa` e Regras de Fluxo
* **Contexto atual:** `SubtarefaController` só permite adicionar, listar, listar pendentes, marcar como concluída (`PATCH .../complete`) e remover. Não é possível editar ou desmarcar uma subtarefa concluída por engano.
* **O que fazer:**
  * Adicionar suporte no `SubtarefaService` e `SubtarefaController` para:
    * Atualizar título/descrição da subtarefa (`PUT /api/tasks/{taskId}/subtasks/{subtaskId}`).
    * Alternar/reabrir subtarefa concluída (`PATCH /api/tasks/{taskId}/subtasks/{subtaskId}/toggle` ou `reopen`).
  * Validar comportamento quando uma tarefa em `IN_PROGRESS` ou `PENDING` tem todas as subtarefas concluídas (definir regra clara: mantém manual ou atualiza status).
  * Cobrir os novos fluxos em `SubtaskServiceTest`.
* **Critério de aceite:** Usuário consegue criar, editar, concluir, reabrir e remover subtarefas com testes automatizados passando.
* UM USUARIO SÓ PODE FINALIZAR UMA TAREFA SE SUAS SUBTAREFAS ESTIVEREM FINALIZADAS

### Y2. Documentação do Projeto (`README.MD`)
* **Contexto atual:** O arquivo `README.MD` na raiz está vazio.
* **O que fazer:**
  * Documentar o propósito do **Quest Tracker** e onde cada estrutura atua (`ArvoreAVL`, `ListaEncadeada`, `FilaDePrioridade`).
  * Documentar como rodar o backend (`./gradlew bootRun` / `gradlew.bat test`), onde fica o snapshot (`data/questtracker-snapshot.json`) e listar os principais endpoints da API.
* **Critério de aceite:** Qualquer pessoa (ou avaliador) consegue subir o projeto e entender a arquitetura lendo apenas o `README.MD`.


### Y3. Expor Inspeção Estrutural da `ArvoreAVL` (Modo Raio-X)
* **Contexto atual:** `ArvoreAVL` expõe apenas `emOrdem()` (lista plana), o que impede o frontend de desenhar a árvore real.
* **O que fazer:**
  * Adicionar método de leitura estrutural na `ArvoreAVL` que retorne uma representação recursiva de cada `NoAVL` (`valor`, `altura`, `fatorBalanceamento`, `esquerda`, `direita`).
  * Adicionar método de busca com rastreamento de caminho (ex.: lista de IDs visitados da raiz até o alvo para ilustrar a busca $O(\log n)$).
  * Criar endpoints somente-leitura no `TarefaController` (ex.: `GET /api/tasks/tree` e `GET /api/tasks/{id}/trace`).
* **Critério de aceite:** Endpoint retorna a árvore balanceada fiel ao estado em memória, com testes unitários cobrindo árvore vazia, rotações e caminho de busca.


### Y4. Expor Inspeção Estrutural da `FilaDePrioridade` (Heap)
* **Contexto atual:** `FilaDePrioridade` retorna apenas `listar()` ordenado, escondendo a estrutura interna do heap (`Object[] heap` e `sequencia`).
* **O que fazer:**
  * Criar método na `FilaDePrioridade` e no `FilaExecucaoService` para expor um snapshot do array do heap com índice (`0..n-1`), tarefa e `sequencia` (mostrando o desempate FIFO).
  * Criar endpoint `GET /api/execution-queue/heap` no `FilaExecucaoController`.
* **Critério de aceite:** Endpoint retorna os nós na ordem exata do array do heap, permitindo desenhar tanto o array quanto a árvore binária no frontend.
