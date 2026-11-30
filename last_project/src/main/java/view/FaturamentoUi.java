package view;

import model.Plataforma;
import model.RelatorioFaturamento;
import model.ResumoFaturamento;
import model.Enums.TipoVeiculo;
import model.Exceptions.RegraNegocioException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

public class FaturamentoUi extends JFrame {

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    private final Plataforma plataforma;
    private final JTextField txtDataInicial = new JTextField(10);
    private final JTextField txtDataFinal = new JTextField(10);
    private final JTextArea txtResultado = new JTextArea();

    public FaturamentoUi(Plataforma plataforma) {
        super("Faturamento por período");
        this.plataforma = plataforma;

        LocalDate hoje = LocalDate.now();
        txtDataInicial.setText(hoje.withDayOfMonth(1).format(FORMATO_DATA));
        txtDataFinal.setText(hoje.format(FORMATO_DATA));

        JPanel pnlFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        pnlFiltro.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        pnlFiltro.add(new JLabel("Data inicial (dd/mm/aaaa):"));
        pnlFiltro.add(txtDataInicial);
        pnlFiltro.add(new JLabel("Data final (dd/mm/aaaa):"));
        pnlFiltro.add(txtDataFinal);
        JButton btnConsultar = new JButton("Consultar");
        pnlFiltro.add(btnConsultar);
        btnConsultar.addActionListener(e -> consultar());

        txtResultado.setEditable(false);
        txtResultado.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        JScrollPane scrResultado = new JScrollPane(txtResultado);
        scrResultado.setBorder(BorderFactory.createTitledBorder("Resumo"));

        setLayout(new BorderLayout(8, 8));
        add(pnlFiltro, BorderLayout.NORTH);
        add(scrResultado, BorderLayout.CENTER);

        consultar();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(620, 400);
        setLocationRelativeTo(null);
    }

    private void consultar() {
        try {
            LocalDate dataInicial = LocalDate.parse(txtDataInicial.getText().trim(), FORMATO_DATA);
            LocalDate dataFinal = LocalDate.parse(txtDataFinal.getText().trim(), FORMATO_DATA);
            RelatorioFaturamento relatorio =
                    plataforma.consultarFaturamento(dataInicial, dataFinal);
            txtResultado.setText(formatarRelatorio(relatorio, dataInicial, dataFinal));
            txtResultado.setCaretPosition(0);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "Informe as datas no formato dd/mm/aaaa.",
                    "Data inválida", JOptionPane.ERROR_MESSAGE);
        } catch (RegraNegocioException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Não foi possível consultar o faturamento", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String formatarRelatorio(RelatorioFaturamento relatorio,
                                     LocalDate dataInicial, LocalDate dataFinal) {
        StringBuilder texto = new StringBuilder()
                .append("Período: ").append(dataInicial.format(FORMATO_DATA))
                .append(" a ").append(dataFinal.format(FORMATO_DATA)).append("\n\n");
        for (TipoVeiculo tipo : TipoVeiculo.values()) {
            ResumoFaturamento resumo = relatorio.getResumoPorTipo().get(tipo);
            texto.append(nomeTipo(tipo)).append("\n")
                    .append("  Viagens encerradas: ").append(resumo.getQuantidadeViagens()).append("\n")
                    .append("  Valor arrecadado: ")
                    .append(dinheiro(resumo.getValorArrecadado().doubleValue())).append("\n\n");
        }
        texto.append("TOTAL GERAL\n")
                .append("  Viagens encerradas: ").append(relatorio.getQuantidadeTotal()).append("\n")
                .append("  Valor arrecadado: ")
                .append(dinheiro(relatorio.getValorTotal().doubleValue()));
        return texto.toString();
    }

    private String nomeTipo(TipoVeiculo tipo) {
        return switch (tipo) {
            case BICICLETA_MECANICA -> "Bicicleta mecânica";
            case BICICLETA_ELETRICA -> "Bicicleta elétrica";
            case PATINETE_ELETRICO -> "Patinete elétrico";
        };
    }

    private String dinheiro(double valor) {
        return String.format(Locale.forLanguageTag("pt-BR"), "R$ %.2f", valor);
    }
}
