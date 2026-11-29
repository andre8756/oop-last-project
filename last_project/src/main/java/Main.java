import model.Plataforma;
import model.PlataformaArquivo;
import view.JanelaPrincipal;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    private static final String ARQUIVO = "dados/plataforma.dat";

    public static void main(String[] args) {
        // Toda a interface Swing deve ser criada na thread de eventos
        SwingUtilities.invokeLater(() -> {
            PlataformaArquivo arquivo = new PlataformaArquivo(ARQUIVO);
            Plataforma plataforma = carregar(arquivo);
            new JanelaPrincipal(plataforma, arquivo).setVisible(true);
        });
    }

    private static Plataforma carregar(PlataformaArquivo arquivo) {
        if (!Files.exists(Path.of(ARQUIVO))) {
            return new Plataforma();
        }
        try {
            return arquivo.carregar();
        } catch (IOException | ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                    "Não foi possível carregar os dados: " + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
            return new Plataforma();
        }
    }
}