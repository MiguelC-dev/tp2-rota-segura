package modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import interfaces.GeradorRelatorio;

public class Locacao implements GeradorRelatorio {

    private Cliente cliente;
    private Veiculo veiculo;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private double valorTotal;

    public Locacao(Cliente cliente, Veiculo veiculo,
                   LocalDate dataInicio, LocalDate dataFim) {

        this.cliente = cliente;
        this.veiculo = veiculo;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;

        calcularValor();
    }

    private void calcularValor() {
        long dias = ChronoUnit.DAYS.between(dataInicio, dataFim);

        if (dias <= 0) {
            dias = 1;
        }

        valorTotal = (veiculo.calcularDiaria()
                + veiculo.calcularSeguro()
                + veiculo.calcularManutencao()) * dias;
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

    public double getValorTotal() {
        return valorTotal;
    }

    public void exibirContrato() {
        System.out.println("\n===== CONTRATO DE LOCAÇÃO =====");
        System.out.println("Cliente: " + cliente.getNome());
        System.out.println("CPF: " + cliente.getCpf());
        System.out.println("Veículo: " + veiculo.getModelo());
        System.out.println("Placa: " + veiculo.getPlaca());
        System.out.println("Início: " + dataInicio);
        System.out.println("Fim: " + dataFim);
        System.out.printf("Valor total: R$ %.2f%n", valorTotal);
        System.out.println("===============================");
    }

    @Override
    public void gerarRelatorio() {
        System.out.println("\n===== RELATÓRIO DE FECHAMENTO =====");
        System.out.println("Cliente: " + cliente.getNome());
        System.out.println("Veículo: " + veiculo.getModelo());
        System.out.println("Placa: " + veiculo.getPlaca());
        System.out.println("Data de início: " + dataInicio);
        System.out.println("Data de devolução: " + dataFim);
        System.out.printf("Valor total: R$ %.2f%n", valorTotal);
        System.out.println("===================================");
    }
}