
package view;

import model.Estacao;
import model.Plataforma;
import model.PlataformaArquivo;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import java.util.ArrayList;

public class EstacaoUi extends JFrame {

    private Plataforma plataforma;
    private PlataformaArquivo arquivo;

    private Estacao estacaoEmEdicao;
    private int indiceEmEdicao = -1;

    private JTextField txtNome = new JTextField(12);
    private JTextField txtVagas = new JTextField(4);
    private JTextField txtCep = new JTextField(8);
    private JTextField txtRua = new JTextField(12);
    private JTextField txtNumero = new JTextField(5);
    private JTextField txtBairro = new JTextField(10);
    private JTextField txtCidade = new JTextField(10);
    private JTextField txtEstado = new JTextField(2);

    private JButton btnCadastrar = new JButton("Cadastrar");
    private JButton btnEditar = new JButton("Editar");
    private JButton btnRemover = new JButton("Remover");
    private JButton btnSalvar = new JButton("Salvar");
    private JButton btnCancelar = new JButton("Cancelar");

    private JLabel lblMensagem = new JLabel(" ");

    private JList<String> lstEstacoes = new JList<>();

    public EstacaoUi(Plataforma plataforma, PlataformaArquivo arquivo) {

        super("Estações");

        this.plataforma = plataforma;
        this.arquivo = arquivo;

        // Primeira linha do formulário
        JPanel pnlLinha1 = new JPanel(new FlowLayout());

        pnlLinha1.add(new JLabel("Nome:"));
        pnlLinha1.add(txtNome);

        pnlLinha1.add(new JLabel("Vagas:"));
        pnlLinha1.add(txtVagas);

        pnlLinha1.add(new JLabel("CEP:"));
        pnlLinha1.add(txtCep);

        // Segunda linha do formulário
        JPanel pnlLinha2 = new JPanel(new FlowLayout());

        pnlLinha2.add(new JLabel("Rua:"));
        pnlLinha2.add(txtRua);

        pnlLinha2.add(new JLabel("Número:"));
        pnlLinha2.add(txtNumero);

        pnlLinha2.add(new JLabel("Bairro:"));
        pnlLinha2.add(txtBairro);

        pnlLinha2.add(new JLabel("Cidade:"));
        pnlLinha2.add(txtCidade);

        pnlLinha2.add(new JLabel("UF:"));
        pnlLinha2.add(txtEstado);

        // Formulário
        JPanel pnlFormulario = new JPanel(new BorderLayout());

        pnlFormulario.add(pnlLinha1, BorderLayout.NORTH);
        pnlFormulario.add(pnlLinha2, BorderLayout.CENTER);

        // Rodapé
        JPanel pnlRodape = new JPanel(new FlowLayout());

        pnlRodape.add(btnCadastrar);
        pnlRodape.add(btnEditar);
        pnlRodape.add(btnRemover);
        pnlRodape.add(btnSalvar);
        pnlRodape.add(btnCancelar);
        pnlRodape.add(lblMensagem);

        // Layout da janela
        setLayout(new BorderLayout());

        add(pnlFormulario, BorderLayout.NORTH);
        add(new JScrollPane(lstEstacoes), BorderLayout.CENTER);
        add(pnlRodape, BorderLayout.SOUTH);

        // Eventos dos botões
        btnCadastrar.addActionListener(e -> cadastrar());
        btnEditar.addActionListener(e -> editar());
        btnRemover.addActionListener(e -> remover());
        btnSalvar.addActionListener(e -> salvarAlteracoes());
        btnCancelar.addActionListener(e -> cancelarEdicao());

        // Inicia no modo normal
        configurarModoEdicao(false);

        atualizarLista();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(800, 400);
        setLocationRelativeTo(null);
    }

    // =========================
    // CADASTRAR
    // =========================


    private void cadastrar() {

        try {

            // Garante que o contador não esteja abaixo dos códigos existentes.
            for (Estacao cadastrada : plataforma.getEstacoes()) {
                Estacao.atualizarContador(cadastrada.getCodigo());
            }

            int vagas = Integer.parseInt(txtVagas.getText().trim());

            Estacao estacao = new Estacao(
                    txtNome.getText().trim(),
                    vagas,
                    txtCep.getText().trim(),
                    txtRua.getText().trim(),
                    txtNumero.getText().trim(),
                    txtBairro.getText().trim(),
                    txtCidade.getText().trim(),
                    txtEstado.getText().trim()
            );

            System.out.println("Tentando cadastrar estação:");
            System.out.println("Código gerado: " + estacao.getCodigo());
            System.out.println("Contador atual: " + Estacao.getContadorEstacao());

            boolean cadastrou = plataforma.cadastrarEstacao(estacao);

            if (!cadastrou) {
                throw new IllegalStateException(
                        "Cadastro rejeitado. Código duplicado: "
                                + estacao.getCodigo()
                );
            }

            atualizarLista();
            limparCampos();

            arquivo.salvar(plataforma);

            lblMensagem.setText("Estação cadastrada com sucesso!");

            JOptionPane.showMessageDialog(
                    this,
                    "Estação cadastrada com sucesso!"
            );

        } catch (NumberFormatException ex) {

            mostrarErro("Vagas deve ser um número inteiro.");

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

        int indice = lstEstacoes.getSelectedIndex();

        if (indice == -1) {
            lblMensagem.setText("Selecione uma estação!");
            return;
        }

        // Guarda o índice e o próprio objeto selecionado.
        indiceEmEdicao = indice;

        estacaoEmEdicao = plataforma.getEstacoes().get(indice);

        // Preenche os campos com os dados atuais.
        carregarDadosSelecionados(estacaoEmEdicao);

        // Ativa o modo de edição.
        configurarModoEdicao(true);

        lblMensagem.setText(
                "Editando estação: " + estacaoEmEdicao.getNome()
        );
    }

    // Preenche os campos do formulário.
    private void carregarDadosSelecionados(Estacao estacao) {

        txtNome.setText(estacao.getNome());

        txtVagas.setText(
                String.valueOf(estacao.getQuantidadeVagas())
        );

        txtCep.setText(estacao.getCep());
        txtRua.setText(estacao.getRua());
        txtNumero.setText(estacao.getNumero());
        txtBairro.setText(estacao.getBairro());
        txtCidade.setText(estacao.getCidade());
        txtEstado.setText(estacao.getEstado());
    }

    // =========================
    // SALVAR ALTERAÇÕES
    // =========================

    private void salvarAlteracoes() {

        if (estacaoEmEdicao == null) {
            lblMensagem.setText("Nenhuma estação está sendo editada!");
            return;
        }

        try {

            int vagas = Integer.parseInt(txtVagas.getText().trim());

            // Atualiza o próprio objeto da plataforma.
            estacaoEmEdicao.atualizarDados(
                    txtNome.getText().trim(),
                    vagas,
                    txtCep.getText().trim(),
                    txtRua.getText().trim(),
                    txtNumero.getText().trim(),
                    txtBairro.getText().trim(),
                    txtCidade.getText().trim(),
                    txtEstado.getText().trim()
            );

            // Salva os dados.
            arquivo.salvar(plataforma);

            int indice = indiceEmEdicao;

            atualizarLista();

            finalizarEdicao();

            // Mantém a estação selecionada.
            lstEstacoes.setSelectedIndex(indice);

            lblMensagem.setText("Estação atualizada com sucesso!");

        } catch (NumberFormatException ex) {

            lblMensagem.setText("Vagas deve ser um número inteiro.");

        } catch (IllegalArgumentException ex) {

            lblMensagem.setText(ex.getMessage());

        } catch (IOException ex) {

            lblMensagem.setText(
                    "Erro ao salvar os dados: " + ex.getMessage()
            );
        }
    }

    // =========================
    // CANCELAR EDIÇÃO
    // =========================

    private void cancelarEdicao() {

        if (estacaoEmEdicao == null) {
            return;
        }

        finalizarEdicao();

        lblMensagem.setText("Edição cancelada!");
    }

    // Finaliza o processo de edição.
    private void finalizarEdicao() {

        estacaoEmEdicao = null;
        indiceEmEdicao = -1;

        limparCampos();

        configurarModoEdicao(false);
    }

    // =========================
    // REMOVER
    // =========================

    private void remover() {

        int indice = lstEstacoes.getSelectedIndex();

        if (indice == -1) {
            lblMensagem.setText("Selecione uma estação!");
            return;
        }

        Estacao estacao = plataforma.getEstacoes().get(indice);

        int resposta = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente remover a estação "
                        + estacao.getNome() + "?",
                "Confirmar remoção",
                JOptionPane.YES_NO_OPTION
        );

        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (!plataforma.removerEstacao(estacao)) {
                lblMensagem.setText(
                        "Não foi possível remover. Verifique se existem veículos na estação."
                );
                return;
            }

            arquivo.salvar(plataforma);

            atualizarLista();
            limparCampos();

            lblMensagem.setText("Estação removida com sucesso!");

        } catch (IOException ex) {

            lblMensagem.setText(
                    "Estação removida em memória, mas houve erro ao salvar: "
                            + ex.getMessage()
            );
        }
    }

    // =========================
    // ATUALIZAR LISTA
    // =========================

    private void atualizarLista() {

        ArrayList<Estacao> estacoes = plataforma.getEstacoes();

        String[] linhas = new String[estacoes.size()];

        for (int i = 0; i < linhas.length; i++) {

            Estacao estacao = estacoes.get(i);

            linhas[i] = estacao.getCodigo()
                    + " - " + estacao.getNome()
                    + " (" + estacao.getQuantidadeVeiculos()
                    + "/" + estacao.getQuantidadeVagas()
                    + " vagas ocupadas) - "
                    + estacao.getEndereco();
        }

        lstEstacoes.setListData(linhas);
    }

    // =========================
    // CONTROLE DOS BOTÕES
    // =========================

    private void configurarModoEdicao(boolean editando) {

        btnCadastrar.setEnabled(!editando);
        btnEditar.setEnabled(!editando);
        btnRemover.setEnabled(!editando);

        btnSalvar.setEnabled(editando);
        btnCancelar.setEnabled(editando);

        lstEstacoes.setEnabled(!editando);
    }

    // =========================
    // LIMPAR CAMPOS
    // =========================

    private void limparCampos() {

        txtNome.setText("");
        txtVagas.setText("");
        txtCep.setText("");
        txtRua.setText("");
        txtNumero.setText("");
        txtBairro.setText("");
        txtCidade.setText("");
        txtEstado.setText("");
    }
}
