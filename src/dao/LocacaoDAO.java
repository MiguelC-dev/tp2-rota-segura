
package dao;

import conexao.Conexao;

import modelo.Cliente;
import modelo.Locacao;
import modelo.Veiculo;
import modelo.Popular;
import modelo.Sedan;
import modelo.SUV;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;

import java.time.LocalDate;
import java.util.ArrayList;

public class LocacaoDAO {

    public void cadastrar(Locacao locacao) throws SQLException {

        String sql = "INSERT INTO locacoes "
                + "(cliente_id, veiculo_id, data_inicio, data_fim, valor_total, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conexao = Conexao.conectar()) {

            conexao.setAutoCommit(false);

            try {

                int clienteId = buscarIdCliente(
                        conexao,
                        locacao.getCliente().getCpf()
                );

                int veiculoId = buscarIdVeiculoDisponivel(
                        conexao,
                        locacao.getVeiculo().getPlaca()
                );

                try (PreparedStatement stmt =
                             conexao.prepareStatement(sql)) {

                    stmt.setInt(1, clienteId);
                    stmt.setInt(2, veiculoId);

                    stmt.setDate(
                            3,
                            Date.valueOf(locacao.getDataInicio())
                    );

                    stmt.setDate(
                            4,
                            Date.valueOf(locacao.getDataFim())
                    );

                    stmt.setDouble(5, locacao.getValorTotal());
                    stmt.setString(6, "ATIVA");

                    stmt.executeUpdate();
                }

                String sqlVeiculo =
                        "UPDATE veiculos SET disponivel = false WHERE id = ?";

                try (PreparedStatement stmt =
                             conexao.prepareStatement(sqlVeiculo)) {

                    stmt.setInt(1, veiculoId);
                    stmt.executeUpdate();
                }

                conexao.commit();

            } catch (SQLException e) {

                conexao.rollback();
                throw e;

            } catch (RuntimeException e) {

                conexao.rollback();
                throw e;
            }
        }
    }

    public Locacao finalizarPorPlaca(
            String placa,
            LocalDate dataDevolucao
    ) throws SQLException {

        try (Connection conexao = Conexao.conectar()) {

            conexao.setAutoCommit(false);

            try {

                int locacaoId;
                int veiculoId;

                Locacao locacao;

                String sqlBusca =
                        "SELECT l.id AS locacao_id, "
                        + "l.data_inicio, "
                        + "l.data_fim, "
                        + "l.data_devolucao_real, "
                        + "l.valor_total, "
                        + "l.status, "
                        + "c.nome AS cliente_nome, "
                        + "c.cpf AS cliente_cpf, "
                        + "c.telefone AS cliente_telefone, "
                        + "v.id AS veiculo_id, "
                        + "v.placa, "
                        + "v.modelo, "
                        + "v.ano, "
                        + "v.tipo, "
                        + "v.disponivel "
                        + "FROM locacoes l "
                        + "INNER JOIN clientes c ON l.cliente_id = c.id "
                        + "INNER JOIN veiculos v ON l.veiculo_id = v.id "
                        + "WHERE v.placa = ? AND l.status = 'ATIVA' "
                        + "ORDER BY l.id DESC LIMIT 1 FOR UPDATE";

                try (PreparedStatement stmt =
                             conexao.prepareStatement(sqlBusca)) {

                    stmt.setString(1, placa);

                    try (ResultSet resultado = stmt.executeQuery()) {

                        if (!resultado.next()) {
                            throw new SQLException(
                                    "Nenhuma locação ativa encontrada para esse veículo."
                            );
                        }

                        locacaoId = resultado.getInt("locacao_id");
                        veiculoId = resultado.getInt("veiculo_id");

                        Cliente cliente = new Cliente(
                                resultado.getString("cliente_nome"),
                                resultado.getString("cliente_cpf"),
                                resultado.getString("cliente_telefone")
                        );

                        Veiculo veiculo = criarVeiculo(resultado);

                        locacao = new Locacao(
                                cliente,
                                veiculo,
                                resultado.getDate("data_inicio").toLocalDate(),
                                resultado.getDate("data_fim").toLocalDate(),
                                converterData(
                                        resultado.getDate("data_devolucao_real")
                                ),
                                resultado.getDouble("valor_total"),
                                resultado.getString("status")
                        );
                    }
                }

                double valorFinal =
                        locacao.calcularValorFinal(dataDevolucao);

                String sqlAtualizarLocacao =
                        "UPDATE locacoes "
                        + "SET data_devolucao_real = ?, "
                        + "valor_total = ?, "
                        + "status = 'FINALIZADA' "
                        + "WHERE id = ? AND status = 'ATIVA'";

                try (PreparedStatement stmt =
                             conexao.prepareStatement(sqlAtualizarLocacao)) {

                    stmt.setDate(
                            1,
                            Date.valueOf(dataDevolucao)
                    );

                    stmt.setDouble(2, valorFinal);
                    stmt.setInt(3, locacaoId);

                    int linhasAlteradas = stmt.executeUpdate();

                    if (linhasAlteradas != 1) {
                        throw new SQLException(
                                "Não foi possível finalizar a locação."
                        );
                    }
                }

                String sqlAtualizarVeiculo =
                        "UPDATE veiculos SET disponivel = true WHERE id = ?";

                try (PreparedStatement stmt =
                             conexao.prepareStatement(sqlAtualizarVeiculo)) {

                    stmt.setInt(1, veiculoId);

                    int linhasAlteradas = stmt.executeUpdate();

                    if (linhasAlteradas != 1) {
                        throw new SQLException(
                                "Não foi possível liberar o veículo."
                        );
                    }
                }

                conexao.commit();

                return locacao;

            } catch (SQLException e) {

                conexao.rollback();
                throw e;

            } catch (RuntimeException e) {

                conexao.rollback();
                throw e;
            }
        }
    }

    // Mantido para compatibilidade com a versão anterior.
    public void finalizarPorPlaca(String placa) throws SQLException {

        finalizarPorPlaca(placa, LocalDate.now());
    }

    public ArrayList<Locacao> listarHistorico() throws SQLException {

        ArrayList<Locacao> locacoes = new ArrayList<>();

        String sql = "SELECT "
                + "c.nome AS cliente_nome, "
                + "c.cpf AS cliente_cpf, "
                + "c.telefone AS cliente_telefone, "
                + "v.placa, "
                + "v.modelo, "
                + "v.ano, "
                + "v.tipo, "
                + "v.disponivel, "
                + "l.data_inicio, "
                + "l.data_fim, "
                + "l.data_devolucao_real, "
                + "l.valor_total, "
                + "l.status "
                + "FROM locacoes l "
                + "INNER JOIN clientes c ON l.cliente_id = c.id "
                + "INNER JOIN veiculos v ON l.veiculo_id = v.id "
                + "ORDER BY l.id DESC";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet resultado = stmt.executeQuery()) {

            while (resultado.next()) {

                Cliente cliente = new Cliente(
                        resultado.getString("cliente_nome"),
                        resultado.getString("cliente_cpf"),
                        resultado.getString("cliente_telefone")
                );

                Veiculo veiculo = criarVeiculo(resultado);

                Locacao locacao = new Locacao(
                        cliente,
                        veiculo,
                        resultado.getDate("data_inicio").toLocalDate(),
                        resultado.getDate("data_fim").toLocalDate(),
                        converterData(
                                resultado.getDate("data_devolucao_real")
                        ),
                        resultado.getDouble("valor_total"),
                        resultado.getString("status")
                );

                locacoes.add(locacao);
            }
        }

        return locacoes;
    }

    private int buscarIdCliente(
            Connection conexao,
            String cpf
    ) throws SQLException {

        String sql = "SELECT id FROM clientes WHERE cpf = ?";

        try (PreparedStatement stmt =
                     conexao.prepareStatement(sql)) {

            stmt.setString(1, cpf);

            try (ResultSet resultado = stmt.executeQuery()) {

                if (resultado.next()) {
                    return resultado.getInt("id");
                }
            }
        }

        throw new SQLException(
                "Cliente não encontrado no banco de dados."
        );
    }

    private int buscarIdVeiculoDisponivel(
            Connection conexao,
            String placa
    ) throws SQLException {

        String sql = "SELECT id, disponivel FROM veiculos "
                + "WHERE placa = ? FOR UPDATE";

        try (PreparedStatement stmt =
                     conexao.prepareStatement(sql)) {

            stmt.setString(1, placa);

            try (ResultSet resultado = stmt.executeQuery()) {

                if (resultado.next()) {

                    if (!resultado.getBoolean("disponivel")) {
                        throw new SQLException(
                                "Veículo já está ocupado."
                        );
                    }

                    return resultado.getInt("id");
                }
            }
        }

        throw new SQLException(
                "Veículo não encontrado no banco de dados."
        );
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
                throw new SQLException(
                        "Categoria de veículo inválida."
                );
        }

        veiculo.setDisponivel(
                resultado.getBoolean("disponivel")
        );

        return veiculo;
    }

    private LocalDate converterData(Date data) {

        if (data == null) {
            return null;
        }

        return data.toLocalDate();
    }
}
