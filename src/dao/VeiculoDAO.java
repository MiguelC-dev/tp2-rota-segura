package dao;

import conexao.Conexao;
import modelo.Veiculo;
import modelo.Popular;
import modelo.Sedan;
import modelo.SUV;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class VeiculoDAO {

    public void cadastrar(Veiculo veiculo) throws SQLException {

        String sql = "INSERT INTO veiculos "
                + "(placa, modelo, ano, tipo, disponivel) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, veiculo.getPlaca());
            stmt.setString(2, veiculo.getModelo());
            stmt.setInt(3, veiculo.getAno());
            stmt.setString(4, identificarTipo(veiculo));
            stmt.setBoolean(5, veiculo.isDisponivel());

            stmt.executeUpdate();
        }
    }

    public ArrayList<Veiculo> listarTodos() throws SQLException {

        ArrayList<Veiculo> veiculos = new ArrayList<>();

        String sql = "SELECT * FROM veiculos ORDER BY modelo";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet resultado = stmt.executeQuery()) {

            while (resultado.next()) {
                veiculos.add(criarVeiculo(resultado));
            }
        }

        return veiculos;
    }

    public Veiculo buscarPorPlaca(String placa) throws SQLException {

        String sql = "SELECT * FROM veiculos WHERE placa = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, placa);

            try (ResultSet resultado = stmt.executeQuery()) {

                if (resultado.next()) {
                    return criarVeiculo(resultado);
                }
            }
        }

        return null;
    }

    public void atualizar(String placaOriginal, Veiculo veiculo)
            throws SQLException {

        String sql = "UPDATE veiculos "
                + "SET modelo = ?, ano = ?, tipo = ? "
                + "WHERE placa = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, veiculo.getModelo());
            stmt.setInt(2, veiculo.getAno());
            stmt.setString(3, identificarTipo(veiculo));
            stmt.setString(4, placaOriginal);

            int linhasAlteradas = stmt.executeUpdate();

            if (linhasAlteradas == 0) {
                throw new SQLException("Veículo não encontrado.");
            }
        }
    }

    public void excluir(String placa) throws SQLException {

        String sql = "DELETE FROM veiculos WHERE placa = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, placa);

            int linhasAlteradas = stmt.executeUpdate();

            if (linhasAlteradas == 0) {
                throw new SQLException("Veículo não encontrado.");
            }
        }
    }

    public void atualizarDisponibilidade(
            String placa,
            boolean disponivel
    ) throws SQLException {

        String sql = "UPDATE veiculos SET disponivel = ? WHERE placa = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setBoolean(1, disponivel);
            stmt.setString(2, placa);

            int linhasAlteradas = stmt.executeUpdate();

            if (linhasAlteradas == 0) {
                throw new SQLException("Veículo não encontrado.");
            }
        }
    }

    private String identificarTipo(Veiculo veiculo) throws SQLException {

        if (veiculo instanceof Popular) {
            return "POPULAR";
        }

        if (veiculo instanceof Sedan) {
            return "SEDAN";
        }

        if (veiculo instanceof SUV) {
            return "SUV";
        }

        throw new SQLException("Tipo de veículo não reconhecido.");
    }

    private Veiculo criarVeiculo(ResultSet resultado)
            throws SQLException {

        String placa = resultado.getString("placa");
        String modelo = resultado.getString("modelo");
        int ano = resultado.getInt("ano");
        String tipo = resultado.getString("tipo");

        Veiculo veiculo;

        switch (tipo) {

            case "POPULAR":
                veiculo = new Popular(placa, modelo, ano);
                break;

            case "SEDAN":
                veiculo = new Sedan(placa, modelo, ano);
                break;

            case "SUV":
                veiculo = new SUV(placa, modelo, ano);
                break;

            default:
                throw new SQLException("Categoria de veículo inválida.");
        }

        veiculo.setDisponivel(
                resultado.getBoolean("disponivel")
        );

        return veiculo;
    }
}
