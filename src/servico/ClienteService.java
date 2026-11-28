package servico;

import dao.ClienteDAO;
import modelo.Cliente;

import java.sql.SQLException;
import java.util.ArrayList;

public class ClienteService {

    private final ClienteDAO clienteDAO = new ClienteDAO();

    public void cadastrar(Cliente cliente) throws SQLException {

        validarCliente(cliente);

        Cliente existente =
                clienteDAO.buscarPorCpf(cliente.getCpf());

        if (existente != null) {
            throw new IllegalArgumentException(
                    "Já existe um cliente cadastrado com esse CPF."
            );
        }

        clienteDAO.cadastrar(cliente);
    }

    public void atualizar(String cpfOriginal, Cliente cliente)
            throws SQLException {

        validarCliente(cliente);

        if (cpfOriginal == null || cpfOriginal.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "CPF do cliente não informado para edição."
            );
        }

        if (clienteDAO.buscarPorCpf(cpfOriginal) == null) {
            throw new IllegalArgumentException(
                    "Cliente não encontrado."
            );
        }

        clienteDAO.atualizar(cpfOriginal, cliente);
    }

    public void excluir(String cpf) throws SQLException {

        if (cpf == null || cpf.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Informe o CPF do cliente."
            );
        }

        Cliente existente = clienteDAO.buscarPorCpf(cpf);

        if (existente == null) {
            throw new IllegalArgumentException(
                    "Cliente não encontrado."
            );
        }

        try {

            clienteDAO.excluir(cpf);

        } catch (SQLException e) {

            if (e.getSQLState() != null
                    && e.getSQLState().startsWith("23")) {

                throw new IllegalArgumentException(
                        "Não é possível excluir este cliente porque "
                        + "existem locações vinculadas a ele."
                );
            }

            throw e;
        }
    }

    public ArrayList<Cliente> listarTodos() throws SQLException {

        return clienteDAO.listarTodos();
    }

    public Cliente buscarPorCpf(String cpf) throws SQLException {

        if (cpf == null || cpf.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Informe o CPF do cliente."
            );
        }

        return clienteDAO.buscarPorCpf(cpf.trim());
    }

    private void validarCliente(Cliente cliente) {

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "Informe os dados do cliente."
            );
        }

        if (cliente.getNome() == null
                || cliente.getNome().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "O nome do cliente é obrigatório."
            );
        }

        if (cliente.getCpf() == null
                || cliente.getCpf().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "O CPF do cliente é obrigatório."
            );
        }

        String cpfNumeros = cliente.getCpf().replaceAll("\\D", "");

        if (cpfNumeros.length() != 11) {
            throw new IllegalArgumentException(
                    "O CPF deve possuir 11 números."
            );
        }

        if (cliente.getTelefone() == null
                || cliente.getTelefone().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "O telefone do cliente é obrigatório."
            );
        }
    }
}
