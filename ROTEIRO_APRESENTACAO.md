# Roteiro de Apresentação — Quest Tracker

**Apresentadores:** Lucas e Yezus  
**Duração sugerida:** 10 a 15 minutos  
**Foco:** Demonstração das funcionalidades + explicação técnica das estruturas de dados implementadas do zero (`ArvoreAVL`, `ListaEncadeada` e `FilaDePrioridade`) e como o código integra backend e frontend.

---

## Checklist Rápido Antes de Começar

1. Subir o backend com **JDK 21** na pasta `backend/`:
   ```powershell
   cd backend
   .\gradlew.bat bootRun
   ```
2. Abrir no navegador:
   - Workspace Principal: `http://localhost:8080/index.html`
   - Modo Raio-X: `http://localhost:8080/questtracker_estruturas_de_dados.html`
3. Deixar abertos na IDE os arquivos principais para mostrar o código rapidamente:
   - `ArvoreAVL.java` e `TarefaService.java`
   - `ListaEncadeada.java`, `Tarefa.java` e `SubtarefaService.java`
   - `FilaDePrioridade.java` e `FilaExecucaoService.java`
4. Se quiser começar com o estado limpo ou populado, conferir `data/questtracker-snapshot.json`.

---

## Visão Geral da Divisão

| Bloco | Responsável | Tema |
| :--- | :--- | :--- |
| **1. Abertura e Arquitetura** | **Lucas** | O que é o Quest Tracker, stack e fluxo geral |
| **2. Demo: Workspace + Raio-X (AVL)** | **Lucas** | Criar/buscar tarefas e mostrar o Modo Raio-X ao vivo |
| **3. Código: Árvore AVL** | **Lucas** | Como `ArvoreAVL` funciona (rotações, altura, `fb`, busca $O(\log n)$) |
| **4. Demo: Subtarefas e Regras de Fluxo** | **Yezus** | Checklist encadeado, bloqueio de conclusão (`409`) e reabertura |
| **5. Código: Lista Encadeada e Max-Heap** | **Yezus** | Como `ListaEncadeada` e `FilaDePrioridade` (Heap + FIFO) funcionam |
| **6. Persistência, Testes e Fechamento** | **Yezus + Lucas** | Snapshot JSON, suíte de testes e conclusão |

---

## Bloco 1 — Abertura e Arquitetura (Lucas)

### O que mostrar
- Tela inicial do **Workspace** (`http://localhost:8080/index.html`) e estrutura de pastas do projeto (`controller`, `dto`, `model`, `service`, `structures`).

### Fala sugerida (Lucas)
> "Olá! Nós somos o Lucas e o Yezus, e vamos apresentar o **Quest Tracker**, um gerenciador de tarefas (*quests*), subtarefas e fila de execução priorizada.  
> O diferencial técnico do projeto é que, em vez de usar coleções prontas da biblioteca padrão para o núcleo do sistema, nós implementamos **três estruturas de dados do zero** em Java 21 com Spring Boot: uma **Árvore AVL** para indexar as tarefas, uma **Lista Encadeada** para armazenar as subtarefas de cada tarefa, e uma **Fila de Prioridade baseada em Max-Heap** para controlar a ordem de execução.  
> A arquitetura separa claramente os controllers REST (`TarefaController`, `SubtarefaController`, `FilaExecucaoController`), os DTOs de resposta, os serviços com as regras de negócio e o pacote `structures`, além de um **Modo Raio-X** no frontend que lê o estado real dessas estruturas em memória."

### Pontos de atenção (Lucas)
- **Não confundir:** os DTOs (`TarefaResponse`, `ArvoreAVLResponse`, `NoHeapResponse`) existem para não expor as entidades de domínio diretamente na API.
- Se perguntarem onde os dados ficam salvos: explicar brevemente que não há banco externo; o `PersistenciaSnapshotService` salva um snapshot atômico em `data/questtracker-snapshot.json` após cada mutação.

---

## Bloco 2 — Demonstração: Workspace e Modo Raio-X da AVL (Lucas)

### O que mostrar na tela
1. No **Workspace**, criar 3 ou 4 tarefas com prioridades diferentes (ex.: `LOW`, `HIGH`, `URGENT`) usando **"+ Nova tarefa"** (com *"Adicionar à fila de execução"* marcado).
2. Usar a **busca por ID (`ID AVL`)** para localizar uma tarefa e mostrar o destaque no card.
3. Clicar em **Modo Raio-X** no cabeçalho (`questtracker_estruturas_de_dados.html`):
   - Mostrar o **Painel A (Árvore AVL)** com os nós, alturas (`h`) e fatores de balanceamento (`fb`).
   - Digitar um ID em **"Rastrear busca por ID"** e clicar em **Rastrear O(log n)** para destacar o caminho da raiz até o nó e o número de comparações.
   - Mostrar também o **Painel B (Max-Heap)** alternando entre **Árvore Binária** e **Array em Memória**.

### Fala sugerida (Lucas)
> "Aqui no Workspace temos o catálogo de tarefas à direita e a fila de execução à esquerda. Quando crio uma tarefa, ela entra automaticamente na Árvore AVL indexada pelo `id` e, se marcada, também entra no Heap de execução.  
> Se eu buscar por um ID aqui, a consulta vai direto na AVL. E para provar que a árvore está realmente balanceada em memória — e não apenas ordenada numa lista — nós criamos o **Modo Raio-X**.  
> Aqui no Painel A, o endpoint `GET /api/tasks/tree` retorna a topologia real dos nós com altura `h` e fator de balanceamento `fb`. E quando eu faço o rastreamento de busca por ID (`GET /api/tasks/{id}/trace`), o backend devolve exatamente os nós visitados a partir da raiz e quantas comparações foram feitas em $O(\log n)$."

### Pontos de atenção (Lucas)
- **Dica de demo:** criar tarefas em ordem crescente de ID (ex.: `#1`, `#2`, `#3`, `#4`) é ótimo para mostrar no Raio-X que a AVL **não virou uma lista degenerada** — ela rotacionou e manteve `fb` entre `-1`, `0` e `+1`.
- Ao clicar em um nó da AVL no Raio-X, lembrar que aparece o resumo da tarefa na parte inferior do painel.

---

## Bloco 3 — No Código: Como a `ArvoreAVL` Funciona (Lucas)

### O que mostrar no código
- `backend/src/main/java/com/ads/quest_tracker/structures/avl/ArvoreAVL.java` (métodos `inserir`, `obterFatorBalanceamento`, `rotacionarDireita`, `rotacionarEsquerda`, `buscarComRastreamento`, `exportarEstrutura`).
- `backend/src/main/java/com/ads/quest_tracker/service/TarefaService.java` (injeção de `Comparator.comparing(Tarefa::obterId)`).

### Fala sugerida (Lucas)
> "Olhando no código de `ArvoreAVL.java`, a árvore é genérica (`ArvoreAVL<T>`) e no `TarefaService` ela é instanciada comparando as tarefas pelo `id`.  
> A cada inserção ou remoção recursiva, nós atualizamos a altura do nó (`1 + max(alturaEsq, alturaDir)`) e calculamos o **fator de balanceamento** (`alturaEsquerda - alturaDireita`).  
> Se o fator sair do intervalo `[-1, 1]`, aplicamos automaticamente as rotações: simples à direita (`LL`), simples à esquerda (`RR`), ou duplas (`LR` e `RL`).  
> Para o Modo Raio-X, adicionamos dois métodos somente-leitura: `exportarEstrutura()`, que monta o record recursivo `NoEstruturaAVL`, e `buscarComRastreamento()`, que percorre da raiz até o alvo registrando cada nó visitado para exibir o caminho na tela."

### Pontos de atenção (Lucas)
- **Complexidade:** inserção, remoção e busca garantidas em **$O(\log n)$** no pior caso por conta do balanceamento AVL. Listagem ordenada (`emOrdem()`) é **$O(n)$**.
- **Detalhe importante:** `buscarComRastreamento` e `exportarEstrutura` não alteram a árvore.

---

## Bloco 4 — Demonstração: Subtarefas e Regras de Fluxo (Yezus)

### O que mostrar na tela
1. No **Workspace**, abrir **Detalhes** de uma tarefa que está no topo da fila (ou criar 2 subtarefas nela: *"Etapa 1"* e *"Etapa 2"*).
2. Editar o título/descrição de uma subtarefa (`✎`).
3. Concluir apenas uma subtarefa e tentar finalizar a tarefa pai (ou clicar em **"Executar próxima"** / tentar mudar o status): mostrar que a interface bloqueia e o backend protege com **HTTP `409 Conflict`**.
4. Concluir todas as subtarefas: mostrar que a tarefa **não** conclui sozinha (mantém controle manual), mas agora permite finalizar normalmente pela fila ou pelo seletor de status.
5. Em uma tarefa já `COMPLETED`, clicar em **↺ Reabrir** em uma subtarefa: mostrar que a tarefa pai volta automaticamente para **`IN_PROGRESS`**.

### Fala sugerida (Yezus)
> "Agora eu vou mostrar o fluxo de **subtarefas** e as regras de negócio que conectam a Lista Encadeada, a AVL e a Fila de Execução.  
> Dentro do detalhe de cada tarefa, as subtarefas ficam organizadas em sequência (`HEAD`, `2`, `3`...). Eu consigo criar, editar, concluir, reabrir e remover etapas.  
> Uma regra central do sistema é que **uma tarefa só pode ser finalizada quando todas as suas subtarefas estiverem concluídas**. Tanto se eu tentar mudar o status manualmente quanto tentar executar pela fila de prioridade, o backend valida `possuiSubtarefasPendentes()` e bloqueia com `HTTP 409 Conflict` caso ainda exista alguma etapa pendente.  
> Além disso, concluir todas as subtarefas mantém o status da tarefa sob controle manual do usuário. Porém, se uma tarefa já concluída tiver uma subtarefa reaberta via `toggle` ou `reopen`, o sistema automaticamente reverte a tarefa pai para `IN_PROGRESS` para manter a consistência."

### Pontos de atenção (Yezus)
- Mostrar tanto a proteção visual no frontend (botão bloqueado / opção desabilitada) quanto explicar que a regra real está garantida no backend (`TarefaService` e `FilaExecucaoService`).
- Destacar que a sincronização também funciona na direção inversa: ao concluir uma tarefa, ela é removida da fila de execução; ao excluir uma tarefa, ela sai tanto da AVL quanto do Heap.

---

## Bloco 5 — No Código: `ListaEncadeada` e `FilaDePrioridade` (Yezus)

### O que mostrar no código
- `backend/src/main/java/com/ads/quest_tracker/structures/linkedlist/ListaEncadeada.java` e `Tarefa.java`.
- `backend/src/main/java/com/ads/quest_tracker/structures/priorityqueue/FilaDePrioridade.java` (`EntradaHeap`, `inserir`, `remover`, `subirNoHeap`, `descerNoHeap`, `reorganizarHeap`, `exportarHeap`).
- `backend/src/main/java/com/ads/quest_tracker/service/FilaExecucaoService.java`.

### Fala sugerida (Yezus)
> "No código, cada `Tarefa` possui sua própria `ListaEncadeada<Subtarefa>`, onde os nós apontam sequencialmente do início (`HEAD`) até o fim. Escolhemos lista encadeada porque cada tarefa tem sua trilha independente de etapas em ordem de criação, com inserção e remoção sem realocação de array.  
> Já na `FilaExecucaoService`, usamos a `FilaDePrioridade<Tarefa>`, implementada como um **Max-Heap binário em array** (`Object[] heap`).  
> A ordenação compara primeiro o nível da prioridade (`URGENT = 4`, `HIGH = 3`, `MEDIUM = 2`, `LOW = 1`). Mas e quando duas tarefas têm a **mesma prioridade**? Para evitar que uma tarefa nova passe na frente de uma antiga, cada item inserido recebe um contador crescente `sequencia` (`EntradaHeap`). No método `temMaiorPrioridade`, em caso de empate na prioridade, vence quem tem a **menor sequência** — garantindo um desempate **FIFO**.  
> Quando a prioridade de uma tarefa já enfileirada é editada, o `TarefaService` chama `atualizarOrdemFila()`, que executa `reorganizarHeap()` (heapify bottom-up) em $O(n)$. E para o Modo Raio-X, o método `exportarHeap()` retorna o snapshot exato das posições `0..n-1` do array com o índice e a sequência."

### Pontos de atenção (Yezus)
- **Fórmulas do Heap em array (se a banca perguntar):**
  - Pai: `(i - 1) / 2`
  - Filho esquerdo: `2 * i + 1`
  - Filho direito: `2 * i + 2`
- **Complexidades do Heap:**
  - Consultar próxima (`espiar()`): **$O(1)$**
  - Enfileirar (`inserir()`) e executar próxima (`remover()`): **$O(\log n)$**
  - Reorganizar após edição de prioridade (`reorganizarHeap()`): **$O(n)$**

---

## Bloco 6 — Persistência, Testes e Fechamento (Yezus + Lucas)

### O que mostrar
- `README.MD` (documentação completa) e pasta `backend/src/test/java/com/ads/quest_tracker/` (`AVLTreeTest`, `LinkedListTest`, `PriorityQueueTest`, `SubtaskServiceTest`, `QuestTrackerApiTest`, etc.).

### Fala sugerida (Yezus)
> "Para garantir confiabilidade, todo o comportamento das estruturas, dos serviços e dos endpoints REST é coberto por testes automatizados em JUnit 5 e MockMvc — incluindo testes específicos de rotações da AVL, desempate FIFO do Heap, regras de bloqueio `409` e os endpoints do Modo Raio-X."

### Fala sugerida (Lucas — encerramento)
> "E toda a arquitetura, como subir o projeto e os contratos de cada endpoint estão documentados no `README.MD`. Com isso, o Quest Tracker entrega uma aplicação funcional ponta a ponta e ao mesmo tempo transparente, permitindo enxergar na prática como a Árvore AVL, a Lista Encadeada e o Max-Heap trabalham juntos. Obrigado, estamos abertos para perguntas!"

---

## Perguntas Prováveis e Respostas Rápidas

1. **"Por que não usaram `TreeMap`, `LinkedList` ou `PriorityQueue` do Java?"**
   - O objetivo do projeto é implementar e expor as estruturas de dados manualmente (`ArvoreAVL`, `ListaEncadeada`, `FilaDePrioridade`), permitindo inclusive inspecionar o estado interno (altura, fator de balanceamento, caminho de busca e array do heap com `sequencia`), algo que as coleções padrão encapsulam.
2. **"Como o Heap garante FIFO no empate de prioridade?"**
   - Cada elemento inserido é encapsulado em `EntradaHeap(elemento, sequencia)` usando um contador `proximoNumeroSequencia`. Se `comparador.compare(a, b) == 0`, vence quem tiver menor `sequencia`.
3. **"Por que a página principal de Fila mostra ordem diferente do Modo Raio-X em Array?"**
   - Na lista da fila (`GET /api/execution-queue`), os itens são exibidos na ordem efetiva em que serão executados (`listar()`). Já na visualização de **Árvore/Array do Heap** (`GET /api/execution-queue/heap`), exibimos a posição real no array interno do Max-Heap (`0..n-1`), onde apenas o topo `[0]` é garantidamente o maior elemento e os filhos satisfazem a propriedade de heap (`pai >= filhos`).
4. **"O que acontece se o servidor reiniciar?"**
   - O `PersistenciaSnapshotService` recarrega `data/questtracker-snapshot.json` no `@PostConstruct`, reconstruindo a `ArvoreAVL`, as `ListaEncadeada`s de subtarefas e re-enfileirando as tarefas na `FilaDePrioridade`.
