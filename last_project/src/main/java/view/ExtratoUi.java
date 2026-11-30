package view;

import model.Plataforma;
import model.Usuario;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.Locale;

public class ExtratoUi extends JFrame {

    private final Plataforma plataforma;
    private final JComboBox<String> cmbUsuario = new JComboBox<>();
    private final JTextArea txtExtrato = new JTextArea();
    private final JLabel lblSaldo = new JLabel("Saldo atual: R$ 0,00");
    private ArrayList<Usuario> usuarios = new ArrayList<>();

    public ExtratoUi(Plataforma plataforma) {
        super("Extrato de usuário");
        this.plataforma = plataforma;

        JPanel pnlTopo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        pnlTopo.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        pnlTopo.add(new JLabel("Usuário:"));
        cmbUsuario.setPreferredSize(new java.awt.Dimension(300, 28));
        pnlTopo.add(cmbUsuario);
        pnlTopo.add(lblSaldo);

        txtExtrato.setEditable(false);
        txtExtrato.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        txtExtrato.setText("Selecione um usuário para consultar o extrato.");
        JScrollPane scrExtrato = new JScrollPane(txtExtrato);
        scrExtrato.setBorder(BorderFactory.createTitledBorder("Lançamentos em ordem cronológica"));

        JButton btnConsultar = new JButton("Atualizar extrato");
        btnConsultar.addActionListener(e -> consultar());
        JPanel pnlRodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlRodape.add(btnConsultar);

        setLayout(new BorderLayout(8, 8));
        add(pnlTopo, BorderLayout.NORTH);
        add(scrExtrato, BorderLayout.CENTER);
        add(pnlRodape, BorderLayout.SOUTH);

        cmbUsuario.addActionListener(e -> consultar());
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                atualizarUsuarios();
            }
        });
        atualizarUsuarios();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(820, 480);
        setLocationRelativeTo(null);
    }

    private void atualizarUsuarios() {
        Usuario selecionado = cmbUsuario.getSelectedIndex() < 0
                || cmbUsuario.getSelectedIndex() >= usuarios.size()
                ? null : usuarios.get(cmbUsuario.getSelectedIndex());
        usuarios = plataforma.getUsuarios();
        cmbUsuario.removeAllItems();
        for (Usuario usuario : usuarios) {
            cmbUsuario.addItem(usuario.getNome() + " - " + usuario.getCpf());
        }
        if (selecionado != null && usuarios.contains(selecionado)) {
            cmbUsuario.setSelectedIndex(usuarios.indexOf(selecionado));
        } else {
            consultar();
        }
    }

    private void consultar() {
        int indice = cmbUsuario.getSelectedIndex();
        if (indice < 0 || indice >= usuarios.size()) {
            lblSaldo.setText("Saldo atual: R$ 0,00");
            txtExtrato.setText("Nenhum usuário cadastrado.");
            return;
        }

        Usuario usuario = usuarios.get(indice);
        lblSaldo.setText(String.format(Locale.forLanguageTag("pt-BR"),
                "Saldo atual: R$ %.2f", usuario.getCarteira().getSaldo()));
        java.util.List<String> lancamentos = usuario.getCarteira().gerarExtrato();
        if (lancamentos.isEmpty()) {
            txtExtrato.setText("Este usuário ainda não possui lançamentos.");
        } else {
            txtExtrato.setText(String.join(System.lineSeparator(), lancamentos));
            txtExtrato.setCaretPosition(0);
        }
    }
}
