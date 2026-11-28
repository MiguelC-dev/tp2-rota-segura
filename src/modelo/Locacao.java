package modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import interfaces.GeradorRelatorio;

public class Locacao implements GeradorRelatorio {

    private Cliente cliente;
    private Veiculo veiculo;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private LocalDate dataDevolucaoReal;
    private double valorTotal;
    private String status;

    public Locacao(Cliente cliente, Veiculo veiculo,
                   LocalDate dataInicio, LocalDate dataFim) {

        this.cliente = cliente;
        this.veiculo = veiculo;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.status = "ATIVA";

        calcularValorPrevisto();
    }

    public Locacao(Cliente cliente, Veiculo veiculo,
                   LocalDate dataInicio, LocalDate dataFim,
                   double valorTotal, String status) {

        this(
                cliente,
                veiculo,
                dataInicio,
                dataFim,
                null,
                valorTotal,
                status
        );
    }

    public Locacao(Cliente cliente, Veiculo veiculo,
                   LocalDate dataInicio, LocalDate dataFim,
                   LocalDate dataDevolucaoReal,
                   double valorTotal, String status) {

        this.cliente = cliente;
        this.veiculo = veiculo;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.dataDevolucaoReal = dataDevolucaoReal;
        this.valorTotal = valorTotal;
        this.status = status;
    }

    private void calcularValorPrevisto() {

        long dias = ChronoUnit.DAYS.between(
                dataInicio,
                dataFim
        );

        if (dias <= 0) {
            dias = 1;
        }

        valorTotal = (
                veiculo.calcularDiaria()
                + veiculo.calcularSeguro()
                + veiculo.calcularManutencao()
        ) * dias;
    }

    public double calcularValorFinal(LocalDate dataDevolucao) {

        if (dataDevolucao == null
                || dataDevolucao.isBefore(dataInicio)) {

            throw new IllegalArgumentException(
                    "Data de devolução inválida."
            );
        }

        long dias = ChronoUnit.DAYS.between(
                dataInicio,
                dataDevolucao
        );

        if (dias <= 0) {
            dias = 1;
        }

        valorTotal = (
                veiculo.calcularDiaria()
                + veiculo.calcularSeguro()
                + veiculo.calcularManutencao()
        ) * dias;

        dataDevolucaoReal = dataDevolucao;
        status = "FINALIZADA";

        return valorTotal;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public LocalDate getDataDevolucaoReal() {
        return dataDevolucaoReal;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void exibirContrato() {

        System.out.println("\n===== CONTRATO DE LOCAÇÃO =====");

        System.out.println("Cliente: " + cliente.getNome());
        System.out.println("CPF: " + cliente.getCpf());

        System.out.println("Veículo: " + veiculo.getModelo());
        System.out.println("Placa: " + veiculo.getPlaca());

        System.out.println("Início: " + dataInicio);
        System.out.println("Devolução prevista: " + dataFim);

        if (dataDevolucaoReal != null) {
            System.out.println(
                    "Devolução real: " + dataDevolucaoReal
            );
        }

        System.out.printf(
                "Valor total: R$ %.2f%n",
                valorTotal
        );

        System.out.println("Status: " + status);
        System.out.println("===============================");
    }

    @Override
    public void gerarRelatorio() {

        System.out.println("\n===== RELATÓRIO DE FECHAMENTO =====");

        System.out.println("Cliente: " + cliente.getNome());
        System.out.println("CPF: " + cliente.getCpf());

        System.out.println("Veículo: " + veiculo.getModelo());
        System.out.println("Placa: " + veiculo.getPlaca());

        System.out.println("Data de início: " + dataInicio);
        System.out.println("Devolução prevista: " + dataFim);

        System.out.println(
                "Devolução real: "
                + (dataDevolucaoReal != null
                    ? dataDevolucaoReal
                    : "Ainda não realizada")
        );

        System.out.printf(
                "Valor final: R$ %.2f%n",
                valorTotal
        );

        System.out.println("Status: " + status);
        System.out.println("===================================");
    }
}
