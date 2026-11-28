package telas;

import servico.LocacaoService;
import modelo.Locacao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;

public class TelaRelatorios extends JFrame {

    private final Color COR_FUNDO = new Color(11, 13, 18);
    private final Color COR_PAINEL = new Color(17, 20, 28);
    private final Color COR_DESTAQUE = new Color(229, 9, 20);
    private final Color COR_TEXTO = new Color(245, 245, 245);

    private JLabel lblTotal;
    private JLabel lblAtivas;
    private JLabel lblFinalizadas;
    private JLabel lblValor;

    private DefaultTableModel modeloTabela;

    private final LocacaoService locacaoService =
            new LocacaoService();

    public TelaRelatorios() {

        setTitle("Rota Segura - Relatórios");
        setSize(1100, 680);
        setMinimumSize(new Dimension(900, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel principal = new JPanel(new BorderLayout(15, 15));

        principal.setBackground(COR_FUNDO);

        principal.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        JLabel titulo = new JLabel("Relatórios de Locações");

        titulo.setForeground(COR_TEXTO);
        titulo.setFont(new Font("Arial", Font.BOLD, 25));

        JPanel topo = new JPanel();

        topo.setOpaque(false);

        topo.setLayout(
                new BoxLayout(topo, BoxLayout.Y_AXIS)
        );

        topo.add(titulo);
        topo.add(Box.createVerticalStrut(20));
        topo.add(criarPainelResumo());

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
                        "Valor",
                        "Status"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        JTable tabela = new JTable(modeloTabela);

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

        JButton btnAtualizar = criarBotao("Atualizar relatório");
        JButton btnFechar = criarBotao("Fechar");

        btnAtualizar.addActionListener(
                e -> carregarRelatorios()
        );

        btnFechar.addActionListener(
                e -> dispose()
        );

        botoes.add(btnAtualizar);
        botoes.add(btnFechar);

        principal.add(botoes, BorderLayout.SOUTH);

        setContentPane(principal);

        carregarRelatorios();
    }

    private JPanel criarPainelResumo() {

        JPanel painel = new JPanel(
                new GridLayout(1, 4, 12, 12)
        );

        painel.setOpaque(false);

        lblTotal = new JLabel("0");
        lblAtivas = new JLabel("0");
        lblFinalizadas = new JLabel("0");
        lblValor = new JLabel("R$ 0,00");

        painel.add(
                criarCartao("Total de locações", lblTotal)
        );

        painel.add(
                criarCartao("Locações ativas", lblAtivas)
        );

        painel.add(
                criarCartao("Finalizadas", lblFinalizadas)
        );

        painel.add(
                criarCartao("Valores registrados", lblValor)
        );

        return painel;
    }

    private JPanel criarCartao(String titulo, JLabel valor) {

        JPanel cartao = new JPanel();

        cartao.setBackground(COR_PAINEL);

        cartao.setLayout(
                new BoxLayout(cartao, BoxLayout.Y_AXIS)
        );

        cartao.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(45, 50, 62)
                        ),
                        BorderFactory.createEmptyBorder(
                                15, 15, 15, 15
                        )
                )
        );

        JLabel nome = new JLabel(titulo);

        nome.setForeground(Color.LIGHT_GRAY);

        nome.setFont(
                new Font("Arial", Font.PLAIN, 12)
        );

        valor.setForeground(COR_DESTAQUE);

        valor.setFont(
                new Font("Arial", Font.BOLD, 22)
        );

        cartao.add(nome);
        cartao.add(Box.createVerticalStrut(12));
        cartao.add(valor);

        return cartao;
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

    private void carregarRelatorios() {

        try {

            ArrayList<Locacao> locacoes =
                    locacaoService.listarHistorico();

            modeloTabela.setRowCount(0);

            int totalAtivas = 0;
            int totalFinalizadas = 0;

            double valorTotal = 0;

            for (Locacao locacao : locacoes) {

                if (locacao.getStatus().equalsIgnoreCase("ATIVA")) {

                    totalAtivas++;

                } else if (
                        locacao.getStatus().equalsIgnoreCase("FINALIZADA")
                ) {

                    totalFinalizadas++;
                }

                valorTotal += locacao.getValorTotal();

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

            lblTotal.setText(
                    String.valueOf(locacoes.size())
            );

            lblAtivas.setText(
                    String.valueOf(totalAtivas)
            );

            lblFinalizadas.setText(
                    String.valueOf(totalFinalizadas)
            );

            lblValor.setText(
                    String.format("R$ %.2f", valorTotal)
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível gerar o relatório.\n"
                    + "Verifique a conexão com o banco de dados.\n\n"
                    + e.getMessage(),
                    "Erro no banco de dados",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
