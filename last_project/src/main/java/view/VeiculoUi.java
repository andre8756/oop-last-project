package view;

import model.BicicletaEletrica;
import model.BicicletaMecanica;
import model.Estacao;
import model.PatineteEletrico;
import model.Plataforma;
import model.PlataformaArquivo;
import model.Veiculo;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.function.Function;

public class VeiculoUi extends JFrame {

    private Plataforma plataforma;
    private PlataformaArquivo arquivo;

    private Veiculo veiculoEmEdicao;
    private int indiceEmEdicao = -1;

    // Tipos que podem ser cadastrados. Para incluir um tipo novo, basta uma linha aqui.
    private final LinkedHashMap<String, Function<String, Veiculo>> tipos = new LinkedHashMap<>();

    private JComboBox<String> cmbTipo = new JComboBox<>();
    private JTextField txtModelo = new JTextField(14);
    private JComboBox<String> cmbEstacao = new JComboBox<>();

    private JButton btnCadastrar = new JButton("Cadastrar");
    private JButton btnEditar = new JButton("Editar");
    private JButton btnRemover = new JButton("Remover");
    private JButton btnSalvar = new JButton("Salvar");
    private JButton btnCancelar = new JButton("Cancelar");

    private JButton btnManutencao = new JButton("Enviar p/ manutenção");
    private JButton btnOperacao = new JButton("Voltar à operação");
    private JButton btnRecarregar = new JButton("Recarregar bateria");
    private JButton btnDisponiveis = new JButton("Disponíveis na estação");

    private JLabel lblMensagem = new JLabel(" ");

    private JList<String> lstVeiculos = new JList<>();

    public VeiculoUi(Plataforma plataforma, PlataformaArquivo arquivo) {

        super("Veículos");

        this.plataforma = plataforma;
        this.arquivo = arquivo;

        // Tipos disponíveis no cadastro
        tipos.put(BicicletaMecanica.TIPO, BicicletaMecanica::new);
        tipos.put(BicicletaEletrica.TIPO, BicicletaEletrica::new);
        tipos.put(PatineteEletrico.TIPO, PatineteEletrico::new);

        for (String tipo : tipos.keySet()) {
            cmbTipo.addItem(tipo);
        }

        // Formulário
        JPanel pnlFormulario = new JPanel(new FlowLayout());

        pnlFormulario.add(new JLabel("Tipo:"));
        pnlFormulario.add(cmbTipo);

        pnlFormulario.add(new JLabel("Modelo:"));
        pnlFormulario.add(txtModelo);

        pnlFormulario.add(new JLabel("Estação:"));
        pnlFormulario.add(cmbEstacao);

        // Botões de cadastro
        JPanel pnlCadastro = new JPanel(new FlowLayout());

        pnlCadastro.add(btnCadastrar);
        pnlCadastro.add(btnEditar);
        pnlCadastro.add(btnRemover);
        pnlCadastro.add(btnSalvar);
        pnlCadastro.add(btnCancelar);

        // Botões de operação
        JPanel pnlOperacoes = new JPanel(new FlowLayout());

        pnlOperacoes.add(btnManutencao);
        pnlOperacoes.add(btnOperacao);
        pnlOperacoes.add(btnRecarregar);
        pnlOperacoes.add(btnDisponiveis);

        // Mensagem
        JPanel pnlMensagem = new JPanel(new FlowLayout());
        pnlMensagem.add(lblMensagem);

        // Rodapé
        JPanel pnlRodape = new JPanel(new GridLayout(3, 1));

        pnlRodape.add(pnlCadastro);
        pnlRodape.add(pnlOperacoes);
        pnlRodape.add(pnlMensagem);

        // Layout da janela
        setLayout(new BorderLayout());

        add(pnlFormulario, BorderLayout.NORTH);
        add(new JScrollPane(lstVeiculos), BorderLayout.CENTER);
        add(pnlRodape, BorderLayout.SOUTH);

        // Eventos dos botões
        btnCadastrar.addActionListener(e -> cadastrar());
        btnEditar.addActionListener(e -> editar());
        btnRemover.addActionListener(e -> remover());
        btnSalvar.addActionListener(e -> salvarAlteracoes());
        btnCancelar.addActionListener(e -> cancelarEdicao());

        btnManutencao.addActionListener(e -> enviarManutencao());
        btnOperacao.addActionListener(e -> voltarOperacao());
        btnRecarregar.addActionListener(e -> recarregarBateria());
        btnDisponiveis.addActionListener(e -> consultarDisponiveis());

        // Quando a janela volta a ficar ativa, atualiza estações e veículos
        // (ex.: depois de cadastrar uma estação na outra tela).
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent e) {
                if (veiculoEmEdicao == null) {
                    atualizarEstacoes();
                    atualizarListaMantendoSelecao();
                }
            }
        });

        // Inicia no modo normal
        configurarModoEdicao(false);

        atualizarEstacoes();
        atualizarLista();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 450);
        setLocationRelativeTo(null);
    }

    // =========================
    // CADASTRAR
    // =========================

    private void cadastrar() {

        try {

            // Garante que o contador não esteja abaixo dos códigos existentes.
            for (Veiculo cadastrado : plataforma.getVeiculos()) {
                Veiculo.atualizarContador(cadastrado.getCodigo());
            }

            int indiceEstacao = cmbEstacao.getSelectedIndex();

            if (indiceEstacao == -1) {
                throw new IllegalStateException("Cadastre uma estação antes de cadastrar veículos.");
            }

            Estacao estacao = plataforma.getEstacoes().get(indiceEstacao);

            // A fábrica do tipo escolhido cria o veículo (sem if/instanceof).
            Veiculo veiculo = tipos.get((String) cmbTipo.getSelectedItem())
                    .apply(txtModelo.getText().trim());

            boolean cadastrou = plataforma.cadastrarVeiculo(veiculo, estacao);

            if (!cadastrou) {
                if (!estacao.possuiVagaDisponivel()) {
                    throw new IllegalStateException(
                            "A estação " + estacao.getNome() + " está lotada! Escolha outra estação."
                    );
                }

                throw new IllegalStateException(
                        "Cadastro rejeitado. Código duplicado: " + veiculo.getCodigo()
                );
            }

            arquivo.salvar(plataforma);

            atualizarEstacoes();
            atualizarLista();
            limparCampos();

            lblMensagem.setText("Veículo cadastrado com sucesso!");

            JOptionPane.showMessageDialog(
                    this,
                    "Veículo cadastrado com sucesso!"
            );

        } catch (IllegalArgumentException | IllegalStateException ex) {

            mostrarErro(ex.getMessage());

        } catch (IOException ex) {

            mostrarErro("Erro ao salvar: " + ex.getMessage());
        }
    }

    private void mostrarErro(String mensagem) {

        lblMensagem.setText(mensagem);

        JOptionPane.showMessageDialog(
                this,
                mensagem,
                "Erro",
                JOptionPane.ERROR_MESSAGE
        );
    }

    // =========================
    // EDITAR
    // =========================

    private void editar() {

        Veiculo veiculo = veiculoSelecionado();

        if (veiculo == null) {
            return;
        }

        // Guarda o índice e o próprio objeto selecionado.
        indiceEmEdicao = lstVeiculos.getSelectedIndex();

        veiculoEmEdicao = veiculo;

        // Preenche os campos com os dados atuais.
        carregarDadosSelecionados(veiculoEmEdicao);

        // Ativa o modo de edição.
        configurarModoEdicao(true);

        lblMensagem.setText(
                "Editando veículo: " + veiculoEmEdicao.getCodigo()
        );
    }

    // Preenche os campos do formulário.
    private void carregarDadosSelecionados(Veiculo veiculo) {

        cmbTipo.setSelectedItem(veiculo.getTipo());

        txtModelo.setText(veiculo.getModelo());

        Estacao estacao = plataforma.buscarEstacaoDoVeiculo(veiculo);

        cmbEstacao.setSelectedIndex(plataforma.getEstacoes().indexOf(estacao));
    }

    // =========================
    // SALVAR ALTERAÇÕES
    // =========================

    private void salvarAlteracoes() {

        if (veiculoEmEdicao == null) {
            lblMensagem.setText("Nenhum veículo está sendo editado!");
            return;
        }

        try {

            // Atualiza o próprio objeto da plataforma (só o modelo pode mudar).
            veiculoEmEdicao.atualizarModelo(txtModelo.getText().trim());

            // Salva os dados.
            arquivo.salvar(plataforma);

            int indice = indiceEmEdicao;

            finalizarEdicao();

            atualizarLista();

            // Mantém o veículo selecionado.
            lstVeiculos.setSelectedIndex(indice);

            lblMensagem.setText("Veículo atualizado com sucesso!");

        } catch (IllegalArgumentException ex) {

            mostrarErro(ex.getMessage());

        } catch (IOException ex) {

            mostrarErro("Erro ao salvar os dados: " + ex.getMessage());
        }
    }

    // =========================
    // CANCELAR EDIÇÃO
    // =========================

    private void cancelarEdicao() {

        if (veiculoEmEdicao == null) {
            return;
        }

        finalizarEdicao();

        lblMensagem.setText("Edição cancelada!");
    }

    // Finaliza o processo de edição.
    private void finalizarEdicao() {

        veiculoEmEdicao = null;
        indiceEmEdicao = -1;

        limparCampos();

        configurarModoEdicao(false);
    }

    // =========================
    // REMOVER
    // =========================

    private void remover() {

        Veiculo veiculo = veiculoSelecionado();

        if (veiculo == null) {
            return;
        }

        int resposta = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente remover o veículo "
                        + veiculo.getCodigo() + " (" + veiculo.getModelo() + ")?",
                "Confirmar remoção",
                JOptionPane.YES_NO_OPTION
        );

        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (!plataforma.removerVeiculo(veiculo)) {
                mostrarErro("Não foi possível remover. Veículos em uso não podem ser removidos.");
                return;
            }

            arquivo.salvar(plataforma);

            atualizarEstacoes();
            atualizarLista();
            limparCampos();

            lblMensagem.setText("Veículo removido com sucesso!");

        } catch (IOException ex) {

            mostrarErro("Veículo removido em memória, mas houve erro ao salvar: " + ex.getMessage());
        }
    }

    // =========================
    // OPERAÇÕES (manutenção, bateria, consulta)
    // =========================

    private void enviarManutencao() {

        Veiculo veiculo = veiculoSelecionado();

        if (veiculo == null) {
            return;
        }

        try {

            if (!plataforma.enviarVeiculoParaManutencao(veiculo)) {
                mostrarErro("O veículo já está em manutenção.");
                return;
            }

            arquivo.salvar(plataforma);

            atualizarListaMantendoSelecao();

            lblMensagem.setText("Veículo enviado para manutenção!");

        } catch (IllegalStateException | IllegalArgumentException ex) {

            mostrarErro(ex.getMessage());

        } catch (IOException ex) {

            mostrarErro("Erro ao salvar: " + ex.getMessage());
        }
    }

    private void voltarOperacao() {

        Veiculo veiculo = veiculoSelecionado();

        if (veiculo == null) {
            return;
        }

        try {

            if (!plataforma.devolverVeiculoParaOperacao(veiculo)) {
                mostrarErro("Não foi possível devolver o veículo à operação.");
                return;
            }

            arquivo.salvar(plataforma);

            atualizarListaMantendoSelecao();

            lblMensagem.setText("Veículo disponível novamente!");

        } catch (IllegalStateException | IllegalArgumentException ex) {

            mostrarErro(ex.getMessage());

        } catch (IOException ex) {

            mostrarErro("Erro ao salvar: " + ex.getMessage());
        }
    }

    private void recarregarBateria() {

        Veiculo veiculo = veiculoSelecionado();

        if (veiculo == null) {
            return;
        }

        try {

            if (!plataforma.recarregarVeiculo(veiculo)) {
                mostrarErro("Este veículo não possui bateria para recarregar.");
                return;
            }

            arquivo.salvar(plataforma);

            atualizarListaMantendoSelecao();

            lblMensagem.setText("Bateria recarregada para 100%!");

        } catch (IllegalStateException | IllegalArgumentException ex) {

            mostrarErro(ex.getMessage());

        } catch (IOException ex) {

            mostrarErro("Erro ao salvar: " + ex.getMessage());
        }
    }

    // Requisito 6: veículos disponíveis em uma estação, com tipo e carga.
    private void consultarDisponiveis() {

        int indiceEstacao = cmbEstacao.getSelectedIndex();

        if (indiceEstacao == -1) {
            lblMensagem.setText("Selecione uma estação!");
            return;
        }

        Estacao estacao = plataforma.getEstacoes().get(indiceEstacao);

        ArrayList<Veiculo> disponiveis = estacao.getVeiculosDisponiveis();

        StringBuilder texto = new StringBuilder();

        texto.append("Estação: ").append(estacao.getNome()).append("\n\n");

        if (disponiveis.isEmpty()) {
            texto.append("Nenhum veículo disponível nesta estação.");
        }

        for (Veiculo veiculo : disponiveis) {
            texto.append(veiculo.getCodigo())
                    .append(" - ").append(veiculo.getTipo())
                    .append(" - ").append(veiculo.getModelo())
                    .append(" - carga: ").append(veiculo.getDescricaoBateria())
                    .append("\n");
        }

        JTextArea area = new JTextArea(texto.toString(), 12, 40);
        area.setEditable(false);

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(450, 250));

        JOptionPane.showMessageDialog(
                this,
                scroll,
                "Veículos disponíveis",
                JOptionPane.PLAIN_MESSAGE
        );
    }

    // Retorna o veículo selecionado na lista (ou avisa que falta selecionar).
    private Veiculo veiculoSelecionado() {

        int indice = lstVeiculos.getSelectedIndex();

        if (indice == -1) {
            lblMensagem.setText("Selecione um veículo!");
            return null;
        }

        return plataforma.getVeiculos().get(indice);
    }

    // =========================
    // ATUALIZAR LISTA / COMBO
    // =========================

    private void atualizarLista() {

        ArrayList<Veiculo> veiculos = plataforma.getVeiculos();

        String[] linhas = new String[veiculos.size()];

        for (int i = 0; i < linhas.length; i++) {

            Veiculo veiculo = veiculos.get(i);

            Estacao estacao = plataforma.buscarEstacaoDoVeiculo(veiculo);

            String local = (estacao == null) ? "em viagem" : estacao.getNome();

            linhas[i] = veiculo.getCodigo()
                    + " - " + veiculo.getTipo()
                    + " - " + veiculo.getModelo()
                    + " - " + veiculo.getStatus().toString().replace('_', ' ')
                    + " - carga: " + veiculo.getDescricaoBateria()
                    + " - " + local;
        }

        lstVeiculos.setListData(linhas);
    }

    private void atualizarListaMantendoSelecao() {

        int indice = lstVeiculos.getSelectedIndex();

        atualizarLista();

        lstVeiculos.setSelectedIndex(indice);
    }

    private void atualizarEstacoes() {

        int selecionada = cmbEstacao.getSelectedIndex();

        cmbEstacao.removeAllItems();

        for (Estacao estacao : plataforma.getEstacoes()) {
            cmbEstacao.addItem(estacao.getCodigo()
                    + " - " + estacao.getNome()
                    + " (" + estacao.getQuantidadeVeiculos()
                    + "/" + estacao.getQuantidadeVagas() + ")");
        }

        if (selecionada >= 0 && selecionada < cmbEstacao.getItemCount()) {
            cmbEstacao.setSelectedIndex(selecionada);
        }
    }

    // =========================
    // CONTROLE DOS BOTÕES
    // =========================

    private void configurarModoEdicao(boolean editando) {

        btnCadastrar.setEnabled(!editando);
        btnEditar.setEnabled(!editando);
        btnRemover.setEnabled(!editando);

        btnManutencao.setEnabled(!editando);
        btnOperacao.setEnabled(!editando);
        btnRecarregar.setEnabled(!editando);
        btnDisponiveis.setEnabled(!editando);

        btnSalvar.setEnabled(editando);
        btnCancelar.setEnabled(editando);

        // Na edição só o modelo pode mudar.
        cmbTipo.setEnabled(!editando);
        cmbEstacao.setEnabled(!editando);

        lstVeiculos.setEnabled(!editando);
    }

    // =========================
    // LIMPAR CAMPOS
    // =========================

    private void limparCampos() {

        txtModelo.setText("");
    }
}
