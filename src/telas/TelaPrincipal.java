package telas;

import javax.swing.*;
import java.awt.*;

public class TelaPrincipal extends JFrame {

    private final Color COR_FUNDO = new Color(11, 13, 18);
    private final Color COR_MENU = new Color(17, 20, 28);
    private final Color COR_CARTAO = new Color(25, 29, 39);
    private final Color COR_DESTAQUE = new Color(229, 9, 20);
    private final Color COR_TEXTO = new Color(245, 245, 245);

    private JPanel painelConteudo;

    public TelaPrincipal() {

        setTitle("Rota Segura - Sistema de Locação");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        add(criarMenuLateral(), BorderLayout.WEST);

        painelConteudo = new JPanel(new BorderLayout());

        add(painelConteudo, BorderLayout.CENTER);

        atualizarPainel(
                "Visão geral",
                "Bem-vindo ao sistema de locação de veículos."
        );
    }

    private JPanel criarMenuLateral() {

        JPanel menu = new JPanel();

        menu.setBackground(COR_MENU);
        menu.setPreferredSize(new Dimension(230, 0));

        menu.setBorder(
                BorderFactory.createEmptyBorder(25, 18, 20, 18)
        );

        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));

        JLabel titulo = new JLabel("ROTA SEGURA");
        titulo.setForeground(COR_TEXTO);
        titulo.setFont(new Font("Arial", Font.BOLD, 23));

        JLabel subtitulo = new JLabel("Sistema de Locação");
        subtitulo.setForeground(Color.GRAY);
        subtitulo.setFont(new Font("Arial", Font.PLAIN, 12));

        menu.add(titulo);
        menu.add(Box.createVerticalStrut(5));
        menu.add(subtitulo);

        menu.add(Box.createVerticalStrut(40));

        JButton btnInicio = criarBotao("Visão geral");
        JButton btnVeiculos = criarBotao("Veículos");
        JButton btnClientes = criarBotao("Clientes");
        JButton btnLocacoes = criarBotao("Locações");
        JButton btnRelatorios = criarBotao("Relatórios");

        btnInicio.addActionListener(e ->
                atualizarPainel(
                        "Visão geral",
                        "Bem-vindo ao sistema de locação de veículos."
                )
        );

        btnVeiculos.addActionListener(e -> {
            TelaVeiculos tela = new TelaVeiculos();
            tela.setVisible(true);
        });

        btnClientes.addActionListener(e -> {
            TelaClientes tela = new TelaClientes();
            tela.setVisible(true);
        });

        btnLocacoes.addActionListener(e -> {
            TelaLocacoes tela = new TelaLocacoes();
            tela.setVisible(true);
        });

        btnRelatorios.addActionListener(e -> {
            TelaRelatorios tela = new TelaRelatorios();
            tela.setVisible(true);
        });

        menu.add(btnInicio);
        menu.add(Box.createVerticalStrut(10));

        menu.add(btnVeiculos);
        menu.add(Box.createVerticalStrut(10));

        menu.add(btnClientes);
        menu.add(Box.createVerticalStrut(10));

        menu.add(btnLocacoes);
        menu.add(Box.createVerticalStrut(10));

        menu.add(btnRelatorios);

        menu.add(Box.createVerticalGlue());

        JButton btnSair = criarBotao("Sair");

        btnSair.setBackground(new Color(120, 25, 30));

        btnSair.addActionListener(e -> {

            int opcao = JOptionPane.showConfirmDialog(
                    this,
                    "Deseja realmente sair do sistema?",
                    "Sair",
                    JOptionPane.YES_NO_OPTION
            );

            if (opcao == JOptionPane.YES_OPTION) {
                dispose();
            }
        });

        menu.add(btnSair);

        return menu;
    }

    private JButton criarBotao(String texto) {

        JButton botao = new JButton(texto);

        botao.setFont(new Font("Arial", Font.PLAIN, 14));
        botao.setForeground(COR_TEXTO);
        botao.setBackground(COR_MENU);
        botao.setFocusPainted(false);

        botao.setBorder(
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        );

        botao.setHorizontalAlignment(SwingConstants.LEFT);

        botao.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 45)
        );

        botao.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        botao.setAlignmentX(Component.LEFT_ALIGNMENT);

        return botao;
    }

    private void atualizarPainel(String titulo, String descricao) {

        painelConteudo.removeAll();

        painelConteudo.setBackground(COR_FUNDO);

        painelConteudo.setBorder(
                BorderFactory.createEmptyBorder(40, 40, 40, 40)
        );

        JPanel cabecalho = new JPanel();

        cabecalho.setOpaque(false);

        cabecalho.setLayout(
                new BoxLayout(cabecalho, BoxLayout.Y_AXIS)
        );

        JLabel textoTitulo = new JLabel(titulo);

        textoTitulo.setFont(
                new Font("Arial", Font.BOLD, 28)
        );

        textoTitulo.setForeground(COR_TEXTO);

        JLabel textoDescricao = new JLabel(descricao);

        textoDescricao.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        textoDescricao.setForeground(Color.LIGHT_GRAY);

        cabecalho.add(textoTitulo);
        cabecalho.add(Box.createVerticalStrut(10));
        cabecalho.add(textoDescricao);

        painelConteudo.add(cabecalho, BorderLayout.NORTH);

        if (titulo.equals("Visão geral")) {

            JPanel cartoes = new JPanel(
                    new GridLayout(1, 3, 18, 18)
            );

            cartoes.setOpaque(false);

            cartoes.add(criarCartao(
                    "Veículos",
                    "Cadastre e consulte os veículos da frota."
            ));

            cartoes.add(criarCartao(
                    "Clientes",
                    "Gerencie os clientes cadastrados."
            ));

            cartoes.add(criarCartao(
                    "Locações",
                    "Controle as locações e devoluções."
            ));

            painelConteudo.add(cartoes, BorderLayout.CENTER);

        } else {

            JPanel area = new JPanel(new GridBagLayout());

            area.setBackground(COR_FUNDO);

            JLabel mensagem = new JLabel(
                    "Selecione uma opção no menu lateral."
            );

            mensagem.setForeground(Color.LIGHT_GRAY);

            mensagem.setFont(
                    new Font("Arial", Font.PLAIN, 16)
            );

            area.add(mensagem);

            painelConteudo.add(area, BorderLayout.CENTER);
        }

        painelConteudo.revalidate();
        painelConteudo.repaint();
    }

    private JPanel criarCartao(String titulo, String descricao) {

        JPanel cartao = new JPanel();

        cartao.setBackground(COR_CARTAO);

        cartao.setLayout(
                new BoxLayout(cartao, BoxLayout.Y_AXIS)
        );

        cartao.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(45, 50, 62)
                        ),
                        BorderFactory.createEmptyBorder(
                                20, 18, 20, 18
                        )
                )
        );

        JLabel nome = new JLabel(titulo);

        nome.setForeground(COR_DESTAQUE);

        nome.setFont(
                new Font("Arial", Font.BOLD, 19)
        );

        JLabel texto = new JLabel(
                "<html><div style='width:150px'>"
                        + descricao +
                "</div></html>"
        );

        texto.setForeground(Color.LIGHT_GRAY);

        texto.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        cartao.add(nome);
        cartao.add(Box.createVerticalStrut(15));
        cartao.add(texto);

        return cartao;
    }
}
