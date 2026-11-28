package dao;

import conexao.Conexao;
import modelo.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ClienteDAO {

    public void cadastrar(Cliente cliente) throws SQLException {

        String sql = "INSERT INTO clientes (nome, cpf, telefone) "
                + "VALUES (?, ?, ?)";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, cliente.getNome());
            stmt.setString(2, cliente.getCpf());
            stmt.setString(3, cliente.getTelefone());

            stmt.executeUpdate();
        }
    }

    public ArrayList<Cliente> listarTodos() throws SQLException {

        ArrayList<Cliente> clientes = new ArrayList<>();

        String sql = "SELECT * FROM clientes ORDER BY nome";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet resultado = stmt.executeQuery()) {

            while (resultado.next()) {

                Cliente cliente = new Cliente(
                        resultado.getString("nome"),
                        resultado.getString("cpf"),
                        resultado.getString("telefone")
                );

                clientes.add(cliente);
            }
        }

        return clientes;
    }

    public Cliente buscarPorCpf(String cpf) throws SQLException {

        String sql = "SELECT * FROM clientes WHERE cpf = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, cpf);

            try (ResultSet resultado = stmt.executeQuery()) {

                if (resultado.next()) {

                    return new Cliente(
                            resultado.getString("nome"),
                            resultado.getString("cpf"),
                            resultado.getString("telefone")
                    );
                }
            }
        }

        return null;
    }

    public void atualizar(String cpfOriginal, Cliente cliente)
            throws SQLException {

        String sql = "UPDATE clientes "
                + "SET nome = ?, telefone = ? "
                + "WHERE cpf = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, cliente.getNome());
            stmt.setString(2, cliente.getTelefone());
            stmt.setString(3, cpfOriginal);

            int linhasAlteradas = stmt.executeUpdate();

            if (linhasAlteradas == 0) {
                throw new SQLException("Cliente não encontrado.");
            }
        }
    }

    public void excluir(String cpf) throws SQLException {

        String sql = "DELETE FROM clientes WHERE cpf = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, cpf);

            int linhasAlteradas = stmt.executeUpdate();

            if (linhasAlteradas == 0) {
                throw new SQLException("Cliente não encontrado.");
            }
        }
    }
}
