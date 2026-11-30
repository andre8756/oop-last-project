
package view;

import model.Eletrico;
import model.Enums.StatusVeiculo;
import model.Estacao;
import model.Plataforma;
import model.PlataformaArquivo;
import model.Usuario;
import model.Veiculo;
import model.Viagem;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.BorderFactory;
import javax.swing.ListSelectionModel;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.ResolverStyle;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;

public class ViagemUi extends JFrame {

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm")
                    .withResolverStyle(ResolverStyle.STRICT);

    private static final Locale BR = Locale.forLanguageTag("pt-BR");

    private Plataforma plataforma;
    private PlataformaArquivo arquivo;

    private ArrayList<Usuario> usuarios = new ArrayList<>();
    private ArrayList<Veiculo> veiculosDisponiveis = new ArrayList<>();
    private ArrayList<Viagem> viagens = new ArrayList<>();

    // Iniciar viagem
    private JComboBox<String> cmbUsuario = new JComboBox<>();
    private JComboBox<String> cmbPartida = new JComboBox<>();
    private JComboBox<String> cmbVeiculo = new JComboBox<>();
    private JTextField txtInicio = new JTextField(12);
    private JButton btnIniciar = new JButton("Iniciar viagem");

    // Encerrar viagem
    private JComboBox<String> cmbChegada = new JComboBox<>();
    private JTextField txtFim = new JTextField(12);
    private JButton btnEncerrar = new JButton("Encerrar viagem selecionada");

    private JLabel lblMensagem = new JLabel(" ");

    private JList<String> lstViagens = new JList<>();

    public ViagemUi(Plataforma plataforma, PlataformaArquivo arquivo) {

        super("Viagens");

        this.plataforma = plataforma;
        this.arquivo = arquivo;

        // Define larguras para evitar que nomes grandes
        // ocupem todo o espaço dos campos.
        cmbUsuario.setPreferredSize(new Dimension(220, 28));
        cmbPartida.setPreferredSize(new Dimension(220, 28));
        cmbVeiculo.setPreferredSize(new Dimension(220, 28));
        cmbChegada.setPreferredSize(new Dimension(220, 28));

        // Primeira linha: iniciar viagem
        JPanel pnlLinha1 = new JPanel(new GridLayout(1, 3, 12, 0));

        pnlLinha1.add(criarCampo("Usuário:", cmbUsuario));
        pnlLinha1.add(criarCampo("Estação de partida:", cmbPartida));
        pnlLinha1.add(criarCampo("Veículo:", cmbVeiculo));

        // Segunda linha: data/hora de início
        JPanel pnlLinha2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        pnlLinha2.add(new JLabel("Início (dd/mm/aaaa hh:mm):"));
        pnlLinha2.add(txtInicio);
        pnlLinha2.add(btnIniciar);

        // Terceira linha: encerrar viagem
        JPanel pnlLinha3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        pnlLinha3.add(new JLabel("Estação de chegada:"));
        pnlLinha3.add(cmbChegada);

        pnlLinha3.add(new JLabel("Fim (dd/mm/aaaa hh:mm):"));
        pnlLinha3.add(txtFim);
        pnlLinha3.add(btnEncerrar);

        // Formulário
        JPanel pnlFormulario = new JPanel(new GridLayout(3, 1, 5, 5));

        pnlFormulario.setBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        pnlFormulario.add(pnlLinha1);
        pnlFormulario.add(pnlLinha2);
        pnlFormulario.add(pnlLinha3);

        // Rodapé
        JPanel pnlRodape = new JPanel(new FlowLayout());
        pnlRodape.add(lblMensagem);

        // Lista de viagens
        lstViagens.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // O botão começa desabilitado.
        btnEncerrar.setEnabled(false);

        // Layout da janela
        setLayout(new BorderLayout());

        add(pnlFormulario, BorderLayout.NORTH);
        add(new JScrollPane(lstViagens), BorderLayout.CENTER);
        add(pnlRodape, BorderLayout.SOUTH);

        // Eventos
        btnIniciar.addActionListener(e -> iniciar());
        btnEncerrar.addActionListener(e -> encerrar());

        // Atualiza o botão conforme a viagem selecionada.
        lstViagens.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                atualizarEstadoBotaoEncerrar();
            }
        });

        // Trocar a estação de partida muda os veículos disponíveis
        cmbPartida.addActionListener(e -> atualizarVeiculos());

        // Exibe o nome completo do veículo ao passar o mouse.
        cmbVeiculo.addActionListener(e -> {
            Object selecionado = cmbVeiculo.getSelectedItem();

            cmbVeiculo.setToolTipText(
                    selecionado == null ? null : selecionado.toString()
            );
        });

        // Quando a janela volta a ficar ativa, atualiza os dados
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                atualizarTudo();
            }
        });

        txtInicio.setText(agora());
        txtFim.setText(agora());

        atualizarTudo();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1000, 450);
        setLocationRelativeTo(null);
    }

    // Cria um campo com o rótulo acima do componente.
    private JPanel criarCampo(String titulo, JComboBox<String> combo) {

        JPanel painel = new JPanel(new BorderLayout(0, 4));

        painel.add(new JLabel(titulo), BorderLayout.NORTH);
        painel.add(combo, BorderLayout.CENTER);

        return painel;
    }

    // =========================
    // INICIAR VIAGEM
    // =========================

    private void iniciar() {

        try {

            Usuario usuario = usuarioSelecionado();

            Estacao partida = estacaoDoCombo(cmbPartida);

            if (partida == null) {
                throw new IllegalStateException("Selecione a estação de partida.");
            }

            int indiceVeiculo = cmbVeiculo.getSelectedIndex();

            if (indiceVeiculo == -1) {
                throw new IllegalStateException("Não há veículo disponível nesta estação.");
            }

            Veiculo veiculo = veiculosDisponiveis.get(indiceVeiculo);

            LocalDateTime inicio = lerDataHora(txtInicio.getText(), "início");

            if (!plataforma.iniciarViagem(usuario, veiculo, partida, inicio)) {
                throw new IllegalStateException(motivoDaRecusa(usuario, veiculo));
            }

            arquivo.salvar(plataforma);

            atualizarTudo();

            txtInicio.setText(agora());

            lblMensagem.setText("Viagem iniciada com sucesso!");

            JOptionPane.showMessageDialog(
                    this,
                    "Viagem iniciada!\n\nUsuário: " + usuario.getNome()
                            + "\nVeículo: " + veiculo.getCodigo() + " - " + veiculo.getModelo()
                            + "\nPartida: " + partida.getNome()
                            + "\nInício: " + inicio.format(FORMATO)
            );

        } catch (IllegalArgumentException | IllegalStateException | IndexOutOfBoundsException ex) {

            mostrarErro(ex.getMessage());

        } catch (IOException ex) {

            mostrarErro("Erro ao salvar: " + ex.getMessage());
        }
    }

    private String motivoDaRecusa(Usuario usuario, Veiculo veiculo) {

        if (usuario.possuiViagemEmAndamento()) {
            return "O usuário já possui uma viagem em andamento.";
        }

        if (usuario.getCarteira().getSaldo() < 5) {
            return "Saldo insuficiente. É necessário pelo menos R$ 5,00 na carteira (saldo atual: "
                    + dinheiro(usuario.getCarteira().getSaldo()) + ").";
        }

        if (veiculo.getStatus() != StatusVeiculo.DISPONIVEL) {
            return "O veículo não está disponível (" + veiculo.getStatus().toString().replace('_', ' ') + ").";
        }

        if (veiculo instanceof Eletrico eletrico && eletrico.getCargaBateria() < 20) {
            return "Carga insuficiente: o veículo elétrico está com " + eletrico.getCargaBateria()
                    + "% e o mínimo para iniciar é 20%.";
        }

        return "Não foi possível iniciar a viagem.";
    }

    // =========================
    // ENCERRAR VIAGEM
    // =========================

    private void encerrar() {

        try {

            Viagem viagem = viagemSelecionada();

            if (viagem == null) {
                return;
            }

            if (!viagem.isEmAndamento()) {
                throw new IllegalStateException("Esta viagem já foi encerrada.");
            }

            Estacao chegada = estacaoDoCombo(cmbChegada);

            if (chegada == null) {
                throw new IllegalStateException("Selecione a estação de chegada.");
            }

            LocalDateTime fim = lerDataHora(txtFim.getText(), "término");

            Viagem encerrada = plataforma.encerrarViagem(viagem.getUsuario(), chegada, fim);

            arquivo.salvar(plataforma);

            int indice = lstViagens.getSelectedIndex();

            atualizarTudo();

            lstViagens.setSelectedIndex(indice);

            txtFim.setText(agora());

            lblMensagem.setText("Viagem encerrada com sucesso!");

            JOptionPane.showMessageDialog(
                    this,
                    "Viagem encerrada!\n\nDuração: " + encerrada.calcularDuracao() + " minutos"
                            + "\nValor cobrado: " + dinheiro(encerrada.getValorTotal())
                            + "\nSaldo da carteira: " + dinheiro(encerrada.getUsuario().getCarteira().getSaldo())
            );

        } catch (IllegalArgumentException | IllegalStateException | IndexOutOfBoundsException ex) {

            mostrarErro(ex.getMessage());

        } catch (IOException ex) {

            mostrarErro("Viagem encerrada em memória, mas houve erro ao salvar: " + ex.getMessage());
        }
    }

    // =========================
    // CONTROLE DO BOTÃO
    // =========================

    private void atualizarEstadoBotaoEncerrar() {

        int indice = lstViagens.getSelectedIndex();

        boolean podeEncerrar = indice >= 0
                && indice < viagens.size()
                && viagens.get(indice).isEmAndamento();

        btnEncerrar.setEnabled(podeEncerrar);
    }

    // =========================
    // MÉTODOS AUXILIARES
    // =========================

    private void mostrarErro(String mensagem) {

        lblMensagem.setText(mensagem);

        JOptionPane.showMessageDialog(
                this,
                mensagem,
                "Erro",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private LocalDateTime lerDataHora(String texto, String campo) {

        try {
            return LocalDateTime.parse(texto.trim(), FORMATO);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "Data/hora de " + campo + " inválida. Use o formato dd/mm/aaaa hh:mm (ex.: 29/11/2026 14:30).");
        }
    }

    private String agora() {
        return LocalDateTime.now().format(FORMATO);
    }

    private String dinheiro(double valor) {
        return String.format(BR, "R$ %.2f", valor);
    }

    private Usuario usuarioSelecionado() {

        int indice = cmbUsuario.getSelectedIndex();

        if (indice == -1) {
            throw new IllegalStateException("Cadastre e selecione um usuário ativo.");
        }

        return usuarios.get(indice);
    }

    private Viagem viagemSelecionada() {

        int indice = lstViagens.getSelectedIndex();

        if (indice == -1) {
            lblMensagem.setText("Selecione uma viagem em andamento na lista!");
            return null;
        }

        return viagens.get(indice);
    }

    private Estacao estacaoDoCombo(JComboBox<String> combo) {

        int indice = combo.getSelectedIndex();

        if (indice == -1) {
            return null;
        }

        return plataforma.getEstacoes().get(indice);
    }

    // =========================
    // ATUALIZAR LISTA / COMBOS
    // =========================

    private void atualizarTudo() {

        atualizarUsuarios();
        atualizarEstacoes();
        atualizarVeiculos();
        atualizarLista();
    }

    private void atualizarUsuarios() {

        Usuario selecionado = cmbUsuario.getSelectedIndex() == -1
                ? null : usuarios.get(cmbUsuario.getSelectedIndex());

        usuarios = new ArrayList<>();

        cmbUsuario.removeAllItems();

        // Só usuários com conta ativa podem iniciar viagem.
        for (Usuario usuario : plataforma.getUsuarios()) {

            if (!usuario.isContaAtiva()) {
                continue;
            }

            usuarios.add(usuario);

            cmbUsuario.addItem(usuario.getNome()
                    + " - " + usuario.getPlano().getNome()
                    + " - saldo: " + dinheiro(usuario.getCarteira().getSaldo()));
        }

        if (selecionado != null && usuarios.contains(selecionado)) {
            cmbUsuario.setSelectedIndex(usuarios.indexOf(selecionado));
        }
    }

    private void atualizarEstacoes() {

        int partida = cmbPartida.getSelectedIndex();
        int chegada = cmbChegada.getSelectedIndex();

        cmbPartida.removeAllItems();
        cmbChegada.removeAllItems();

        for (Estacao estacao : plataforma.getEstacoes()) {

            String texto = estacao.getCodigo()
                    + " - " + estacao.getNome()
                    + " (" + estacao.getQuantidadeVeiculos()
                    + "/" + estacao.getQuantidadeVagas() + ")"
                    + (estacao.possuiVagaDisponivel() ? "" : " - LOTADA");

            cmbPartida.addItem(texto);
            cmbChegada.addItem(texto);
        }

        if (partida >= 0 && partida < cmbPartida.getItemCount()) {
            cmbPartida.setSelectedIndex(partida);
        }

        if (chegada >= 0 && chegada < cmbChegada.getItemCount()) {
            cmbChegada.setSelectedIndex(chegada);
        }
    }

    private void atualizarVeiculos() {

        Veiculo selecionado = cmbVeiculo.getSelectedIndex() == -1
                || cmbVeiculo.getSelectedIndex() >= veiculosDisponiveis.size()
                ? null : veiculosDisponiveis.get(cmbVeiculo.getSelectedIndex());

        veiculosDisponiveis = new ArrayList<>();

        cmbVeiculo.removeAllItems();

        Estacao partida = estacaoDoCombo(cmbPartida);

        if (partida == null) {
            return;
        }

        for (Veiculo veiculo : partida.getVeiculosDisponiveis()) {

            veiculosDisponiveis.add(veiculo);

            cmbVeiculo.addItem(veiculo.getCodigo()
                    + " - " + veiculo.getTipo()
                    + " - " + veiculo.getModelo()
                    + " - carga: " + veiculo.getDescricaoBateria());
        }

        if (selecionado != null && veiculosDisponiveis.contains(selecionado)) {
            cmbVeiculo.setSelectedIndex(veiculosDisponiveis.indexOf(selecionado));
        }
    }

    private void atualizarLista() {

        int indice = lstViagens.getSelectedIndex();

        viagens = plataforma.getViagens();

        viagens.sort(Comparator.comparingInt(Viagem::getCodigo));

        String[] linhas = new String[viagens.size()];

        for (int i = 0; i < linhas.length; i++) {

            Viagem viagem = viagens.get(i);

            String situacao;

            if (viagem.isEmAndamento()) {
                situacao = "EM ANDAMENTO";
            } else {
                situacao = "fim: " + viagem.getDataFim().format(FORMATO)
                        + " - chegada: " + viagem.getEstacaoChegada().getNome()
                        + " - " + viagem.calcularDuracao() + " min"
                        + " - " + dinheiro(viagem.getValorTotal());
            }

            linhas[i] = "#" + viagem.getCodigo()
                    + " - " + viagem.getUsuario().getNome()
                    + " - " + viagem.getVeiculo().getTipo()
                    + " " + viagem.getVeiculo().getCodigo()
                    + " - partida: " + viagem.getEstacaoPartida().getNome()
                    + " - início: " + viagem.getDataInicio().format(FORMATO)
                    + " - " + situacao;
        }

        lstViagens.setListData(linhas);

        if (indice >= 0 && indice < linhas.length) {
            lstViagens.setSelectedIndex(indice);
        } else {
            lstViagens.clearSelection();
        }

        // Garante que o botão reflita a seleção atualizada.
        atualizarEstadoBotaoEncerrar();
    }
}
