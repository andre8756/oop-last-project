package view;

import model.Plano;
import model.Plataforma;
import model.PlataformaArquivo;
import model.Usuario;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.ArrayList;

public class UsuarioUi extends JFrame {

    private Plataforma plataforma;
    private PlataformaArquivo arquivo;

    private Usuario usuarioEmEdicao;
    private int indiceEmEdicao = -1;

    private JTextField txtCpf = new JTextField(12);
    private JTextField txtNome = new JTextField(15);
    private JTextField txtEmail = new JTextField(15);
    private JTextField txtTelefone = new JTextField(12);
    private JComboBox<Plano> cmbPlano = new JComboBox<>();

    private JTextField txtValorRecarga = new JTextField(8);
    private JButton btnRecarregar = new JButton("Recarregar");

    private JButton btnCadastrar = new JButton("Cadastrar");
    private JButton btnEditar = new JButton("Editar");
    private JButton btnDesativar = new JButton("Desativar");
    private JButton btnReativar = new JButton("Reativar");
    private JButton btnSalvar = new JButton("Salvar");
    private JButton btnCancelar = new JButton("Cancelar");

    private JLabel lblMensagem = new JLabel(" ");

    private JList<String> lstUsuarios = new JList<>();

    public UsuarioUi(Plataforma plataforma, PlataformaArquivo arquivo) {

        super("Usuários");

        this.plataforma = plataforma;
        this.arquivo = arquivo;

        // Carrega os planos já cadastrados na plataforma (Avulso, Mensal, Universitário...)
        for (Plano plano : plataforma.getPlanos()) {
            cmbPlano.addItem(plano);
        }

        // Primeira linha do formulário
        JPanel pnlLinha1 = new JPanel(new FlowLayout());

        pnlLinha1.add(new JLabel("CPF:"));
        pnlLinha1.add(txtCpf);

        pnlLinha1.add(new JLabel("Nome:"));
        pnlLinha1.add(txtNome);

        // Segunda linha do formulário
        JPanel pnlLinha2 = new JPanel(new FlowLayout());

        pnlLinha2.add(new JLabel("E-mail:"));
        pnlLinha2.add(txtEmail);

        pnlLinha2.add(new JLabel("Telefone:"));
        pnlLinha2.add(txtTelefone);

        pnlLinha2.add(new JLabel("Plano:"));
        pnlLinha2.add(cmbPlano);

        // Terceira linha: recarga da carteira do usuário selecionado na lista
        JPanel pnlLinha3 = new JPanel(new FlowLayout());

        pnlLinha3.add(new JLabel("Valor da recarga (R$):"));
        pnlLinha3.add(txtValorRecarga);
        pnlLinha3.add(btnRecarregar);

        // Formulário
        JPanel pnlFormulario = new JPanel(new GridLayout(3, 1));

        pnlFormulario.add(pnlLinha1);
        pnlFormulario.add(pnlLinha2);
        pnlFormulario.add(pnlLinha3);

        // Rodapé
        JPanel pnlRodape = new JPanel(new FlowLayout());

        pnlRodape.add(btnCadastrar);
        pnlRodape.add(btnEditar);
        pnlRodape.add(btnDesativar);
        pnlRodape.add(btnReativar);
        pnlRodape.add(btnSalvar);
        pnlRodape.add(btnCancelar);
        pnlRodape.add(lblMensagem);

        // Layout da janela
        setLayout(new BorderLayout());

        add(pnlFormulario, BorderLayout.NORTH);
        add(new JScrollPane(lstUsuarios), BorderLayout.CENTER);
        add(pnlRodape, BorderLayout.SOUTH);

        // Eventos dos botões
        btnCadastrar.addActionListener(e -> cadastrar());
        btnEditar.addActionListener(e -> editar());
        btnDesativar.addActionListener(e -> desativar());
        btnReativar.addActionListener(e -> reativar());
        btnSalvar.addActionListener(e -> salvarAlteracoes());
        btnCancelar.addActionListener(e -> cancelarEdicao());
        btnRecarregar.addActionListener(e -> recarregar());

        // Troca de seleção na lista também deve atualizar quais botões ficam
        // habilitados (ex.: usuário inativo não pode receber recarga).
        lstUsuarios.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                atualizarBotoesSelecao();
            }
        });

        // Inicia no modo normal
        configurarModoEdicao(false);

        atualizarLista();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(850, 420);
        setLocationRelativeTo(null);
    }

    // =========================
    // CADASTRAR
    // =========================

    private void cadastrar() {

        try {

            Plano plano = (Plano) cmbPlano.getSelectedItem();

            if (plano == null) {
                throw new IllegalStateException(
                        "Cadastre ao menos um plano antes de cadastrar usuários."
                );
            }

            Usuario usuario = new Usuario(
                    txtCpf.getText().trim(),
                    txtNome.getText().trim(),
                    vazioParaNulo(txtEmail.getText()),
                    vazioParaNulo(txtTelefone.getText()),
                    plano
            );

            boolean cadastrou = plataforma.cadastrarUsuario(usuario);

            if (!cadastrou) {
                throw new IllegalStateException(
                        "Não foi possível cadastrar o usuário. Verifique o plano selecionado."
                );
            }

            atualizarLista();
            limparCampos();

            arquivo.salvar(plataforma);

            lblMensagem.setText("Usuário cadastrado com sucesso!");

            JOptionPane.showMessageDialog(
                    this,
                    "Usuário cadastrado com sucesso!"
            );

        } catch (IllegalArgumentException | IllegalStateException ex) {

            mostrarErro(ex.getMessage());

        } catch (IOException ex) {

            mostrarErro("Erro ao salvar: " + ex.getMessage());
        }
    }

    // Campo opcional em branco deve virar null (email/telefone são opcionais no model.Usuario)
    private String vazioParaNulo(String texto) {
        String valor = texto == null ? "" : texto.trim();
        return valor.isEmpty() ? null : valor;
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

        int indice = lstUsuarios.getSelectedIndex();

        if (indice == -1) {
            lblMensagem.setText("Selecione um usuário!");
            return;
        }

        // Guarda o índice e o próprio objeto selecionado.
        indiceEmEdicao = indice;

        usuarioEmEdicao = plataforma.getUsuarios().get(indice);

        // Preenche os campos com os dados atuais.
        carregarDadosSelecionados(usuarioEmEdicao);

        // Ativa o modo de edição.
        configurarModoEdicao(true);

        lblMensagem.setText("Editando usuário: " + usuarioEmEdicao.getNome());
    }

    // Preenche os campos do formulário. CPF e Plano não mudam na edição
    // (CPF é a identidade do usuário; troca de plano tem regra própria).
    private void carregarDadosSelecionados(Usuario usuario) {

        txtCpf.setText(usuario.getCpf());
        txtNome.setText(usuario.getNome());
        txtEmail.setText(usuario.getEmail() == null ? "" : usuario.getEmail());
        txtTelefone.setText(usuario.getTelefone() == null ? "" : usuario.getTelefone());
        cmbPlano.setSelectedItem(usuario.getPlano());
    }

    // =========================
    // SALVAR ALTERAÇÕES
    // =========================

    private void salvarAlteracoes() {

        if (usuarioEmEdicao == null) {
            lblMensagem.setText("Nenhum usuário está sendo editado!");
            return;
        }

        try {

            // Atualiza o próprio objeto da plataforma.
            usuarioEmEdicao.atualizarDados(
                    txtNome.getText().trim(),
                    vazioParaNulo(txtEmail.getText()),
                    vazioParaNulo(txtTelefone.getText())
            );

            // Salva os dados.
            arquivo.salvar(plataforma);

            int indice = indiceEmEdicao;

            atualizarLista();

            finalizarEdicao();

            // Mantém o usuário selecionado.
            lstUsuarios.setSelectedIndex(indice);

            lblMensagem.setText("Usuário atualizado com sucesso!");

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

        if (usuarioEmEdicao == null) {
            return;
        }

        finalizarEdicao();

        lblMensagem.setText("Edição cancelada!");
    }

    // Finaliza o processo de edição.
    private void finalizarEdicao() {

        usuarioEmEdicao = null;
        indiceEmEdicao = -1;

        limparCampos();

        configurarModoEdicao(false);
    }

    // =========================
    // DESATIVAR
    // =========================

    private void desativar() {

        int indice = lstUsuarios.getSelectedIndex();

        if (indice == -1) {
            lblMensagem.setText("Selecione um usuário!");
            return;
        }

        Usuario usuario = plataforma.getUsuarios().get(indice);

        int resposta = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente desativar o usuário "
                        + usuario.getNome() + "?",
                "Confirmar desativação",
                JOptionPane.YES_NO_OPTION
        );

        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (!plataforma.removerUsuario(usuario)) {
                lblMensagem.setText(
                        "Não foi possível desativar. Verifique se o usuário já está "
                                + "inativo ou possui viagem em andamento."
                );
                return;
            }

            arquivo.salvar(plataforma);

            atualizarLista();
            limparCampos();

            // Mantém o usuário selecionado para refletir o novo status imediatamente.
            if (indice < plataforma.getUsuarios().size()) {
                lstUsuarios.setSelectedIndex(indice);
            }

            lblMensagem.setText("Usuário desativado com sucesso!");

        } catch (IOException ex) {

            lblMensagem.setText(
                    "Usuário desativado em memória, mas houve erro ao salvar: "
                            + ex.getMessage()
            );
        }
    }

    // =========================
    // REATIVAR
    // =========================

    private void reativar() {

        int indice = lstUsuarios.getSelectedIndex();

        if (indice == -1) {
            lblMensagem.setText("Selecione um usuário!");
            return;
        }

        Usuario usuario = plataforma.getUsuarios().get(indice);

        try {

            plataforma.reativarUsuario(usuario);

            arquivo.salvar(plataforma);

            atualizarLista();

            // Mantém o usuário selecionado para refletir o novo status imediatamente.
            if (indice < plataforma.getUsuarios().size()) {
                lstUsuarios.setSelectedIndex(indice);
            }

            lblMensagem.setText("Usuário reativado com sucesso!");

        } catch (IllegalArgumentException | IllegalStateException ex) {

            lblMensagem.setText(ex.getMessage());

        } catch (IOException ex) {

            lblMensagem.setText(
                    "Usuário reativado em memória, mas houve erro ao salvar: "
                            + ex.getMessage()
            );
        }
    }

    // =========================
    // RECARREGAR CARTEIRA
    // =========================

    private void recarregar() {

        int indice = lstUsuarios.getSelectedIndex();

        if (indice == -1) {
            lblMensagem.setText("Selecione um usuário para recarregar!");
            return;
        }

        Usuario usuario = plataforma.getUsuarios().get(indice);

        try {

            String texto = txtValorRecarga.getText().trim().replace(",", ".");

            double valor = Double.parseDouble(texto);

            usuario.getCarteira().recarregar(valor);

            arquivo.salvar(plataforma);

            txtValorRecarga.setText("");

            atualizarLista();

            lstUsuarios.setSelectedIndex(indice);

            lblMensagem.setText("Recarga registrada com sucesso!");

        } catch (NumberFormatException ex) {

            mostrarErro("Informe um valor numérico para a recarga.");

        } catch (IllegalArgumentException ex) {

            mostrarErro(ex.getMessage());

        } catch (IOException ex) {

            mostrarErro("Erro ao salvar: " + ex.getMessage());
        }
    }

    // =========================
    // ATUALIZAR LISTA
    // =========================

    private void atualizarLista() {

        ArrayList<Usuario> usuarios = plataforma.getUsuarios();

        String[] linhas = new String[usuarios.size()];

        for (int i = 0; i < linhas.length; i++) {

            Usuario usuario = usuarios.get(i);

            linhas[i] = usuario.getCpf()
                    + " - " + usuario.getNome()
                    + " - Plano: " + usuario.getPlano().getNome()
                    + " - Saldo: R$ " + String.format("%.2f", usuario.getCarteira().getSaldo())
                    + " - " + (usuario.isContaAtiva() ? "Ativo" : "Inativo");
        }

        lstUsuarios.setListData(linhas);
    }

    // =========================
    // CONTROLE DOS BOTÕES
    // =========================

    private void configurarModoEdicao(boolean editando) {

        btnCadastrar.setEnabled(!editando);
        btnEditar.setEnabled(!editando);

        btnSalvar.setEnabled(editando);
        btnCancelar.setEnabled(editando);

        // CPF e plano são travados durante a edição (ver carregarDadosSelecionados).
        txtCpf.setEnabled(!editando);
        cmbPlano.setEnabled(!editando);

        lstUsuarios.setEnabled(!editando);

        if (editando) {
            // Enquanto edita, nenhuma dessas três ações faz sentido.
            btnDesativar.setEnabled(false);
            btnReativar.setEnabled(false);
            btnRecarregar.setEnabled(false);
        } else {
            // Fora do modo de edição, quem decide é o status do usuário selecionado.
            atualizarBotoesSelecao();
        }
    }

    // Habilita Desativar/Reativar/Recarregar de acordo com o usuário
    // selecionado na lista: nunca os dois primeiros juntos, e nunca recarga
    // para quem está inativo.
    private void atualizarBotoesSelecao() {

        int indice = lstUsuarios.getSelectedIndex();

        if (indice == -1 || indice >= plataforma.getUsuarios().size()) {
            btnDesativar.setEnabled(false);
            btnReativar.setEnabled(false);
            btnRecarregar.setEnabled(false);
            return;
        }

        Usuario usuario = plataforma.getUsuarios().get(indice);
        boolean ativo = usuario.isContaAtiva();

        btnDesativar.setEnabled(ativo);
        btnReativar.setEnabled(!ativo);
        btnRecarregar.setEnabled(ativo);
    }

    // =========================
    // LIMPAR CAMPOS
    // =========================

    private void limparCampos() {

        txtCpf.setText("");
        txtNome.setText("");
        txtEmail.setText("");
        txtTelefone.setText("");

        if (cmbPlano.getItemCount() > 0) {
            cmbPlano.setSelectedIndex(0);
        }
    }
}