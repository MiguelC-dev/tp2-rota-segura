package telas;

import servico.VeiculoService;
import modelo.Veiculo;
import modelo.Popular;
import modelo.Sedan;
import modelo.SUV;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;

public class TelaVeiculos extends JFrame {

    private final Color COR_FUNDO = new Color(11, 13, 18);
    private final Color COR_PAINEL = new Color(17, 20, 28);
    private final Color COR_DESTAQUE = new Color(229, 9, 20);
    private final Color COR_TEXTO = new Color(245, 245, 245);

    private JTextField txtPlaca;
    private JTextField txtModelo;
    private JTextField txtAno;
    private JTextField txtBuscaPlaca;

    private JComboBox<String> cbTipo;

    private DefaultTableModel modeloTabela;
    private JTable tabela;

    private JButton btnCadastrar;
    private JButton btnEditar;
    private JButton btnCancelar;

    private String placaEmEdicao = null;

    private final VeiculoService veiculoService =
            new VeiculoService();

    public TelaVeiculos() {

        setTitle("Rota Segura - Veículos");
        setSize(1000, 620);
        setMinimumSize(new Dimension(850, 500));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel principal = new JPanel(new BorderLayout(15, 15));

        principal.setBackground(COR_FUNDO);

        principal.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        JLabel titulo = new JLabel("Gerenciamento de Veículos");

        titulo.setForeground(COR_TEXTO);
        titulo.setFont(new Font("Arial", Font.BOLD, 25));

        JPanel topo = new JPanel();

        topo.setOpaque(false);

        topo.setLayout(
                new BoxLayout(topo, BoxLayout.Y_AXIS)
        );

        topo.add(titulo);
        topo.add(Box.createVerticalStrut(20));
        topo.add(criarFormulario());

        principal.add(topo, BorderLayout.NORTH);

        modeloTabela = new DefaultTableModel(
                new Object[]{
                        "Placa",
                        "Modelo",
                        "Ano",
                        "Categoria",
                        "Disponibilidade"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        tabela = new JTable(modeloTabela);

        tabela.setBackground(COR_PAINEL);
        tabela.setForeground(COR_TEXTO);
        tabela.setGridColor(new Color(45, 50, 62));
        tabela.setRowHeight(30);
        tabela.setFont(new Font("Arial", Font.PLAIN, 13));

        tabela.setSelectionBackground(new Color(90, 30, 35));
        tabela.setSelectionForeground(Color.WHITE);

        tabela.getTableHeader().setBackground(COR_DESTAQUE);
        tabela.getTableHeader().setForeground(Color.WHITE);

        tabela.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        JScrollPane rolagem = new JScrollPane(tabela);

        rolagem.getViewport().setBackground(COR_PAINEL);

        rolagem.setBorder(
                BorderFactory.createLineBorder(
                        new Color(45, 50, 62)
                )
        );

        principal.add(rolagem, BorderLayout.CENTER);

        principal.add(criarRodape(), BorderLayout.SOUTH);

        setContentPane(principal);

        carregarVeiculos();
    }

    private JPanel criarFormulario() {

        JPanel conjunto = new JPanel(new BorderLayout(10, 10));

        conjunto.setOpaque(false);

        JPanel campos = new JPanel(
                new GridLayout(1, 4, 10, 8)
        );

        campos.setBackground(COR_PAINEL);

        campos.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(45, 50, 62)
                        ),
                        BorderFactory.createEmptyBorder(
                                15, 15, 15, 15
                        )
                )
        );

        txtPlaca = new JTextField();
        txtModelo = new JTextField();
        txtAno = new JTextField();

        cbTipo = new JComboBox<>(
                new String[]{"Popular", "Sedan", "SUV"}
        );

        adicionarCampo(campos, "Placa", txtPlaca);
        adicionarCampo(campos, "Modelo", txtModelo);
        adicionarCampo(campos, "Ano", txtAno);
        adicionarCampo(campos, "Categoria", cbTipo);

        conjunto.add(campos, BorderLayout.CENTER);

        JPanel acoes = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        acoes.setOpaque(false);

        btnEditar = criarBotao("Editar selecionado");
        btnCancelar = criarBotao("Cancelar edição");
        btnCadastrar = criarBotao("Cadastrar veículo");

        btnCancelar.setEnabled(false);

        btnEditar.addActionListener(
                e -> editarSelecionado()
        );

        btnCancelar.addActionListener(
                e -> cancelarEdicao()
        );

        btnCadastrar.addActionListener(
                e -> cadastrarOuAtualizar()
        );

        acoes.add(btnEditar);
        acoes.add(btnCancelar);
        acoes.add(btnCadastrar);

        conjunto.add(acoes, BorderLayout.SOUTH);

        return conjunto;
    }

    private JPanel criarRodape() {

        JPanel rodape = new JPanel(new BorderLayout(10, 10));

        rodape.setOpaque(false);

        JPanel busca = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        busca.setOpaque(false);

        txtBuscaPlaca = new JTextField(12);

        JButton btnBuscar = criarBotao("Buscar placa");
        JButton btnListar = criarBotao("Listar todos");

        btnBuscar.addActionListener(
                e -> buscarVeiculo()
        );

        btnListar.addActionListener(
                e -> carregarVeiculos()
        );

        busca.add(new JLabel("Buscar:"));
        busca.add(txtBuscaPlaca);
        busca.add(btnBuscar);
        busca.add(btnListar);

        JPanel acoes = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        acoes.setOpaque(false);

        JButton btnExcluir = criarBotao("Excluir selecionado");
        JButton btnFechar = criarBotao("Fechar");

        btnExcluir.addActionListener(
                e -> excluirSelecionado()
        );

        btnFechar.addActionListener(
                e -> dispose()
        );

        acoes.add(btnExcluir);
        acoes.add(btnFechar);

        rodape.add(busca, BorderLayout.WEST);
        rodape.add(acoes, BorderLayout.EAST);

        return rodape;
    }

    private void adicionarCampo(
            JPanel painel,
            String texto,
            JComponent campo
    ) {

        JPanel grupo = new JPanel(new BorderLayout(5, 5));

        grupo.setBackground(COR_PAINEL);

        JLabel label = new JLabel(texto);

        label.setForeground(COR_TEXTO);
        label.setFont(new Font("Arial", Font.BOLD, 12));

        grupo.add(label, BorderLayout.NORTH);
        grupo.add(campo, BorderLayout.CENTER);

        painel.add(grupo);
    }

    private JButton criarBotao(String texto) {

        JButton botao = new JButton(texto);

        botao.setBackground(COR_DESTAQUE);
        botao.setForeground(Color.WHITE);

        botao.setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        botao.setFocusPainted(false);

        botao.setBorder(
                BorderFactory.createEmptyBorder(
                        10, 15, 10, 15
                )
        );

        botao.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        return botao;
    }

    private void cadastrarOuAtualizar() {

        String placa = txtPlaca.getText().trim();
        String modelo = txtModelo.getText().trim();
        String anoTexto = txtAno.getText().trim();

        if (placa.isEmpty() || modelo.isEmpty() || anoTexto.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Preencha todos os campos.",
                    "Atenção",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            int ano = Integer.parseInt(anoTexto);

            if (ano <= 0) {
                throw new NumberFormatException();
            }

            String tipo = (String) cbTipo.getSelectedItem();

            Veiculo veiculo;

            switch (tipo) {

                case "Popular":
                    veiculo = new Popular(placa, modelo, ano);
                    break;

                case "Sedan":
                    veiculo = new Sedan(placa, modelo, ano);
                    break;

                case "SUV":
                    veiculo = new SUV(placa, modelo, ano);
                    break;

                default:
                    throw new IllegalArgumentException(
                            "Categoria inválida."
                    );
            }

            if (placaEmEdicao == null) {

                veiculoService.cadastrar(veiculo);

                JOptionPane.showMessageDialog(
                        this,
                        "Veículo cadastrado com sucesso!"
                );

            } else {

                veiculoService.atualizar(
                        placaEmEdicao,
                        veiculo
                );

                JOptionPane.showMessageDialog(
                        this,
                        "Veículo atualizado com sucesso!"
                );
            }

            cancelarEdicao();
            carregarVeiculos();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Informe um ano válido.",
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Atenção",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível salvar o veículo.\n\n"
                    + e.getMessage(),
                    "Erro no banco de dados",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void editarSelecionado() {

        int linha = tabela.getSelectedRow();

        if (linha == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Selecione um veículo na tabela para editar.",
                    "Atenção",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int linhaModelo =
                tabela.convertRowIndexToModel(linha);

        String placa = modeloTabela.getValueAt(
                linhaModelo, 0
        ).toString();

        String modelo = modeloTabela.getValueAt(
                linhaModelo, 1
        ).toString();

        String ano = modeloTabela.getValueAt(
                linhaModelo, 2
        ).toString();

        String tipo = modeloTabela.getValueAt(
                linhaModelo, 3
        ).toString();

        String disponibilidade = modeloTabela.getValueAt(
                linhaModelo, 4
        ).toString();

        if (disponibilidade.equalsIgnoreCase("Ocupado")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Não é possível editar um veículo que está ocupado.",
                    "Atenção",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        placaEmEdicao = placa;

        txtPlaca.setText(placa);
        txtModelo.setText(modelo);
        txtAno.setText(ano);

        txtPlaca.setEnabled(false);

        cbTipo.setSelectedItem(tipo);

        btnCadastrar.setText("Salvar alterações");
        btnEditar.setEnabled(false);
        btnCancelar.setEnabled(true);
    }

    private void cancelarEdicao() {

        placaEmEdicao = null;

        txtPlaca.setEnabled(true);

        txtPlaca.setText("");
        txtModelo.setText("");
        txtAno.setText("");

        cbTipo.setSelectedIndex(0);

        btnCadastrar.setText("Cadastrar veículo");
        btnEditar.setEnabled(true);
        btnCancelar.setEnabled(false);

        tabela.clearSelection();
    }

    private void excluirSelecionado() {

        int linha = tabela.getSelectedRow();

        if (linha == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Selecione um veículo na tabela para excluir.",
                    "Atenção",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int linhaModelo =
                tabela.convertRowIndexToModel(linha);

        String placa = modeloTabela.getValueAt(
                linhaModelo, 0
        ).toString();

        int confirmacao = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente excluir o veículo "
                + placa + "?",
                "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacao != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            veiculoService.excluir(placa);

            JOptionPane.showMessageDialog(
                    this,
                    "Veículo excluído com sucesso!"
            );

            cancelarEdicao();
            carregarVeiculos();

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Não foi possível excluir",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao excluir o veículo.\n\n"
                    + e.getMessage(),
                    "Erro no banco de dados",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void buscarVeiculo() {

        String placa = txtBuscaPlaca.getText().trim();

        if (placa.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Informe a placa que deseja pesquisar.",
                    "Atenção",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            Veiculo veiculo =
                    veiculoService.buscarPorPlaca(placa);

            modeloTabela.setRowCount(0);

            if (veiculo == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Nenhum veículo encontrado com essa placa."
                );

                return;
            }

            adicionarLinhaTabela(veiculo);

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível realizar a busca.\n\n"
                    + e.getMessage(),
                    "Erro no banco de dados",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void carregarVeiculos() {

        try {

            ArrayList<Veiculo> veiculos =
                    veiculoService.listarTodos();

            modeloTabela.setRowCount(0);

            for (Veiculo veiculo : veiculos) {
                adicionarLinhaTabela(veiculo);
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível carregar os veículos.\n"
                    + "Verifique a conexão com o banco de dados.\n\n"
                    + e.getMessage(),
                    "Erro no banco de dados",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void adicionarLinhaTabela(Veiculo veiculo) {

        String categoria =
                veiculo.getClass().getSimpleName();

        String disponibilidade = veiculo.isDisponivel()
                ? "Disponível"
                : "Ocupado";

        modeloTabela.addRow(new Object[]{
                veiculo.getPlaca(),
                veiculo.getModelo(),
                veiculo.getAno(),
                categoria,
                disponibilidade
        });
    }
}
