# Especificação das Telas — Quest Tracker

Este documento define o comportamento visual, os componentes e os endpoints consumidos por cada tela do **Quest Tracker**, unindo um gerenciador de tarefas funcional com a visualização das três estruturas de dados do projeto (`ArvoreAVL`, `ListaEncadeada` e `FilaDePrioridade`).

---

## Layout Global e Navegação

Presente em todas as visões como barra superior fixa:

* **Identidade:** Logo/título **Quest Tracker**.
* **Indicadores rápidos:** Total de tarefas na AVL (`GET /api/tasks/count`) e tamanho atual da fila (`GET /api/execution-queue/size`).
* **Navegação principal (Abas ou Switch):**
  * **Workspace** (uso diário: Fila de Execução + Catálogo de Tarefas).
  * **Modo Raio-X** (visualização interativa da Árvore AVL e do Heap).
* **Feedback global (Toast/Alerta):** Exibe mensagens de sucesso (ex.: *"Quest executada!"*) e erros tratados pelo backend (ex.: *"Tarefa já está na fila"*, *"Tarefa concluída não pode ser enfileirada"*).

---

## Tela 1: Workspace Principal ("Central de Quests")

Organizada em **duas colunas no desktop** (e empilhada no mobile: Fila no topo, Catálogo abaixo).

```text
+-----------------------------------------------------------------------+
|  Quest Tracker        [Workspace] [Modo Raio-X]     Tasks: 8 | Fila: 3|
+-----------------------------------------------------------------------+
|  FILA DE EXECUÇÃO (Heap)      |  CATÁLOGO DE TAREFAS (Árvore AVL)     |
|                               |                                       |
|  [ PRÓXIMA QUEST ]            |  [+ Nova Tarefa]  [Buscar por ID: __] |
|  #12 - Corrigir Bug Crítico   |  Filtros: (Todas) (Pendentes) (...)   |
|  Prioridade: URGENT           |                                       |
|  Subtarefas: 2/3              |  +---------------+  +---------------+ |
|  [  Executar Próxima  ]       |  | #10 Título    |  | #12 Título    | |
|                               |  | MEDIUM | PEND |  | URGENT | PEND | |
|  Na Fila (2 restantes):       |  | [Enfileirar]  |  | [Na Fila ✓]   | |
|  2. #05 - Revisar PR (HIGH)   |  +---------------+  +---------------+ |
|  3. #10 - Escrever Docs (MED) |                                       |
+-------------------------------+---------------------------------------+
```

### Coluna Esquerda — Fila de Execução (`FilaDePrioridade`)
* **Card "Próxima Quest" (`GET /api/execution-queue/next`):**
  * Mostra a tarefa no topo do heap: `id`, `title`, `description` resumida, badge de `priority` e progresso de `subtasks` (`concluídas/total`).
  * Botão principal **"Executar Próxima"** (`POST /api/execution-queue/execute`), que conclui a tarefa (`COMPLETED`) e atualiza automaticamente a fila e o catálogo.
  * **Estado vazio (`204 No Content`):** Card informativo *"Nenhuma quest na fila. Enfileire uma tarefa do catálogo ao lado."*
* **Lista "Na Fila" (`GET /api/execution-queue`):**
  * Lista ordenada exatamente pela prioridade do heap + ordem de chegada.
  * Cada item mostra posição (`#2`, `#3`...), título, badge de prioridade e clique para abrir o detalhe da tarefa.

### Coluna Direita — Catálogo de Tarefas (`ArvoreAVL`)
* **Barra de ferramentas:**
  * Botão **"+ Nova Tarefa"** (abre Modal de Criação).
  * Campo **"Buscar por ID"** (`GET /api/tasks/{id}`): busca direta na AVL; destaca o card encontrado ou exibe estado *"ID não encontrado"*.
  * Filtros rápidos por status: `Todas` (`GET /api/tasks`), `Pendentes` (`GET /api/tasks/pending`), `Em Progresso` e `Concluídas` (filtragem no cliente sobre a lista ordenada).
* **Grid/Lista de Cards:**
  * Cada card exibe: `#id`, `title`, badge de `priority` (`LOW`, `MEDIUM`, `HIGH`, `URGENT`), badge de `status` (`PENDING`, `IN_PROGRESS`, `COMPLETED`) e resumo de subtarefas (`2/4 etapas`).
  * Botão **"Enfileirar"** (`POST /api/execution-queue/{taskId}`):
    * Fica desabilitado com rótulo *"Na Fila"* se a tarefa já estiver enfileirada.
    * Fica oculto ou desabilitado se `status == COMPLETED`.
  * Clicar no card abre a **Tela 2 (Drawer de Detalhe)**.

---

## Tela 2: Drawer de Detalhe da Tarefa (`ListaEncadeada`)

Painel lateral direito (ou modal) que abre sobre o Workspace sem tirar o usuário do contexto.

### Cabeçalho e Dados da Tarefa
* Exibe `#id` (somente leitura) e campos editáveis para `title`, `description`, `priority` e `status` (`PUT /api/tasks/{id}` / `PATCH /api/tasks/{id}/status`).
* Aviso visual caso a alteração de `priority` reordene a tarefa dentro da Fila de Execução, ou caso mudar para `COMPLETED` a remova da fila.
* Botão **"Excluir Tarefa"** (`DELETE /api/tasks/{id}`) com confirmação.

### Seção de Subtarefas (`ListaEncadeada<Subtarefa>`)
Inclui um **switch de visualização** no topo da seção:

1. **Visão Checklist (Padrão — Estilo Trilha/Cadeia):**
   * Lista vertical onde uma linha conectora liga os itens de cima para baixo, reforçando a ideia de etapas encadeadas.
   * Cada subtarefa mostra: checkbox de conclusão (`PATCH /api/tasks/{taskId}/subtasks/{subtaskId}/complete` e futuro toggle), título, descrição opcional, botão de editar e botão de remover (`DELETE /api/tasks/{taskId}/subtasks/{subtaskId}`).
   * Rodapé da lista: formulário rápido **"+ Adicionar etapa"** (`POST /api/tasks/{taskId}/subtasks`).
2. **Visão Nós Encadeados (Raio-X Local):**
   * Mostra a mesma lista desenhada como nós de memória ligados por setas:
     `[HEAD] → [#1 | Título | ✓ | next] → [#2 | Título | ○ | next] → null`
   * Ao adicionar ou remover uma subtarefa, o usuário vê o encadeamento sendo atualizado em tempo real.

---

## Tela 3: Modal de Nova Tarefa

Aberta pelo botão **"+ Nova Tarefa"** no Workspace (`POST /api/tasks`).

* **Campos:**
  * **ID (opcional):** numérico positivo; se deixado em branco, o backend gera o próximo ID disponível.
  * **Título (obrigatório):** texto não vazio.
  * **Descrição (opcional):** área de texto.
  * **Prioridade (obrigatória):** seletor visual com cores (`LOW`, `MEDIUM`, `HIGH`, `URGENT`).
  * **Status inicial:** padrão `PENDING` (opções `PENDING`, `IN_PROGRESS`, `COMPLETED`).
* **Ação opcional de conveniência:** checkbox *"Já enviar para a Fila de Execução ao criar"* (chama `POST /api/execution-queue/{taskId}` em seguida, se não for `COMPLETED`).

---

## Tela 4: Modo Raio-X ("Laboratório das Estruturas")

Tela dedicada a tornar visíveis as estruturas internas do backend com os **mesmos dados reais** do Workspace. Dividida em duas sub-abas ou painéis empilhados:

### Painel A: Árvore AVL (`GET /api/tasks/tree` e `GET /api/tasks/{id}/trace`)
* **Diagrama em Árvore:**
  * Cada nó exibe `#id`, título resumido, **altura (`h`)** e **fator de balanceamento (`fb`)**.
  * Cores sutis indicam o status ou prioridade da tarefa.
* **Simulador de Busca $O(\log n)$:**
  * Input *"Rastrear busca por ID"*: ao buscar, destaca em sequência os nós visitados da raiz até o alvo (ex.: `Raiz #10 → Dir #20 → Esq #15`), exibindo quantas comparações foram feitas.
* **Estado vazio:** Mensagem *"Árvore AVL vazia. Cadastre uma tarefa no Workspace para visualizar os nós e o balanceamento."*

### Painel B: Fila de Prioridade / Heap (`GET /api/execution-queue/heap`)
* **Alternador de visão:** **Árvore Binária do Heap** ↔ **Array em Memória**.
* **Visão Árvore Binária:**
  * Mostra a raiz no topo (sempre a próxima tarefa a ser executada) e os filhos à esquerda/direita (`2i + 1` e `2i + 2`).
  * Cada nó exibe `#id`, `prioridade` e `sequencia` (deixando explícito o desempate por ordem de chegada entre tarefas de mesma prioridade).
* **Visão Array:**
  * Blocos horizontais indexados `[0]`, `[1]`, `[2]`... correspondendo diretamente ao array interno do heap.

---

## Resumo do Mapeamento Tela ↔ Backend

| Tela / Componente | Endpoints já existentes | Endpoints planejados (Refatoração) |
| :--- | :--- | :--- |
| **Fila de Execução** | `GET /api/execution-queue`, `/next`, `/size`, `POST /execute`, `POST /{taskId}` | — |
| **Catálogo AVL** | `GET /api/tasks`, `/pending`, `/{id}`, `/count`, `POST`, `PUT`, `PATCH`, `DELETE` | — |
| **Drawer Subtarefas** | `GET /subtasks`, `POST /subtasks`, `PATCH .../complete`, `DELETE .../{subtaskId}` | `PUT .../{subtaskId}`, `PATCH .../toggle` |
| **Modo Raio-X (AVL)** | — | `GET /api/tasks/tree`, `GET /api/tasks/{id}/trace` |
| **Modo Raio-X (Heap)** | — | `GET /api/execution-queue/heap` |
