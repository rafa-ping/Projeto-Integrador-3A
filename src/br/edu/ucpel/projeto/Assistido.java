package br.edu.ucpel.projeto;


public class Assistido {

    // Atributos correspondentes às colunas da tabela 'assistidos'
    private int    id;
    private String nome;
    private String dataNasc;
    private String ocupacao;
    private String telefone;
    private boolean ativo;

    /**
     * Construtor completo - utilizado ao recuperar registros do banco.
     */
    public Assistido(int id, String nome, String dataNasc, String ocupacao,
                     String telefone, boolean ativo) {
        this.id       = id;
        this.nome     = nome;
        this.dataNasc = dataNasc;
        this.ocupacao = ocupacao;
        this.telefone = telefone;
        this.ativo    = ativo;
    }

    /**
     * Construtor sem ID - utilizado para inserções (o ID é gerado pelo banco).
     */
    public Assistido(String nome, String dataNasc, String ocupacao, String telefone) {
        this.nome     = nome;
        this.dataNasc = dataNasc;
        this.ocupacao = ocupacao;
        this.telefone = telefone;
        this.ativo    = true;
    }

    // ---- Getters e Setters ----

    public int getId()             { return id; }
    public void setId(int id)      { this.id = id; }

    public String getNome()           { return nome; }
    public void setNome(String nome)  { this.nome = nome; }

    public String getDataNasc()              { return dataNasc; }
    public void setDataNasc(String dataNasc) { this.dataNasc = dataNasc; }

    public String getOcupacao()              { return ocupacao; }
    public void setOcupacao(String ocupacao) { this.ocupacao = ocupacao; }

    public String getTelefone()              { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    public boolean isAtivo()           { return ativo; }
    public void setAtivo(boolean ativo){ this.ativo = ativo; }

    @Override
    public String toString() {
        return String.format("[ID: %d | Nome: %-18s | Nasc: %s | Ocup: %-14s | Tel: %-13s | Ativo: %s]",
                id, nome, dataNasc, ocupacao,
                telefone != null ? telefone : "N/A",
                ativo ? "Sim" : "Não");
    }
}
