package br.edu.ucpel.projeto;

import java.util.Scanner;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class SistemaInstituto {

    private static final String LINHA = "=".repeat(75);
    private static final String SUBLINHA = "-".repeat(75);
    private static final Scanner teclado = new Scanner(System.in);

    public static void main(String[] args) {
        AssistidoDAO dao = new AssistidoDAO();
        dao.criarTabela();

        int opcao = -1;
        while (opcao != 0) {
            cabecalho("SISTEMA DE GESTÃO - INSTITUTO DOM ANTÔNIO ZATTERA");
            System.out.println("  1. Cadastrar Novo Usuário");
            System.out.println("  2. Listar Usuários Ativos");
            System.out.println("  3. Buscar Usuários por ID");
            System.out.println("  4. Atualizar Dados de um Usuários");
            System.out.println("  5. Desativar Usuários");
            System.out.println("  6. Matricular Usuário em Oficina");
            System.out.println("  7. Ver Relatório de Matrículas");
            System.out.println("  0. Sair");
            System.out.print("\n  Escolha uma opção: ");

            try {
                opcao = Integer.parseInt(teclado.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("\n  [ERRO] Por favor, digite um número válido.");
                continue;
            }

            switch (opcao) {
                case 1 -> menuCadastrar(dao);
                case 2 -> menuListar(dao);
                case 3 -> menuBuscar(dao);
                case 4 -> menuAtualizar(dao);
                case 5 -> menuDesativar(dao);
                case 6 -> menuMatricular(dao);
                case 7 -> menuRelatorio(dao);
                case 0 -> System.out.println("\n  Encerrando o sistema... Até logo!");
                default -> System.out.println("\n  [!] Opção inválida!");
            }
        }
    }

    // --- MÉTODOS DE SUPORTE AO MENU ---

    private static void menuCadastrar(AssistidoDAO dao) {
        cabecalho("CADASTRO DE NOVO USUÁRIO");
        System.out.print("  Nome Completo: ");
        String nome = teclado.nextLine();

        // LÓGICA NOVA PARA A DATA
        String dataParaBanco = "";
        while (dataParaBanco.isEmpty()) {
            System.out.print("  Data de Nasc. (DD/MM/AAAA): ");
            String dataInput = teclado.nextLine();
            try {
                // Traduz o que o usuário digitou (BR) para o que o banco aceita (ISO)
                DateTimeFormatter formatoBr = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                LocalDate dataConvertida = LocalDate.parse(dataInput, formatoBr);
                dataParaBanco = dataConvertida.toString(); // Vira AAAA-MM-DD
            } catch (Exception e) {
                System.out.println("  [!] Formato inválido! Use o padrão DD/MM/AAAA (ex: 15/03/2010)");
            }
        }

        System.out.print("  Ocupação: ");
        String ocup = teclado.nextLine();
        System.out.print("  Telefone (ou Enter para vazio): ");
        String tel = teclado.nextLine();
        if (tel.isEmpty()) tel = null;

        // Enviamos para o banco a data já convertida para o padrão ISO
        Assistido novo = new Assistido(nome, dataParaBanco, ocup, tel);
        int id = dao.inserir(novo);

        if (id != -1) {
            System.out.println("\n  [SUCESSO] Usuário inserido no banco com ID: " + id);
        }
    }

    private static void menuListar(AssistidoDAO dao) {
        cabecalho("LISTA DE USUÁRIOS ATIVOS (VIA BANCO DE DADOS)");
        ListaEncadeadaZattera lista = dao.listarAtivos();
        if (lista.getTamanho() == 0) {
            System.out.println("  Nenhum registro encontrado no banco.");
        } else {
            System.out.println("  Carregando " + lista.getTamanho() + " registros na Lista Encadeada...");
            System.out.println("  " + SUBLINHA);
            lista.listarTodos();
        }
    }

    private static void menuBuscar(AssistidoDAO dao) {
        System.out.print("\n  Digite o ID para busca: ");
        int id = Integer.parseInt(teclado.nextLine());
        Assistido a = dao.buscarPorId(id);
        if (a != null) {
            System.out.println("\n  Registro encontrado:\n  " + a);
        } else {
            System.out.println("\n  [!] Assistido com ID " + id + " não encontrado.");
        }
    }

    private static void menuAtualizar(AssistidoDAO dao) {
        System.out.print("\n  Digite o ID do Usuário que deseja atualizar: ");
        int id = Integer.parseInt(teclado.nextLine());
        Assistido a = dao.buscarPorId(id);
        if (a != null) {
            System.out.println("  Dados atuais: " + a);
            System.out.print("  Novo Telefone: ");
            a.setTelefone(teclado.nextLine());
            System.out.print("  Nova Ocupação: ");
            a.setOcupacao(teclado.nextLine());
            if (dao.atualizar(a)) System.out.println("  [SUCESSO] Dados atualizados no banco.");
        } else {
            System.out.println("  [!] ID não encontrado.");
        }
    }

    private static void menuDesativar(AssistidoDAO dao) {
        System.out.print("\n  Digite o ID para desativar (Soft Delete): ");
        int id = Integer.parseInt(teclado.nextLine());
        if (dao.desativar(id)) System.out.println("  [SUCESSO] Registro desativado.");
        else System.out.println("  [ERRO] Não foi possível desativar.");
    }

    private static void menuRelatorio(AssistidoDAO dao) {
        cabecalho("RELATÓRIO: MATRÍCULAS POR OFICINA");
        dao.relatorioMatriculasPorOficina();
    }

    private static void menuMatricular(AssistidoDAO dao) {
        cabecalho("MATRICULAR USUÁRIO EM OFICINA");

        System.out.print("  Digite o ID do Usuário: ");
        int idAssis = Integer.parseInt(teclado.nextLine());

        // Verifica se o assistido existe
        Assistido a = dao.buscarPorId(idAssis);
        if (a == null) {
            System.out.println("  [!] Usuário não encontrado.");
            return;
        }

        System.out.println("\n  Oficinas Disponíveis:");
        dao.listarOficinas();

        System.out.print("\n  Digite o ID da Oficina escolhida: ");
        int idOficina = Integer.parseInt(teclado.nextLine());

        if (dao.matricular(idAssis, idOficina)) {
            System.out.println("\n  [SUCESSO] " + a.getNome() + " matriculado com sucesso!");
        } else {
            System.out.println("\n  [ERRO] Não foi possível realizar a matrícula.");
        }
    }

    private static void cabecalho(String titulo) {
        System.out.println("\n" + LINHA);
        System.out.println("  " + titulo);
        System.out.println(LINHA);
    }
}