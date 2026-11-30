package model;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.StreamCorruptedException;
import java.nio.file.Files;
import java.nio.file.Path;

public class PlataformaArquivo {

    private final Path caminhoArquivo;

    public PlataformaArquivo(String nomeArquivo) {
        if (nomeArquivo == null || nomeArquivo.isBlank()) {
            throw new IllegalArgumentException("O nome do arquivo não pode ser vazio.");
        }

        this.caminhoArquivo = Path.of(nomeArquivo);
    }

    public void salvar(Plataforma plataforma) throws IOException {

        if (plataforma == null) {
            throw new IllegalArgumentException(
                    "A plataforma não pode ser nula."
            );
        }

        // Cria o diretório caso ainda não exista.
        Path diretorio = caminhoArquivo.getParent();

        if (diretorio != null) {
            Files.createDirectories(diretorio);
        }

        try (ObjectOutputStream output = new ObjectOutputStream(
                new BufferedOutputStream(
                        new FileOutputStream(caminhoArquivo.toFile())
                ))) {

            // Salva toda a plataforma e seus objetos relacionados
            output.writeObject(plataforma);
        }
    }

    public Plataforma carregar()
            throws IOException, ClassNotFoundException {

        try (ObjectInputStream input = new ObjectInputStream(
                new BufferedInputStream(
                        new FileInputStream(caminhoArquivo.toFile())
                ))) {

            Object objeto = input.readObject();

            if (!(objeto instanceof Plataforma plataforma)) {
                throw new StreamCorruptedException(
                        "O arquivo não contém uma model.Plataforma válida."
                );
            }

            atualizarContadores(plataforma);

            return plataforma;
        }
    }

    // Os contadores são static e não são persistidos
    // junto com os objetos.
    private void atualizarContadores(Plataforma plataforma) {

        for (Veiculo veiculo : plataforma.getVeiculos()) {
            Veiculo.atualizarContador(veiculo.getCodigo());
        }

        for (Estacao estacao : plataforma.getEstacoes()) {
            Estacao.atualizarContador(estacao.getCodigo());

            for (Veiculo veiculo : estacao.getFrota()) {
                Veiculo.atualizarContador(veiculo.getCodigo());
            }
        }

        for (Viagem viagem : plataforma.getViagens()) {

            Viagem.atualizarContador(viagem.getCodigo());

            Veiculo.atualizarContador(
                    viagem.getVeiculo().getCodigo()
            );

            Estacao.atualizarContador(
                    viagem.getEstacaoPartida().getCodigo()
            );

            if (viagem.getEstacaoChegada() != null) {
                Estacao.atualizarContador(
                        viagem.getEstacaoChegada().getCodigo()
                );
            }
        }
    }
}
