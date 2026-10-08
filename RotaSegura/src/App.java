import modelo.*;
import excecoes.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;
import java.io.FileWriter;
import java.io.IOException;

public class App {

    static Scanner scanner = new Scanner(System.in);

    static ArrayList<Veiculo> frota = new ArrayList<>();
    static ArrayList<Cliente> clientes = new ArrayList<>();
    static ArrayList<Locacao> locacoes = new ArrayList<>();

    public static void main(String[] args) {

        int opcao;

        do {
            System.out.println();
            System.out.println("╔══════════════════════════════════╗");
            System.out.println("║          ROTA SEGURA             ║");
            System.out.println("║       Sistema de Locação         ║");
            System.out.println("╠══════════════════════════════════╣");
            System.out.println("║  1 - Cadastrar veículo           ║");
            System.out.println("║  2 - Listar veículos             ║");
            System.out.println("║  3 - Cadastrar cliente           ║");
            System.out.println("║  4 - Listar clientes             ║");
            System.out.println("║  5 - Nova locação                ║");
            System.out.println("║  6 - Devolver veículo            ║");
            System.out.println("║  7 - Relatório                   ║");
            System.out.println("║  0 - Sair                        ║");
            System.out.println("╚══════════════════════════════════╝");
            System.out.print("Digite uma opção: ");

            try {
                opcao = Integer.parseInt(scanner.nextLine());

                switch (opcao) {

                    case 1:
                        cadastrarVeiculo();
                        break;

                    case 2:
                        listarVeiculos();
                        break;

                    case 3:
                        cadastrarCliente();
                        break;

                    case 4:
                        listarClientes();
                        break;

                    case 5:
                        novaLocacao();
                        break;

                    case 6:
                        devolverVeiculo();
                        break;

                    case 7:
                        gerarRelatorio();
                        break;

                    case 0:
                        System.out.println("Sistema encerrado.");
                        break;

                    default:
                        System.out.println("Opção inválida.");
                }

            } catch (NumberFormatException e) {
                System.out.println("Digite apenas números.");
                opcao = -1;
            }

        } while (opcao != 0);

        scanner.close();
    }

    static void cadastrarVeiculo() {

        System.out.println("\n--- CADASTRO DE VEÍCULO ---");

        System.out.print("Placa: ");
        String placa = scanner.nextLine();

        System.out.print("Modelo: ");
        String modelo = scanner.nextLine();

        System.out.print("Ano: ");
        int ano = Integer.parseInt(scanner.nextLine());

        System.out.println("Tipo:");
        System.out.println("1 - Popular");
        System.out.println("2 - Sedan");
        System.out.println("3 - SUV");
        System.out.print("Escolha: ");

        int tipo = Integer.parseInt(scanner.nextLine());

        Veiculo veiculo;

        switch (tipo) {
            case 1:
                veiculo = new Popular(placa, modelo, ano);
                break;

            case 2:
                veiculo = new Sedan(placa, modelo, ano);
                break;

            case 3:
                veiculo = new SUV(placa, modelo, ano);
                break;

            default:
                System.out.println("Tipo inválido.");
                return;
        }

        frota.add(veiculo);

        System.out.println("Veículo cadastrado com sucesso!");
    }

    static void listarVeiculos() {

        System.out.println("\n--- VEÍCULOS ---");

        if (frota.isEmpty()) {
            System.out.println("Nenhum veículo cadastrado.");
            return;
        }

        for (Veiculo veiculo : frota) {
            veiculo.exibirDados();

            System.out.printf("Diária: R$ %.2f%n",
                    veiculo.calcularDiaria());

            System.out.println("----------------------");
        }
    }

    static void cadastrarCliente() {

        System.out.println("\n--- CADASTRO DE CLIENTE ---");

        System.out.print("Nome: ");
        String nome = scanner.nextLine();

        System.out.print("CPF: ");
        String cpf = scanner.nextLine();

        System.out.print("Telefone: ");
        String telefone = scanner.nextLine();

        Cliente cliente = new Cliente(nome, cpf, telefone);

        clientes.add(cliente);

        System.out.println("Cliente cadastrado com sucesso!");
    }

    static void listarClientes() {

        System.out.println("\n--- CLIENTES ---");

        if (clientes.isEmpty()) {
            System.out.println("Nenhum cliente cadastrado.");
            return;
        }

        for (Cliente cliente : clientes) {
            cliente.exibirDados();
            System.out.println("----------------------");
        }
    }

    static void novaLocacao() {

        System.out.println("\n--- NOVA LOCAÇÃO ---");

        if (clientes.isEmpty() || frota.isEmpty()) {
            System.out.println("É necessário ter clientes e veículos cadastrados.");
            return;
        }

        listarClientes();

        System.out.print("Digite o CPF do cliente: ");
        String cpf = scanner.nextLine();

        Cliente clienteEncontrado = null;

        for (Cliente cliente : clientes) {
            if (cliente.getCpf().equals(cpf)) {
                clienteEncontrado = cliente;
                break;
            }
        }

        if (clienteEncontrado == null) {
            System.out.println("Cliente não encontrado.");
            return;
        }

        listarVeiculos();

        System.out.print("Digite a placa do veículo: ");
        String placa = scanner.nextLine();

        Veiculo veiculoEncontrado = null;

        for (Veiculo veiculo : frota) {
            if (veiculo.getPlaca().equalsIgnoreCase(placa)) {
                veiculoEncontrado = veiculo;
                break;
            }
        }

        try {

            if (veiculoEncontrado == null) {
                throw new VeiculoIndisponivelException(
                        "Veículo não encontrado.");
            }

            if (!veiculoEncontrado.isDisponivel()) {
                throw new VeiculoIndisponivelException(
                        "Veículo já está ocupado.");
            }

            System.out.print("Data de início (AAAA-MM-DD): ");
            LocalDate inicio = LocalDate.parse(scanner.nextLine());

            System.out.print("Data de devolução (AAAA-MM-DD): ");
            LocalDate fim = LocalDate.parse(scanner.nextLine());

            if (!fim.isAfter(inicio)) {
                throw new DataInvalidaException(
                        "A data de devolução deve ser posterior à data de início.");
            }

            Locacao locacao = new Locacao(
                    clienteEncontrado,
                    veiculoEncontrado,
                    inicio,
                    fim
            );

            veiculoEncontrado.setDisponivel(false);

            locacoes.add(locacao);

            System.out.println("Locação realizada com sucesso!");
            locacao.exibirContrato();

            salvarHistorico(locacao);

        } catch (VeiculoIndisponivelException e) {
            System.out.println("ERRO: " + e.getMessage());

        } catch (DataInvalidaException e) {
            System.out.println("ERRO: " + e.getMessage());

        } catch (DateTimeParseException e) {
            System.out.println("ERRO: data inválida. Use AAAA-MM-DD.");
        }
    }

    static void devolverVeiculo() {

        System.out.println("\n--- DEVOLUÇÃO ---");

        System.out.print("Digite a placa do veículo: ");
        String placa = scanner.nextLine();

        for (Locacao locacao : locacoes) {

            if (locacao.getVeiculo().getPlaca().equalsIgnoreCase(placa)
                    && !locacao.getVeiculo().isDisponivel()) {

                locacao.getVeiculo().setDisponivel(true);

                System.out.println("Veículo devolvido com sucesso!");
                System.out.printf("Valor da locação: R$ %.2f%n",
                        locacao.getValorTotal());

                return;
            }
        }

        System.out.println("Nenhuma locação ativa encontrada.");
    }

    static void gerarRelatorio() {

        System.out.println("\n--- RELATÓRIO DE LOCAÇÕES ---");

        if (locacoes.isEmpty()) {
            System.out.println("Nenhuma locação registrada.");
            return;
        }

        for (Locacao locacao : locacoes) {
            locacao.gerarRelatorio();
        }
    }

    static void salvarHistorico(Locacao locacao) {

        try {

            FileWriter arquivo =
                    new FileWriter("historico.txt", true);

            arquivo.write(
                    "Cliente: " + locacao.getCliente().getNome() +
                    " | Veículo: " + locacao.getVeiculo().getModelo() +
                    " | Placa: " + locacao.getVeiculo().getPlaca() +
                    " | Início: " + locacao.getDataInicio() +
                    " | Fim: " + locacao.getDataFim() +
                    " | Valor: R$ " + locacao.getValorTotal() +
                    "\n"
            );

            arquivo.close();

        } catch (IOException e) {

            System.out.println(
                    "Não foi possível salvar o histórico."
            );
        }
    }
}