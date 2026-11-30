package view;

import model.Plataforma;
import model.PlataformaArquivo;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.BorderFactory;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

public class JanelaPrincipal extends JFrame {

    private final Plataforma plataforma;
    private final PlataformaArquivo arquivo;

    private final JButton btnEstacoes = criarBotao("Estações", "Cadastro e manutenção de estações");
    private final JButton btnVeiculos = criarBotao("Veículos", "Cadastro, disponibilidade e manutenção");
    private final JButton btnUsuarios = criarBotao("Usuários", "Cadastro, recarga e situação da conta");
    private final JButton btnViagens = criarBotao("Viagens", "Iniciar e encerrar viagens");
    private final JButton btnExtrato = criarBotao("Extrato", "Lançamentos e saldo por usuário");
    private final JButton btnFaturamento = criarBotao("Faturamento", "Resumo de viagens por período");
    private final JLabel lblMensagem = new JLabel("Dados salvos automaticamente ao concluir operações.");

    public JanelaPrincipal(Plataforma plataforma, PlataformaArquivo arquivo) {
        super("GiroBlu | Painel de Operação");
        this.plataforma = plataforma;
        this.arquivo = arquivo;

        JLabel titulo = new JLabel("GiroBlu", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 24f));
        JLabel subtitulo = new JLabel("Painel de operação", SwingConstants.CENTER);
        subtitulo.setFont(subtitulo.getFont().deriveFont(Font.PLAIN, 14f));
        JPanel pnlTitulo = new JPanel(new GridLayout(2, 1, 0, 2));
        pnlTitulo.setBorder(BorderFactory.createEmptyBorder(18, 12, 12, 12));
        pnlTitulo.add(titulo);
        pnlTitulo.add(subtitulo);

        JPanel pnlBotoes = new JPanel(new GridLayout(2, 3, 10, 10));
        pnlBotoes.setBorder(BorderFactory.createEmptyBorder(8, 18, 14, 18));
        pnlBotoes.add(btnEstacoes);
        pnlBotoes.add(btnVeiculos);
        pnlBotoes.add(btnUsuarios);
        pnlBotoes.add(btnViagens);
        pnlBotoes.add(btnExtrato);
        pnlBotoes.add(btnFaturamento);

        JPanel pnlRodape = new JPanel(new BorderLayout());
        pnlRodape.setBorder(BorderFactory.createEmptyBorder(5, 14, 10, 14));
        pnlRodape.add(lblMensagem);

        setLayout(new BorderLayout());
        add(pnlTitulo, BorderLayout.NORTH);
        add(pnlBotoes, BorderLayout.CENTER);
        add(pnlRodape, BorderLayout.SOUTH);

        btnEstacoes.addActionListener(e -> new EstacaoUi(plataforma, arquivo).setVisible(true));
        btnVeiculos.addActionListener(e -> new VeiculoUi(plataforma, arquivo).setVisible(true));
        btnUsuarios.addActionListener(e -> new UsuarioUi(plataforma, arquivo).setVisible(true));
        btnViagens.addActionListener(e -> new ViagemUi(plataforma, arquivo).setVisible(true));
        btnExtrato.addActionListener(e -> new ExtratoUi(plataforma).setVisible(true));
        btnFaturamento.addActionListener(e -> new FaturamentoUi(plataforma).setVisible(true));

        // O fechamento deve passar por salvarESair pra preservar os dados.
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salvarESair();
            }
        });

        setSize(760, 390);
        setLocationRelativeTo(null);
    }

    private static JButton criarBotao(String titulo, String descricao) {
        JButton botao = new JButton("<html><div style='text-align:center'><b>"
                + titulo + "</b><br><span style='font-size:10px'>"
                + descricao + "</span></div></html>");
        botao.setMargin(new Insets(10, 8, 10, 8));
        botao.setFocusPainted(false);
        return botao;
    }

    private void salvarESair() {
        try {
            arquivo.salvar(plataforma);
            System.exit(0);
        } catch (IOException ex) {
            int opcao = JOptionPane.showConfirmDialog(this,
                    "Não foi possível salvar os dados: " + ex.getMessage() + "\nSair mesmo assim?",
                    "Erro ao salvar", JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);
            if (opcao == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        }
    }
}