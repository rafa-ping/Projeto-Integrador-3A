package br.edu.ucpel.projeto;


public class ListaEncadeadaZattera {

    // -------------------------------------------------------
    // Classe interna: Nó da lista
    // -------------------------------------------------------
    private static class Node {
        Assistido dado;    // payload: objeto de negócio
        Node proximo;      // ponteiro para o próximo nó

        Node(Assistido dado) {
            this.dado    = dado;
            this.proximo = null;
        }
    }

    // -------------------------------------------------------
    // Atributos da lista
    // -------------------------------------------------------
    private Node head;  // referência para o primeiro nó
    private int  tamanho; // contador de elementos


    //Construtor: inicializa lista vazia.

    public ListaEncadeadaZattera() {
        this.head     = null;
        this.tamanho  = 0;
    }

    // -------------------------------------------------------
    // Inserção no final da lista — O(n)
    // -------------------------------------------------------
    /**
     * Adiciona um novo Assistido ao final da lista.
     * @param novoAssistido objeto a ser inserido
     */
    public void adicionar(Assistido novoAssistido) {
        Node novoNo = new Node(novoAssistido);

        if (head == null) {
            // Lista vazia: o novo nó passa a ser o head
            head = novoNo;
        } else {
            // Percorre até o último nó e encadeia o novo
            Node atual = head;
            while (atual.proximo != null) {
                atual = atual.proximo;
            }
            atual.proximo = novoNo;
        }
        tamanho++;
    }

    // -------------------------------------------------------
    // Busca por ID — O(n)
    // -------------------------------------------------------
    /**
     * Busca um assistido pelo seu ID.
     *
     * @param id identificador único do assistido
     * @return objeto Assistido encontrado, ou null se não existir
     */
    public Assistido buscarPorId(int id) {
        Node atual = head;
        while (atual != null) {
            if (atual.dado.getId() == id) {
                return atual.dado;
            }
            atual = atual.proximo;
        }
        return null; // não encontrado
    }

    // -------------------------------------------------------
    // Remoção por ID — O(n)
    // -------------------------------------------------------
    /**
     * Remove o nó cujo assistido possui o ID fornecido.
     *
     * @param id identificador a remover
     * @return true se removido com sucesso, false se não encontrado
     */
    public boolean removerPorId(int id) {
        if (head == null) return false;

        // Caso especial: remoção do head
        if (head.dado.getId() == id) {
            head = head.proximo;
            tamanho--;
            return true;
        }

        // Percorre procurando o nó anterior ao que será removido
        Node anterior = head;
        Node atual    = head.proximo;
        while (atual != null) {
            if (atual.dado.getId() == id) {
                anterior.proximo = atual.proximo; // "pula" o nó removido
                tamanho--;
                return true;
            }
            anterior = atual;
            atual    = atual.proximo;
        }
        return false; // ID não encontrado
    }

    // -------------------------------------------------------
    // Listagem completa — O(n)
    // -------------------------------------------------------
    /**
     * Percorre e imprime todos os nós da lista no console.
     */
    public void listarTodos() {
        if (head == null) {
            System.out.println("  (nenhum registro na lista)");
            return;
        }
        Node atual = head;
        int  pos   = 1;
        while (atual != null) {
            System.out.printf("  [%02d] %s%n", pos, atual.dado);
            atual = atual.proximo;
            pos++;
        }
    }

    // -------------------------------------------------------
    // Utilitários
    // -------------------------------------------------------
    /**
     * Retorna o número de elementos na lista.
     */
    public int getTamanho() {
        return tamanho;
    }

    /**
     * Verifica se a lista está vazia.
     */
    public boolean isEmpty() {
        return head == null;
    }
}
