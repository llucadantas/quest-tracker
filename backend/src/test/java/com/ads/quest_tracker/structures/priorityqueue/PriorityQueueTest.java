package com.ads.quest_tracker.structures.priorityqueue;

import com.ads.quest_tracker.model.Prioridade;
import com.ads.quest_tracker.model.Tarefa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes Unitários - FilaDePrioridade")
class PriorityQueueTest {
    private FilaDePrioridade<Integer> queue;

    @BeforeEach
    void setUp() {
        queue = new FilaDePrioridade<>();
    }

    @Nested
    @DisplayName("Inicialização e Estado Vazio")
    class InitializationAndEmptyTests {
        @Test
        @DisplayName("Fila recém-criada deve estar vazia com tamanho zero")
        void shouldInitializeEmptyQueue() {
            assertTrue(queue.estaVazia());
            assertEquals(0, queue.tamanho());
            assertTrue(queue.listar().isEmpty());
            assertEquals("[]", queue.toString());
            assertTrue(queue.ehMaxHeapValido());
        }

        @Test
        @DisplayName("peek e remove em fila vazia devem lançar NoSuchElementException")
        void shouldThrowNoSuchElementExceptionWhenEmpty() {
            assertThrows(NoSuchElementException.class, () -> queue.espiar());
            assertThrows(NoSuchElementException.class, () -> queue.remover());
        }

        @Test
        @DisplayName("Deve rejeitar Comparator nulo e elementos nulos")
        void shouldRejectNullComparatorAndNullElements() {
            assertThrows(NullPointerException.class, () -> new FilaDePrioridade<Integer>(null));
            assertThrows(NullPointerException.class, () -> queue.inserir(null));
        }

        @Test
        @DisplayName("Deve lançar ClassCastException se elemento não implementar Comparable e não houver Comparator")
        void shouldThrowExceptionWhenNotComparable() {
            class NonComparableItem {}
            FilaDePrioridade<NonComparableItem> invalidQueue = new FilaDePrioridade<>();
            assertThrows(ClassCastException.class, () -> invalidQueue.inserir(new NonComparableItem()));
        }
    }

    @Nested
    @DisplayName("Operações Fundamentais de Max-Heap")
    class CoreHeapOperationsTests {
        @Test
        @DisplayName("Deve manter o elemento de maior prioridade na raiz e consultar sem remover via peek")
        void shouldMaintainMaxAtRootAndPeekWithoutRemoving() {
            queue.inserir(10);
            assertEquals(10, queue.espiar());

            queue.inserir(50);
            assertEquals(50, queue.espiar());

            queue.inserir(30);
            assertEquals(50, queue.espiar());
            assertEquals(3, queue.tamanho());
            assertTrue(queue.ehMaxHeapValido());

            assertEquals(50, queue.espiar());
            assertEquals(3, queue.tamanho());
        }

        @Test
        @DisplayName("Deve remover elementos sempre em ordem decrescente de prioridade preservando o Heap")
        void shouldRemoveInDescendingPriorityOrder() {
            int[] values = {15, 42, 7, 99, 23, 64, 3, 81};
            for (int value : values) {
                queue.inserir(value);
                assertTrue(queue.ehMaxHeapValido());
            }

            List<Integer> removed = new ArrayList<>();
            while (!queue.estaVazia()) {
                removed.add(queue.remover());
                assertTrue(queue.ehMaxHeapValido());
            }

            assertEquals(List.of(99, 81, 64, 42, 23, 15, 7, 3), removed);
            assertTrue(queue.estaVazia());
            assertEquals(0, queue.tamanho());
        }

        @Test
        @DisplayName("Deve funcionar com Comparator customizado para tarefas e respeitar prioridade")
        void shouldOrderTasksByPriorityWithComparator() {
            FilaDePrioridade<Tarefa> taskQueue = new FilaDePrioridade<>(
                    Comparator.comparingInt(task -> task.obterPrioridade().obterNivel())
            );

            Tarefa low = new Tarefa(1L, "Documentar", Prioridade.LOW);
            Tarefa urgent = new Tarefa(2L, "Corrigir crash", Prioridade.URGENT);
            Tarefa medium = new Tarefa(3L, "Refatorar", Prioridade.MEDIUM);
            Tarefa high = new Tarefa(4L, "Revisar PR", Prioridade.HIGH);

            taskQueue.inserir(low);
            taskQueue.inserir(medium);
            taskQueue.inserir(urgent);
            taskQueue.inserir(high);

            assertEquals(urgent, taskQueue.espiar());
            assertEquals(urgent, taskQueue.remover());
            assertEquals(high, taskQueue.remover());
            assertEquals(medium, taskQueue.remover());
            assertEquals(low, taskQueue.remover());
            assertTrue(taskQueue.estaVazia());
        }

        @Test
        @DisplayName("Deve preservar ordem de entrada (FIFO) em caso de empate de prioridades")
        void shouldPreserveInsertionOrderOnEqualPriorities() {
            FilaDePrioridade<Tarefa> taskQueue = new FilaDePrioridade<>(
                    Comparator.comparingInt(task -> task.obterPrioridade().obterNivel())
            );

            Tarefa t1 = new Tarefa(1L, "Alta 1", Prioridade.HIGH);
            Tarefa t2 = new Tarefa(2L, "Media 1", Prioridade.MEDIUM);
            Tarefa t3 = new Tarefa(3L, "Alta 2", Prioridade.HIGH);
            Tarefa t4 = new Tarefa(4L, "Alta 3", Prioridade.HIGH);
            Tarefa t5 = new Tarefa(5L, "Urgente 1", Prioridade.URGENT);
            Tarefa t6 = new Tarefa(6L, "Alta 4", Prioridade.HIGH);

            taskQueue.inserir(t1);
            taskQueue.inserir(t2);
            taskQueue.inserir(t3);
            taskQueue.inserir(t4);
            taskQueue.inserir(t5);
            taskQueue.inserir(t6);

            assertTrue(taskQueue.ehMaxHeapValido());
            assertEquals(t5, taskQueue.remover());
            assertEquals(t1, taskQueue.remover());
            assertEquals(t3, taskQueue.remover());
            assertEquals(t4, taskQueue.remover());
            assertEquals(t6, taskQueue.remover());
            assertEquals(t2, taskQueue.remover());
        }

        @Test
        @DisplayName("list deve retornar elementos ordenados por prioridade sem modificar o Heap original")
        void shouldListWithoutModifyingHeap() {
            queue.inserir(20);
            queue.inserir(5);
            queue.inserir(40);
            queue.inserir(15);

            List<Integer> listed = queue.listar();
            assertEquals(List.of(40, 20, 15, 5), listed);
            assertThrows(UnsupportedOperationException.class, () -> listed.add(99));

            assertEquals(4, queue.tamanho());
            assertEquals(40, queue.espiar());
            assertTrue(queue.ehMaxHeapValido());
        }
    }

    @Nested
    @DisplayName("Redimensionamento Dinâmico e Estresse")
    class ResizingAndStressTests {
        @Test
        @DisplayName("Deve redimensionar array dinamicamente ao ultrapassar capacidade inicial")
        void shouldResizeDynamicallyAndPreserveHeapInvariant() {
            int initialCapacity = queue.capacidade();
            int totalElements = 200;

            List<Integer> input = new ArrayList<>();
            for (int i = 1; i <= totalElements; i++) {
                input.add(i);
            }
            Collections.shuffle(input);

            for (Integer value : input) {
                queue.inserir(value);
                assertTrue(queue.ehMaxHeapValido());
            }

            assertTrue(queue.capacidade() > initialCapacity);
            assertEquals(totalElements, queue.tamanho());

            for (int expected = totalElements; expected >= 1; expected--) {
                assertEquals(expected, queue.remover());
                assertTrue(queue.ehMaxHeapValido());
            }

            assertTrue(queue.estaVazia());
        }

        @Test
        @DisplayName("Deve manter invariante após inserções e remoções intercaladas e clear")
        void shouldHandleInterleavedOperationsAndClear() {
            queue.inserir(10);
            queue.inserir(30);
            queue.inserir(20);
            assertEquals(30, queue.remover());

            queue.inserir(50);
            queue.inserir(25);
            assertEquals(50, queue.espiar());
            assertTrue(queue.ehMaxHeapValido());

            queue.limpar();
            assertTrue(queue.estaVazia());
            assertEquals(0, queue.tamanho());
            assertThrows(NoSuchElementException.class, () -> queue.espiar());

            queue.inserir(5);
            assertEquals(5, queue.remover());
        }
    }

    @Nested
    @DisplayName("Inspeção Estrutural do Heap (Modo Raio-X)")
    class HeapSnapshotTests {
        @Test
        @DisplayName("Deve retornar lista vazia ao exportar heap sem elementos")
        void shouldReturnEmptySnapshotWhenHeapIsEmpty() {
            assertTrue(queue.exportarHeap().isEmpty());
        }

        @Test
        @DisplayName("Deve exportar exatamente o array do heap com índice e sequência FIFO sem mutar a fila")
        void shouldExportHeapArrayOrderWithFifoSequenceWithoutMutation() {
            queue.inserir(10); // seq 0
            queue.inserir(30); // seq 1
            queue.inserir(20); // seq 2
            queue.inserir(30); // seq 3 (empate com 30 de seq 1)

            // Sequência de inserção no max-heap:
            // [10(0)] -> [30(1), 10(0)] -> [30(1), 10(0), 20(2)] -> [30(1), 30(3), 20(2), 10(0)]
            List<FilaDePrioridade.NoHeap<Integer>> snapshot = queue.exportarHeap();

            assertEquals(4, snapshot.size());
            assertEquals(new FilaDePrioridade.NoHeap<>(0, 30, 1L), snapshot.get(0));
            assertEquals(new FilaDePrioridade.NoHeap<>(1, 30, 3L), snapshot.get(1));
            assertEquals(new FilaDePrioridade.NoHeap<>(2, 20, 2L), snapshot.get(2));
            assertEquals(new FilaDePrioridade.NoHeap<>(3, 10, 0L), snapshot.get(3));

            assertEquals(4, queue.tamanho());
            assertTrue(queue.ehMaxHeapValido());
            assertThrows(UnsupportedOperationException.class, () -> snapshot.clear());
        }
    }
}
