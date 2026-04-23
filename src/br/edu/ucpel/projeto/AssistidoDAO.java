package br.edu.ucpel.projeto;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class AssistidoDAO {

    // String de conexão com o banco SQLite
    // O arquivo 'instituto_zattera.db' será criado na raiz do projeto
    private static final String URL = "jdbc:sqlite:instituto_zattera.db";


    private Connection conectar() throws SQLException {
        try {
            // Isso força o carregamento da classe do driver SQLite
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("[ERRO] Driver SQLite não encontrado no Classpath: " + e.getMessage());
        }
        return DriverManager.getConnection(URL);
    }

    public void criarTabela() {
        String[] comandosSql = {
                """
        CREATE TABLE IF NOT EXISTS assistidos (
            id        INTEGER PRIMARY KEY AUTOINCREMENT,
            nome      TEXT    NOT NULL,
            data_nasc TEXT    NOT NULL,
            ocupacao  TEXT    NOT NULL,
            telefone  TEXT,
            ativo     INTEGER NOT NULL DEFAULT 1
        )
        """,
                """
        CREATE TABLE IF NOT EXISTS oficinas (
            id         INTEGER PRIMARY KEY AUTOINCREMENT,
            nome       TEXT    NOT NULL,
            capacidade INTEGER NOT NULL
        )
        """,
                """
        CREATE TABLE IF NOT EXISTS matriculas (
            id           INTEGER PRIMARY KEY AUTOINCREMENT,
            id_oficina   INTEGER NOT NULL,
            id_assistido INTEGER NOT NULL,
            FOREIGN KEY (id_oficina)   REFERENCES oficinas(id),
            FOREIGN KEY (id_assistido) REFERENCES assistidos(id)
        )
        """
        };

        try (Connection conn = conectar();
             Statement  stmt = conn.createStatement()) {

            for (String sql : comandosSql) {
                stmt.execute(sql);
            }

            // --- PARTE 1: POPULAÇÃO AUTOMÁTICA DE OFICINAS ---
            // Verifica se a tabela de oficinas está vazia antes de inserir
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM oficinas");
            if (rs.next() && rs.getInt(1) == 0) {
                stmt.execute("INSERT INTO oficinas (nome, capacidade) VALUES ('Informática', 15)");
                stmt.execute("INSERT INTO oficinas (nome, capacidade) VALUES ('Artesanato', 10)");
                stmt.execute("INSERT INTO oficinas (nome, capacidade) VALUES ('Reforço Escolar', 20)");
                System.out.println("[DB] Oficinas base cadastradas com sucesso.");
            }

            System.out.println("[DB] Todas as tabelas (assistidos, oficinas, matriculas) verificadas/criadas.");

        } catch (SQLException e) {
            System.err.println("[ERRO] criarTabela: " + e.getMessage());
        }
    }

    public int inserir(Assistido a) {
        String sql = "INSERT INTO assistidos (nome, data_nasc, ocupacao, telefone, ativo) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn  = conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString (1, a.getNome());
            ps.setString (2, a.getDataNasc());
            ps.setString (3, a.getOcupacao());
            ps.setString (4, a.getTelefone());  // pode ser null (aceito pelo SQLite)
            ps.setInt    (5, a.isAtivo() ? 1 : 0);
            ps.executeUpdate();

            // Recupera o ID gerado automaticamente
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                int idGerado = rs.getInt(1);
                a.setId(idGerado);
                return idGerado;
            }
        } catch (SQLException e) {
            System.err.println("[ERRO] inserir: " + e.getMessage());
        }
        return -1;
    }

    public ListaEncadeadaZattera listarAtivos() {
        ListaEncadeadaZattera lista = new ListaEncadeadaZattera();
        String sql = "SELECT id, nome, data_nasc, ocupacao, telefone, ativo FROM assistidos WHERE ativo = 1 ORDER BY nome";

        // Definimos o formatador: o banco entrega ISO (yyyy-MM-dd) e queremos Brasil (dd/MM/yyyy)
        DateTimeFormatter formatoBr = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        try (Connection conn = conectar();
             Statement  stmt = conn.createStatement();
             ResultSet  rs   = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String dataBanco = rs.getString("data_nasc"); // Ex: "2010-03-15"
                String dataFormatada = dataBanco;

                try {
                    // Converte: Texto do banco -> Data -> Texto formatado
                    LocalDate data = LocalDate.parse(dataBanco);
                    dataFormatada = data.format(formatoBr); // "15/03/2010"
                } catch (Exception e) {
                    // Se a data no banco estiver estranha, mantém o original para não quebrar o código
                }

                Assistido a = new Assistido(
                        rs.getInt    ("id"),
                        rs.getString ("nome"),
                        dataFormatada, // Agora enviamos a data já formatada!
                        rs.getString ("ocupacao"),
                        rs.getString ("telefone"),
                        rs.getInt    ("ativo") == 1
                );
                lista.adicionar(a);
            }
        } catch (SQLException e) {
            System.err.println("[ERRO] listarAtivos: " + e.getMessage());
        }
        return lista;
    }

    public Assistido buscarPorId(int id) {
        String sql = "SELECT id, nome, data_nasc, ocupacao, telefone, ativo FROM assistidos WHERE id = ?";
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Assistido(
                        rs.getInt    ("id"),
                        rs.getString ("nome"),
                        rs.getString ("data_nasc"),
                        rs.getString ("ocupacao"),
                        rs.getString ("telefone"),
                        rs.getInt    ("ativo") == 1
                );
            }
        } catch (SQLException e) {
            System.err.println("[ERRO] buscarPorId: " + e.getMessage());
        }
        return null;
    }

    public boolean atualizar(Assistido a) {
        String sql = "UPDATE assistidos SET nome = ?, data_nasc = ?, ocupacao = ?, telefone = ?, ativo = ? WHERE id = ?";
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString (1, a.getNome());
            ps.setString (2, a.getDataNasc());
            ps.setString (3, a.getOcupacao());
            ps.setString (4, a.getTelefone());
            ps.setInt    (5, a.isAtivo() ? 1 : 0);
            ps.setInt    (6, a.getId());

            int linhasAfetadas = ps.executeUpdate();
            return linhasAfetadas > 0;
        } catch (SQLException e) {
            System.err.println("[ERRO] atualizar: " + e.getMessage());
        }
        return false;
    }


    public boolean desativar(int id) {
        String sql = "UPDATE assistidos SET ativo = 0 WHERE id = ?";
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ERRO] desativar: " + e.getMessage());
        }
        return false;
    }


    public void relatorioMatriculasPorOficina() {

        String sql = """
            SELECT o.nome AS oficina,
                   COUNT(a.id) AS total, 
                   o.capacidade,
                   (o.capacidade - COUNT(a.id)) AS vagas_restantes
            FROM oficinas o
            LEFT JOIN matriculas m ON m.id_oficina = o.id
            LEFT JOIN assistidos a ON m.id_assistido = a.id AND a.ativo = 1
            GROUP BY o.id
            ORDER BY total DESC
            """;
        System.out.println("\n  Oficina                  | Matrículados | Capacidade | Vagas");
        System.out.println("  -------------------------|--------------|------------|------");
        try (Connection conn = conectar();
             Statement stmt  = conn.createStatement();
             ResultSet rs    = stmt.executeQuery(sql)) {

            while (rs.next()) {
                System.out.printf("  %-25s|     %2d       |     %2d     |  %2d%n",
                        rs.getString("oficina"),
                        rs.getInt("total"),
                        rs.getInt("capacidade"),
                        rs.getInt("vagas_restantes"));
            }
        } catch (SQLException e) {
            System.err.println("[ERRO] relatorioMatriculasPorOficina: " + e.getMessage());
        }
    }


    public boolean matricular(int idAssistido, int idOficina) {
        String sql = "INSERT INTO matriculas (id_assistido, id_oficina) VALUES (?, ?)";
        try (Connection conn = conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAssistido);
            ps.setInt(2, idOficina);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ERRO] matricular: " + e.getMessage());
            return false;
        }
    }

    public void listarOficinas() {
        String sql = "SELECT id, nome FROM oficinas";
        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("    %d. %s%n", rs.getInt("id"), rs.getString("nome"));
            }
        } catch (SQLException e) {
            System.err.println("[ERRO] listarOficinas: " + e.getMessage());
        }
    }
}
