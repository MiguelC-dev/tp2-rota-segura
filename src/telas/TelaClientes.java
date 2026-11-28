package telas;

import servico.ClienteService;
import modelo.Cliente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;

public class TelaClientes extends JFrame {

    private final Color COR_FUNDO = new Color(11, 13, 18);
    private final Color COR_PAINEL = new Color(17, 20, 28);
    private final Color COR_DESTAQUE = new Color(229, 9, 20);
    private final Color COR_TEXTO = new Color(245, 245, 245);

    private JTextField txtNome;
    private JTextField txtCpf;
    private JTextField txtTelefone;
    private JTextField txtBuscaCpf;

    private DefaultTableModel modeloTabela;
    private JTable tabela;

    private JButton btnCadastrar;
    private JButton btnEditar;
    private JButton btnCancelar;

    private String cpfEmEdicao = null;

    private final ClienteService clienteService =
            new ClienteService();

    public TelaClientes() {

        setTitle("Rota Segura - Clientes");
        setSize(1000, 600);
        setMinimumSize(new Dimension(850, 500));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel principal = new JPanel(new BorderLayout(15, 15));

        principal.setBackground(COR_FUNDO);

        principal.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        JLabel titulo = new JLabel("Gerenciamento de Clientes");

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
                new Object[]{"Nome", "CPF", "Telefone"}, 0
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

        carregarClientes();
    }

    private JPanel criarFormulario() {

        JPanel conjunto = new JPanel(new BorderLayout(10, 10));

        conjunto.setOpaque(false);

        JPanel campos = new JPanel(
                new GridLayout(1, 3, 10, 8)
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

        txtNome = new JTextField();
        txtCpf = new JTextField();
        txtTelefone = new JTextField();

        adicionarCampo(campos, "Nome", txtNome);
        adicionarCampo(campos, "CPF", txtCpf);
        adicionarCampo(campos, "Telefone", txtTelefone);

        conjunto.add(campos, BorderLayout.CENTER);

        JPanel acoes = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        acoes.setOpaque(false);

        btnEditar = criarBotao("Editar selecionado");
        btnCancelar = criarBotao("Cancelar edição");
        btnCadastrar = criarBotao("Cadastrar cliente");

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

        txtBuscaCpf = new JTextField(13);

        JButton btnBuscar = criarBotao("Buscar CPF");
        JButton btnListar = criarBotao("Listar todos");

        btnBuscar.addActionListener(
                e -> buscarCliente()
        );

        btnListar.addActionListener(
                e -> carregarClientes()
        );

        busca.add(new JLabel("Buscar:"));
        busca.add(txtBuscaCpf);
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

        String nome = txtNome.getText().trim();
        String cpf = txtCpf.getText().trim();
        String telefone = txtTelefone.getText().trim();

        if (nome.isEmpty() || cpf.isEmpty() || telefone.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Preencha todos os campos.",
                    "Atenção",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            Cliente cliente = new Cliente(nome, cpf, telefone);

            if (cpfEmEdicao == null) {

                clienteService.cadastrar(cliente);

                JOptionPane.showMessageDialog(
                        this,
                        "Cliente cadastrado com sucesso!"
                );

            } else {

                clienteService.atualizar(cpfEmEdicao, cliente);

                JOptionPane.showMessageDialog(
                        this,
                        "Cliente atualizado com sucesso!"
                );
            }

            cancelarEdicao();
            carregarClientes();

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
                    "Não foi possível salvar o cliente.\n"
                    + "Verifique a conexão com o banco de dados.\n\n"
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
                    "Selecione um cliente na tabela para editar.",
                    "Atenção",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int linhaModelo =
                tabela.convertRowIndexToModel(linha);

        String nome = modeloTabela.getValueAt(
                linhaModelo, 0
        ).toString();

        String cpf = modeloTabela.getValueAt(
                linhaModelo, 1
        ).toString();

        String telefone = modeloTabela.getValueAt(
                linhaModelo, 2
        ).toString();

        cpfEmEdicao = cpf;

        txtNome.setText(nome);
        txtCpf.setText(cpf);
        txtTelefone.setText(telefone);

        txtCpf.setEnabled(false);

        btnCadastrar.setText("Salvar alterações");
        btnEditar.setEnabled(false);
        btnCancelar.setEnabled(true);
    }

    private void cancelarEdicao() {

        cpfEmEdicao = null;

        txtNome.setText("");
        txtCpf.setText("");
        txtTelefone.setText("");

        txtCpf.setEnabled(true);

        btnCadastrar.setText("Cadastrar cliente");
        btnEditar.setEnabled(true);
        btnCancelar.setEnabled(false);

        tabela.clearSelection();
    }

    private void excluirSelecionado() {

        int linha = tabela.getSelectedRow();

        if (linha == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Selecione um cliente na tabela para excluir.",
                    "Atenção",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int linhaModelo =
                tabela.convertRowIndexToModel(linha);

        String nome = modeloTabela.getValueAt(
                linhaModelo, 0
        ).toString();

        String cpf = modeloTabela.getValueAt(
                linhaModelo, 1
        ).toString();

        int confirmacao = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente excluir o cliente "
                + nome + "?\nCPF: " + cpf,
                "Confirmar exclusão",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacao != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            clienteService.excluir(cpf);

            JOptionPane.showMessageDialog(
                    this,
                    "Cliente excluído com sucesso!"
            );

            cancelarEdicao();
            carregarClientes();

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
                    "Erro ao excluir o cliente.\n\n"
                    + e.getMessage(),
                    "Erro no banco de dados",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void buscarCliente() {

        String cpf = txtBuscaCpf.getText().trim();

        if (cpf.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Informe o CPF que deseja pesquisar.",
                    "Atenção",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            Cliente cliente =
                    clienteService.buscarPorCpf(cpf);

            modeloTabela.setRowCount(0);

            if (cliente == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Nenhum cliente encontrado com esse CPF."
                );

                return;
            }

            adicionarLinhaTabela(cliente);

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
                    "Não foi possível realizar a busca.\n\n"
                    + e.getMessage(),
                    "Erro no banco de dados",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void carregarClientes() {

        try {

            ArrayList<Cliente> clientes =
                    clienteService.listarTodos();

            modeloTabela.setRowCount(0);

            for (Cliente cliente : clientes) {
                adicionarLinhaTabela(cliente);
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível carregar os clientes.\n"
                    + "Verifique a conexão com o banco de dados.\n\n"
                    + e.getMessage(),
                    "Erro no banco de dados",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void adicionarLinhaTabela(Cliente cliente) {

        modeloTabela.addRow(new Object[]{
                cliente.getNome(),
                cliente.getCpf(),
                cliente.getTelefone()
        });
    }
}
