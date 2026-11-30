package view;

import model.Plataforma;
import model.PlataformaArquivo;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

public class JanelaPrincipal extends JFrame {

    private Plataforma plataforma;
    private PlataformaArquivo arquivo;

    private JButton btnEstacoes = new JButton("Estações");
    private JButton btnVeiculos = new JButton("Veículos");
    private JButton btnUsuarios = new JButton("Usuários");
    private JButton btnViagens = new JButton("Viagens");
    private JButton btnExtrato = new JButton("Extrato");
    private JButton btnFaturamento = new JButton("Faturamento");
    private JLabel lblMensagem = new JLabel("Selecione uma funcionalidade.");

    public JanelaPrincipal(Plataforma plataforma, PlataformaArquivo arquivo) {
        super("GiroBlu | Painel de Operação"); // título exato exigido pelo enunciado
        this.plataforma = plataforma;
        this.arquivo = arquivo;

        JPanel pnlBotoes = new JPanel(new FlowLayout());
        pnlBotoes.add(btnEstacoes);
        pnlBotoes.add(btnVeiculos);
        pnlBotoes.add(btnUsuarios);
        pnlBotoes.add(btnViagens);
        pnlBotoes.add(btnExtrato);
        pnlBotoes.add(btnFaturamento);

        JPanel pnlRodape = new JPanel(new FlowLayout());
        pnlRodape.add(lblMensagem);

        setLayout(new BorderLayout());
        add(pnlBotoes, BorderLayout.CENTER);
        add(pnlRodape, BorderLayout.SOUTH);

        // Cada botão abre uma janela separada. As telas ainda não criadas ficam
        // desabilitadas; ao criar a tela, troque para true e registre o ouvinte.
        btnEstacoes.addActionListener(e -> new EstacaoUi(plataforma, arquivo).setVisible(true));
        btnVeiculos.setEnabled(false);
        btnUsuarios.addActionListener(e -> new UsuarioUi(plataforma, arquivo).setVisible(true));
        btnViagens.setEnabled(false);
        btnExtrato.setEnabled(false);
        btnFaturamento.setEnabled(false);

        // Quem decide quando fechar é o salvarESair, e não o botão X.
        // (as janelas secundárias usam DISPOSE_ON_CLOSE e só fecham a si mesmas)
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salvarESair();
            }
        });

        setSize(600, 140);
        setLocationRelativeTo(null);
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