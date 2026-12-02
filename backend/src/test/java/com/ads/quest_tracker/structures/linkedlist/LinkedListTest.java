package com.ads.quest_tracker.structures.linkedlist;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes Unitários - ListaEncadeada")
class LinkedListTest {
    private ListaEncadeada<String> list;

    @BeforeEach
    void setUp() {
        list = new ListaEncadeada<>();
    }

    @Nested
    @DisplayName("Estado Inicial")
    class InitialStateTests {
        @Test
        @DisplayName("Lista recém-criada deve estar vazia e com tamanho zero")
        void shouldBeEmptyInitially() {
            assertTrue(list.estaVazia());
            assertEquals(0, list.tamanho());
            assertEquals("[]", list.toString());
        }

        @Test
        @DisplayName("getFirst e getLast em lista vazia devem lançar NoSuchElementException")
        void shouldThrowNoSuchElementExceptionOnEmptyQueries() {
            assertThrows(NoSuchElementException.class, () -> list.obterPrimeiro());
            assertThrows(NoSuchElementException.class, () -> list.obterUltimo());
            assertThrows(NoSuchElementException.class, () -> list.removerPrimeiro());
            assertThrows(NoSuchElementException.class, () -> list.removerUltimo());
        }
    }

    @Nested
    @DisplayName("Operações de Inserção")
    class InsertionTests {
        @Test
        @DisplayName("add(T) deve adicionar elementos no final da lista")
        void shouldAddElementsToEnd() {
            list.adicionar("A");
            list.adicionar("B");
            list.adicionar("C");

            assertEquals(3, list.tamanho());
            assertFalse(list.estaVazia());
            assertEquals("A", list.obterPrimeiro());
            assertEquals("C", list.obterUltimo());
            assertEquals("A", list.obter(0));
            assertEquals("B", list.obter(1));
            assertEquals("C", list.obter(2));
            assertEquals("[A, B, C]", list.toString());
        }

        @Test
        @DisplayName("addFirst(T) deve adicionar elementos no início da lista")
        void shouldAddElementsToBeginning() {
            list.adicionarNoInicio("C");
            list.adicionarNoInicio("B");
            list.adicionarNoInicio("A");

            assertEquals(3, list.tamanho());
            assertEquals("A", list.obterPrimeiro());
            assertEquals("C", list.obterUltimo());
            assertEquals("[A, B, C]", list.toString());
        }

        @Test
        @DisplayName("add(index, T) deve inserir no início, meio e fim corretamente")
        void shouldAddAtIndexCorrectly() {
            list.adicionar(0, "B");
            list.adicionar(0, "A");
            list.adicionar(2, "D");
            list.adicionar(2, "C");

            assertEquals(4, list.tamanho());
            assertEquals("A", list.obter(0));
            assertEquals("B", list.obter(1));
            assertEquals("C", list.obter(2));
            assertEquals("D", list.obter(3));
            assertEquals("D", list.obterUltimo());
        }

        @Test
        @DisplayName("add(index, T) deve lançar IndexOutOfBoundsException para índices inválidos")
        void shouldThrowExceptionForInvalidAddIndices() {
            assertThrows(IndexOutOfBoundsException.class, () -> list.adicionar(-1, "X"));
            assertThrows(IndexOutOfBoundsException.class, () -> list.adicionar(1, "X"));

            list.adicionar("A");
            assertThrows(IndexOutOfBoundsException.class, () -> list.adicionar(2, "X"));
        }

        @Test
        @DisplayName("Deve permitir inserção e manipulação de elementos nulos")
        void shouldHandleNullElements() {
            list.adicionar(null);
            list.adicionarNoInicio("Inicio");
            list.adicionar(null);

            assertEquals(3, list.tamanho());
            assertNull(list.obter(1));
            assertTrue(list.contem(null));
            assertEquals(1, list.indiceDe(null));
        }
    }

    @Nested
    @DisplayName("Operações de Remoção")
    class DeletionTests {
        @Test
        @DisplayName("removeFirst() deve remover e retornar o primeiro elemento")
        void shouldRemoveFirstElement() {
            list.adicionar("A");
            list.adicionar("B");

            assertEquals("A", list.removerPrimeiro());
            assertEquals(1, list.tamanho());
            assertEquals("B", list.obterPrimeiro());
            assertEquals("B", list.obterUltimo());

            assertEquals("B", list.removerPrimeiro());
            assertTrue(list.estaVazia());
            assertEquals(0, list.tamanho());
        }

        @Test
        @DisplayName("removeLast() deve remover e retornar o último elemento")
        void shouldRemoveLastElement() {
            list.adicionar("A");
            list.adicionar("B");
            list.adicionar("C");

            assertEquals("C", list.removerUltimo());
            assertEquals(2, list.tamanho());
            assertEquals("B", list.obterUltimo());

            assertEquals("B", list.removerUltimo());
            assertEquals(1, list.tamanho());
            assertEquals("A", list.obterPrimeiro());
            assertEquals("A", list.obterUltimo());

            assertEquals("A", list.removerUltimo());
            assertTrue(list.estaVazia());
        }

        @Test
        @DisplayName("remove(index) deve remover elemento no índice especificado")
        void shouldRemoveAtIndex() {
            list.adicionar("A");
            list.adicionar("B");
            list.adicionar("C");
            list.adicionar("D");

            assertEquals("B", list.remover(1));
            assertEquals(3, list.tamanho());
            assertEquals("[A, C, D]", list.toString());

            assertEquals("A", list.remover(0));
            assertEquals(2, list.tamanho());

            assertEquals("D", list.remover(1));
            assertEquals(1, list.tamanho());
            assertEquals("C", list.obterPrimeiro());
            assertEquals("C", list.obterUltimo());
        }

        @Test
        @DisplayName("remove(index) deve lançar IndexOutOfBoundsException para índices inválidos")
        void shouldThrowExceptionForInvalidRemoveIndices() {
            assertThrows(IndexOutOfBoundsException.class, () -> list.remover(0));

            list.adicionar("A");
            assertThrows(IndexOutOfBoundsException.class, () -> list.remover(-1));
            assertThrows(IndexOutOfBoundsException.class, () -> list.remover(1));
        }

        @Test
        @DisplayName("remove(T element) deve remover por valor corretamente")
        void shouldRemoveByValue() {
            assertFalse(list.remover("Inexistente"));

            list.adicionar("A");
            list.adicionar("B");
            list.adicionar("C");
            list.adicionar("B");

            assertTrue(list.remover("B"));
            assertEquals(3, list.tamanho());
            assertEquals("[A, C, B]", list.toString());

            assertTrue(list.remover("A"));
            assertEquals("C", list.obterPrimeiro());

            assertTrue(list.remover("B"));
            assertEquals("C", list.obterUltimo());
            assertEquals(1, list.tamanho());

            assertFalse(list.remover("Z"));
        }

        @Test
        @DisplayName("remove(T element) deve remover elemento nulo")
        void shouldRemoveNullElement() {
            list.adicionar("A");
            list.adicionar(null);
            list.adicionar("B");

            assertTrue(list.remover(null));
            assertEquals(2, list.tamanho());
            assertFalse(list.contem(null));
        }
    }

    @Nested
    @DisplayName("Operações de Consulta e Busca")
    class QueryTests {
        @BeforeEach
        void populate() {
            list.adicionar("Primeiro");
            list.adicionar("Segundo");
            list.adicionar("Terceiro");
        }

        @Test
        @DisplayName("get(index) deve recuperar elementos em tempo O(n)")
        void shouldGetElementAtIndex() {
            assertEquals("Primeiro", list.obter(0));
            assertEquals("Segundo", list.obter(1));
            assertEquals("Terceiro", list.obter(2));
        }

        @Test
        @DisplayName("get(index) deve lançar IndexOutOfBoundsException para índices inválidos")
        void shouldThrowExceptionOnInvalidGet() {
            assertThrows(IndexOutOfBoundsException.class, () -> list.obter(-1));
            assertThrows(IndexOutOfBoundsException.class, () -> list.obter(3));
        }

        @Test
        @DisplayName("contains(T) e indexOf(T) devem localizar elementos corretamente")
        void shouldFindElementAndIndex() {
            assertTrue(list.contem("Segundo"));
            assertEquals(1, list.indiceDe("Segundo"));

            assertFalse(list.contem("Inexistente"));
            assertEquals(-1, list.indiceDe("Inexistente"));
        }
    }

    @Nested
    @DisplayName("Operações de Controle e Limpeza")
    class ControlTests {
        @Test
        @DisplayName("clear() deve esvaziar a lista e resetar ponteiros")
        void shouldClearList() {
            list.adicionar("A");
            list.adicionar("B");
            list.adicionar("C");
            assertEquals(3, list.tamanho());

            list.limpar();

            assertTrue(list.estaVazia());
            assertEquals(0, list.tamanho());
            assertEquals("[]", list.toString());
            assertThrows(NoSuchElementException.class, () -> list.obterPrimeiro());
            assertThrows(NoSuchElementException.class, () -> list.obterUltimo());
        }

        @Test
        @DisplayName("Deve permitir iteração completa via for-each (Iterable)")
        void shouldSupportForEachIteration() {
            list.adicionar("1");
            list.adicionar("2");
            list.adicionar("3");

            List<String> collected = new ArrayList<>();
            for (String item : list) {
                collected.add(item);
            }

            assertEquals(List.of("1", "2", "3"), collected);
        }
    }

    @Nested
    @DisplayName("Exemplos de Utilização (Integer e Objeto Personalizado)")
    class UsageExamplesTests {
        @Test
        @DisplayName("Exemplo de utilização com Integer")
        void shouldWorkWithInteger() {
            ListaEncadeada<Integer> intList = new ListaEncadeada<>();
            intList.adicionar(10);
            intList.adicionar(20);
            intList.adicionarNoInicio(5);
            intList.adicionar(2, 15);

            assertEquals(4, intList.tamanho());
            assertEquals(5, intList.obterPrimeiro());
            assertEquals(20, intList.obterUltimo());
            assertEquals(15, intList.obter(2));

            assertTrue(intList.contem(10));
            assertEquals(1, intList.indiceDe(10));

            intList.removerPrimeiro();
            intList.removerUltimo();
            intList.remover(Integer.valueOf(15));

            assertEquals(1, intList.tamanho());
            assertEquals(10, intList.obterPrimeiro());
        }

        static class RegistroPersonalizado {
            private final int id;
            private final String descricao;

            RegistroPersonalizado(int id, String descricao) {
                this.id = id;
                this.descricao = descricao;
            }

            public int getId() {
                return id;
            }

            public String getDescricao() {
                return descricao;
            }

            @Override
            public boolean equals(Object o) {
                if (this == o) return true;
                if (o == null || getClass() != o.getClass()) return false;
                RegistroPersonalizado that = (RegistroPersonalizado) o;
                return id == that.id && java.util.Objects.equals(descricao, that.descricao);
            }

            @Override
            public int hashCode() {
                return java.util.Objects.hash(id, descricao);
            }

            @Override
            public String toString() {
                return "Registro#" + id + "{" + descricao + "}";
            }
        }

        @Test
        @DisplayName("Exemplo de utilização com Objeto Personalizado")
        void shouldWorkWithCustomObject() {
            ListaEncadeada<RegistroPersonalizado> customList = new ListaEncadeada<>();
            RegistroPersonalizado r1 = new RegistroPersonalizado(1, "Configurar Ambiente");
            RegistroPersonalizado r2 = new RegistroPersonalizado(2, "Implementar Estrutura");
            RegistroPersonalizado r3 = new RegistroPersonalizado(3, "Executar Testes");

            customList.adicionar(r1);
            customList.adicionar(r2);
            customList.adicionarNoInicio(r3);

            assertEquals(3, customList.tamanho());
            assertEquals(r3, customList.obterPrimeiro());
            assertEquals(r2, customList.obterUltimo());

            assertTrue(customList.contem(new RegistroPersonalizado(2, "Implementar Estrutura")));
            assertEquals(2, customList.indiceDe(new RegistroPersonalizado(2, "Implementar Estrutura")));

            assertTrue(customList.remover(new RegistroPersonalizado(1, "Configurar Ambiente")));
            assertEquals(2, customList.tamanho());
            assertEquals(r3, customList.obter(0));
            assertEquals(r2, customList.obter(1));
        }
    }
}
