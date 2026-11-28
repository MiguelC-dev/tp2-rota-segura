package servico;

import dao.VeiculoDAO;
import modelo.Veiculo;

import java.sql.SQLException;
import java.util.ArrayList;

public class VeiculoService {

    private final VeiculoDAO veiculoDAO = new VeiculoDAO();

    public void cadastrar(Veiculo veiculo) throws SQLException {

        validarVeiculo(veiculo);

        Veiculo existente =
                veiculoDAO.buscarPorPlaca(veiculo.getPlaca());

        if (existente != null) {
            throw new IllegalArgumentException(
                    "Já existe um veículo cadastrado com essa placa."
            );
        }

        veiculoDAO.cadastrar(veiculo);
    }

    public void atualizar(String placaOriginal, Veiculo veiculo)
            throws SQLException {

        validarVeiculo(veiculo);

        if (placaOriginal == null || placaOriginal.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Placa do veículo não informada para edição."
            );
        }

        Veiculo existente =
                veiculoDAO.buscarPorPlaca(placaOriginal);

        if (existente == null) {
            throw new IllegalArgumentException(
                    "Veículo não encontrado."
            );
        }

        if (!existente.isDisponivel()) {
            throw new IllegalArgumentException(
                    "Não é possível editar um veículo que está ocupado."
            );
        }

        veiculoDAO.atualizar(placaOriginal, veiculo);
    }

    public void excluir(String placa) throws SQLException {

        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Informe a placa do veículo."
            );
        }

        Veiculo existente =
                veiculoDAO.buscarPorPlaca(placa);

        if (existente == null) {
            throw new IllegalArgumentException(
                    "Veículo não encontrado."
            );
        }

        if (!existente.isDisponivel()) {
            throw new IllegalArgumentException(
                    "Não é possível excluir um veículo que está ocupado."
            );
        }

        try {

            veiculoDAO.excluir(placa);

        } catch (SQLException e) {

            if (e.getSQLState() != null
                    && e.getSQLState().startsWith("23")) {

                throw new IllegalArgumentException(
                        "Não é possível excluir este veículo porque "
                        + "existem locações vinculadas a ele."
                );
            }

            throw e;
        }
    }

    public ArrayList<Veiculo> listarTodos() throws SQLException {

        return veiculoDAO.listarTodos();
    }

    public Veiculo buscarPorPlaca(String placa) throws SQLException {

        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Informe a placa do veículo."
            );
        }

        return veiculoDAO.buscarPorPlaca(placa.trim());
    }

    public void atualizarDisponibilidade(
            String placa,
            boolean disponivel
    ) throws SQLException {

        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Informe a placa do veículo."
            );
        }

        if (veiculoDAO.buscarPorPlaca(placa) == null) {
            throw new IllegalArgumentException(
                    "Veículo não encontrado."
            );
        }

        veiculoDAO.atualizarDisponibilidade(placa, disponivel);
    }

    private void validarVeiculo(Veiculo veiculo) {

        if (veiculo == null) {
            throw new IllegalArgumentException(
                    "Informe um veículo."
            );
        }

        if (veiculo.getPlaca() == null
                || veiculo.getPlaca().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "A placa do veículo é obrigatória."
            );
        }

        if (veiculo.getModelo() == null
                || veiculo.getModelo().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "O modelo do veículo é obrigatório."
            );
        }

        if (veiculo.getAno() <= 0) {
            throw new IllegalArgumentException(
                    "Informe um ano válido."
            );
        }
    }
}
