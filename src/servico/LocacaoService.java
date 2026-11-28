package servico;

import dao.LocacaoDAO;
import modelo.Locacao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class LocacaoService {

    private final LocacaoDAO locacaoDAO = new LocacaoDAO();

    public void cadastrar(Locacao locacao) throws SQLException {

        if (locacao == null) {
            throw new IllegalArgumentException(
                    "Informe os dados da locação."
            );
        }

        if (locacao.getCliente() == null) {
            throw new IllegalArgumentException(
                    "Selecione um cliente."
            );
        }

        if (locacao.getVeiculo() == null) {
            throw new IllegalArgumentException(
                    "Selecione um veículo."
            );
        }

        if (locacao.getDataInicio() == null
                || locacao.getDataFim() == null) {

            throw new IllegalArgumentException(
                    "Informe as datas da locação."
            );
        }

        if (!locacao.getDataFim().isAfter(locacao.getDataInicio())) {

            throw new IllegalArgumentException(
                    "A data de devolução deve ser posterior à data de início."
            );
        }

        if (!locacao.getStatus().equals("ATIVA")) {
            throw new IllegalArgumentException(
                    "A nova locação precisa estar ativa."
            );
        }

        locacaoDAO.cadastrar(locacao);
    }

    public Locacao finalizarPorPlaca(
            String placa,
            LocalDate dataDevolucao
    ) throws SQLException {

        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Informe a placa do veículo."
            );
        }

        if (dataDevolucao == null) {
            throw new IllegalArgumentException(
                    "Informe a data de devolução."
            );
        }

        return locacaoDAO.finalizarPorPlaca(
                placa.trim(),
                dataDevolucao
        );
    }

    public ArrayList<Locacao> listarHistorico() throws SQLException {

        return locacaoDAO.listarHistorico();
    }
}
