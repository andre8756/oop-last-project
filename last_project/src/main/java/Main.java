import model.PlanoAvulso;
import model.PlanoMensal;
import model.PlanoUniversitario;
import model.Plataforma;
import model.PlataformaArquivo;
import view.JanelaPrincipal;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class Main {

    // Exigido pelo enunciado: precisa estar na classe que contém o main
    public static final String CODIGO_HOMOLOGACAO = "GB-POO-26-0B7";

    // Pasta na raiz do projeto, exigida pelo enunciado
    private static final String ARQUIVO = "dados-gb26/plataforma.dat";

    public static void main(String[] args) {
        // Toda a interface Swing deve ser criada na thread de eventos
        SwingUtilities.invokeLater(() -> {
            PlataformaArquivo arquivo = new PlataformaArquivo(ARQUIVO);
            Plataforma plataforma = carregar(arquivo);
            new JanelaPrincipal(plataforma, arquivo).setVisible(true);
        });
    }

    // Carrega os dados automaticamente ao abrir o programa
    private static Plataforma carregar(PlataformaArquivo arquivo) {
        Path caminho = Path.of(ARQUIVO);

        // Primeira execução: ainda não existe arquivo
        if (!Files.exists(caminho)) {
            return novaPlataforma();
        }

        try {
            return arquivo.carregar();
        } catch (IOException | ClassNotFoundException ex) {
            // Guarda o arquivo problemático, senão o próximo salvamento o sobrescreveria
            Path copia = Path.of(ARQUIVO + ".corrompido");
            try {
                Files.move(caminho, copia, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ex2) {
                // se nem a cópia for possível, segue assim mesmo
            }

            JOptionPane.showMessageDialog(null,
                    "Não foi possível carregar os dados: " + ex.getMessage()
                            + "\nO arquivo foi guardado como " + copia + " e o sistema iniciará vazio.",
                    "Erro ao carregar", JOptionPane.ERROR_MESSAGE);
            return novaPlataforma();
        }
    }

    // Plataforma vazia, já com os três planos existentes hoje
    private static Plataforma novaPlataforma() {
        Plataforma plataforma = new Plataforma();
        plataforma.cadastrarPlano(new PlanoAvulso());
        plataforma.cadastrarPlano(new PlanoMensal());
        plataforma.cadastrarPlano(new PlanoUniversitario());
        return plataforma;
    }
}