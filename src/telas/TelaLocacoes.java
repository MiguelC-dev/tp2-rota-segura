package telas;

import servico.ClienteService;
import servico.VeiculoService;
import servico.LocacaoService;

import modelo.Cliente;
import modelo.Veiculo;
import modelo.Locacao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

public class TelaLocacoes extends JFrame {

    private final Color COR_FUNDO = new Color(11, 13, 18);
    private final Color COR_PAINEL = new Color(17, 20, 28);
    private final Color COR_DESTAQUE = new Color(229, 9, 20);
    private final Color COR_TEXTO = new Color(245, 245, 245);

    private JComboBox<Cliente> cbCliente;
    private JComboBox<Veiculo> cbVeiculo;

    private JTextField txtDataInicio;
    private JTextField txtDataFim;

    private DefaultTableModel modeloTabela;
    private JTable tabela;

    private final ClienteService clienteService =
            new ClienteService();

    private final VeiculoService veiculoService =
            new VeiculoService();

    private final LocacaoService locacaoService =
            new LocacaoService();

    public TelaLocacoes() {

        setTitle("Rota Segura - Locações");
        setSize(1100, 680);
        setMinimumSize(new Dimension(900, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel principal = new JPanel(new BorderLayout(15, 15));

        principal.setBackground(COR_FUNDO);

        principal.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        JPanel topo = new JPanel();

        topo.setOpaque(false);

        topo.setLayout(
                new BoxLayout(topo, BoxLayout.Y_AXIS)
        );

        JLabel titulo = new JLabel("Gerenciamento de Locações");

        titulo.setForeground(COR_TEXTO);
        titulo.setFont(new Font("Arial", Font.BOLD, 25));

        topo.add(titulo);
        topo.add(Box.createVerticalStrut(20));
        topo.add(criarFormulario());

        principal.add(topo, BorderLayout.NORTH);

        modeloTabela = new DefaultTableModel(
                new Object[]{
                        "Cliente",
                        "CPF",
                        "Veículo",
                        "Placa",
                        "Início",
                        "Prevista",
                        "Devolução real",
                        "Valor final",
                        "Status"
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
        tabela.setFont(new Font("Arial", Font.PLAIN, 12));

        tabela.setSelectionBackground(new Color(90, 30, 35));
        tabela.setSelectionForeground(Color.WHITE);

        tabela.getTableHeader().setBackground(COR_DESTAQUE);
        tabela.getTableHeader().setForeground(Color.WHITE);
        tabela.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        JScrollPane rolagem = new JScrollPane(tabela);

        rolagem.getViewport().setBackground(COR_PAINEL);

        rolagem.setBorder(
                BorderFactory.createLineBorder(
                        new Color(45, 50, 62)
                )
        );

        principal.add(rolagem, BorderLayout.CENTER);

        JPanel botoes = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );

        botoes.setOpaque(false);

        JButton btnAtualizar = criarBotao("Atualizar lista");
        JButton btnDevolver = criarBotao("Finalizar contrato");
        JButton btnFechar = criarBotao("Fechar");

        btnAtualizar.addActionListener(
                e -> carregarDados()
        );

        btnDevolver.addActionListener(
                e -> finalizarContrato()
        );

        btnFechar.addActionListener(
                e -> dispose()
        );

        botoes.add(btnAtualizar);
        botoes.add(btnDevolver);
        botoes.add(btnFechar);

        principal.add(botoes, BorderLayout.SOUTH);

        setContentPane(principal);

        configurarSeletores();
        carregarDados();
    }

    private JPanel criarFormulario() {

        JPanel conjunto = new JPanel(new BorderLayout(10, 10));

        conjunto.setOpaque(false);

        JPanel formulario = new JPanel(
                new GridLayout(2, 4, 10, 8)
        );

        formulario.setBackground(COR_PAINEL);

        formulario.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(45, 50, 62)
                        ),
                        BorderFactory.createEmptyBorder(
                                15, 15, 15, 15
                        )
                )
        );

        cbCliente = new JComboBox<>();
        cbVeiculo = new JComboBox<>();

        txtDataInicio = new JTextField();
        txtDataFim = new JTextField();

        txtDataInicio.setToolTipText("Formato: AAAA-MM-DD");
        txtDataFim.setToolTipText("Formato: AAAA-MM-DD");

        adicionarLabel(formulario, "Cliente");
        adicionarLabel(formulario, "Veículo disponível");
        adicionarLabel(formulario, "Data de início");
        adicionarLabel(formulario, "Devolução prevista");

        formulario.add(cbCliente);
        formulario.add(cbVeiculo);
        formulario.add(txtDataInicio);
        formulario.add(txtDataFim);

        conjunto.add(formulario, BorderLayout.CENTER);

        JPanel acoes = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        acoes.setOpaque(false);

        JButton btnCadastrar = criarBotao("Nova locação");

        btnCadastrar.addActionListener(
                e -> cadastrarLocacao()
        );

        acoes.add(btnCadastrar);

        conjunto.add(acoes, BorderLayout.SOUTH);

        return conjunto;
    }

    private void adicionarLabel(JPanel painel, String texto) {

        JLabel label = new JLabel(texto);

        label.setForeground(COR_TEXTO);
        label.setFont(new Font("Arial", Font.BOLD, 12));

        painel.add(label);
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

    private void configurarSeletores() {

        cbCliente.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> lista,
                    Object valor,
                    int indice,
                    boolean selecionado,
                    boolean foco
            ) {

                super.getListCellRendererComponent(
                        lista,
                        valor,
                        indice,
                        selecionado,
                        foco
                );

                if (valor instanceof Cliente) {

                    Cliente cliente = (Cliente) valor;

                    setText(
                            cliente.getNome()
                            + " - "
                            + cliente.getCpf()
                    );
                }

                return this;
            }
        });

        cbVeiculo.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> lista,
                    Object valor,
                    int indice,
                    boolean selecionado,
                    boolean foco
            ) {

                super.getListCellRendererComponent(
                        lista,
                        valor,
                        indice,
                        selecionado,
                        foco
                );

                if (valor instanceof Veiculo) {

                    Veiculo veiculo = (Veiculo) valor;

                    setText(
                            veiculo.getModelo()
                            + " - "
                            + veiculo.getPlaca()
                    );
                }

                return this;
            }
        });
    }

    private void carregarDados() {

        try {

            ArrayList<Cliente> clientes =
                    clienteService.listarTodos();

            ArrayList<Veiculo> veiculos =
                    veiculoService.listarTodos();

            ArrayList<Locacao> locacoes =
                    locacaoService.listarHistorico();

            cbCliente.removeAllItems();

            for (Cliente cliente : clientes) {
                cbCliente.addItem(cliente);
            }

            cbVeiculo.removeAllItems();

            for (Veiculo veiculo : veiculos) {

                if (veiculo.isDisponivel()) {
                    cbVeiculo.addItem(veiculo);
                }
            }

            modeloTabela.setRowCount(0);

            for (Locacao locacao : locacoes) {

                String dataReal =
                        locacao.getDataDevolucaoReal() == null
                        ? "Pendente"
                        : locacao.getDataDevolucaoReal().toString();

                modeloTabela.addRow(new Object[]{

                        locacao.getCliente().getNome(),

                        locacao.getCliente().getCpf(),

                        locacao.getVeiculo().getModelo(),

                        locacao.getVeiculo().getPlaca(),

                        locacao.getDataInicio(),

                        locacao.getDataFim(),

                        dataReal,

                        String.format(
                                "R$ %.2f",
                                locacao.getValorTotal()
                        ),

                        locacao.getStatus()
                });
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível carregar as informações.\n"
                    + "Verifique a conexão com o banco de dados.\n\n"
                    + e.getMessage(),
                    "Erro no banco de dados",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void cadastrarLocacao() {

        Cliente cliente =
                (Cliente) cbCliente.getSelectedItem();

        Veiculo veiculo =
                (Veiculo) cbVeiculo.getSelectedItem();

        String inicioTexto =
                txtDataInicio.getText().trim();

        String fimTexto =
                txtDataFim.getText().trim();

        if (cliente == null || veiculo == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Cadastre clientes e veículos disponíveis antes de realizar uma locação.",
                    "Atenção",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (inicioTexto.isEmpty() || fimTexto.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Informe as datas da locação.",
                    "Atenção",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            LocalDate dataInicio =
                    LocalDate.parse(inicioTexto);

            LocalDate dataFim =
                    LocalDate.parse(fimTexto);

            if (!dataFim.isAfter(dataInicio)) {

                throw new IllegalArgumentException(
                        "A data de devolução deve ser posterior à data de início."
                );
            }

            Locacao locacao = new Locacao(
                    cliente,
                    veiculo,
                    dataInicio,
                    dataFim
            );

            locacaoService.cadastrar(locacao);

            JOptionPane.showMessageDialog(
                    this,
                    "Locação realizada com sucesso!\n\n"
                    + "Cliente: " + cliente.getNome()
                    + "\nVeículo: " + veiculo.getModelo()
                    + "\nPlaca: " + veiculo.getPlaca()
                    + String.format(
                            "\nValor previsto: R$ %.2f",
                            locacao.getValorTotal()
                    ),
                    "Locação cadastrada",
                    JOptionPane.INFORMATION_MESSAGE
            );

            limparCampos();
            carregarDados();

        } catch (DateTimeParseException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Informe as datas no formato AAAA-MM-DD.",
                    "Data inválida",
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
                    "Não foi possível realizar a locação.\n\n"
                    + e.getMessage(),
                    "Erro no banco de dados",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void finalizarContrato() {

        int linha = tabela.getSelectedRow();

        if (linha == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Selecione uma locação na tabela.",
                    "Atenção",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int linhaModelo =
                tabela.convertRowIndexToModel(linha);

        String placa = modeloTabela.getValueAt(
                linhaModelo, 3
        ).toString();

        String status = modeloTabela.getValueAt(
                linhaModelo, 8
        ).toString();

        if (!status.equalsIgnoreCase("ATIVA")) {

            JOptionPane.showMessageDialog(
                    this,
                    "Essa locação já foi finalizada.",
                    "Atenção",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        LocalDate dataDevolucao = LocalDate.now();

        int confirmacao = JOptionPane.showConfirmDialog(
                this,
                "Confirma o fechamento do contrato?\n\n"
                + "Veículo: " + placa
                + "\nData de devolução: " + dataDevolucao,
                "Finalizar contrato",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacao != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            Locacao locacaoFinalizada =
                    locacaoService.finalizarPorPlaca(
                            placa,
                            dataDevolucao
                    );

            JOptionPane.showMessageDialog(
                    this,
                    criarComprovante(locacaoFinalizada),
                    "Comprovante de fechamento",
                    JOptionPane.INFORMATION_MESSAGE
            );

            carregarDados();

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Não foi possível finalizar",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível finalizar o contrato.\n\n"
                    + e.getMessage(),
                    "Erro no banco de dados",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String criarComprovante(Locacao locacao) {

        return "===== COMPROVANTE DE FECHAMENTO =====\n\n"
                + "Cliente: " + locacao.getCliente().getNome()
                + "\nCPF: " + locacao.getCliente().getCpf()
                + "\nVeículo: " + locacao.getVeiculo().getModelo()
                + "\nPlaca: " + locacao.getVeiculo().getPlaca()
                + "\nData de início: " + locacao.getDataInicio()
                + "\nDevolução prevista: " + locacao.getDataFim()
                + "\nDevolução real: " + locacao.getDataDevolucaoReal()
                + String.format(
                        "\nValor final: R$ %.2f",
                        locacao.getValorTotal()
                )
                + "\nStatus: " + locacao.getStatus()
                + "\n\n=====================================";
    }

    private void limparCampos() {

        txtDataInicio.setText("");
        txtDataFim.setText("");

        cbCliente.setSelectedIndex(-1);
        cbVeiculo.setSelectedIndex(-1);
    }
}
