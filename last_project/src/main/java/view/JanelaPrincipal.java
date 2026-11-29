package view;

import model.Plataforma;
import model.PlataformaArquivo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

public class JanelaPrincipal extends JFrame {
    private JTextField txtNome = new JTextField(12);
    private JCheckBox chkMaiusculas = new JCheckBox("Maiúsculas");
    private JButton btnSaudar = new JButton("Saudar");
    private JLabel lblMensagem = new JLabel("...");



    public JanelaPrincipal(Plataforma plataforma, PlataformaArquivo arquivo) {
        super("Plataforma de Mobilidade");

        setLayout(new FlowLayout());
        add(txtNome); add(chkMaiusculas);
        add(btnSaudar); add(lblMensagem);
        btnSaudar.addActionListener(e -> saudar());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(330, 110);

    }

    private void saudar() {
        String msg = "Olá, " + txtNome.getText() + "!";
        if (chkMaiusculas.isSelected()) {
            msg = msg.toUpperCase();
        }
        lblMensagem.setText(msg);
    }
}