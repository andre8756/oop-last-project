package model;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.StreamCorruptedException;
import java.util.ArrayList;

public class EstacaoArquivo {
    private String nomeArquivo;

    public EstacaoArquivo(String nomeArquivo) {
        this.nomeArquivo = nomeArquivo;
    }

    public void salvar(ArrayList<Estacao> estacoes) throws IOException {
        if (estacoes == null) {
            throw new IllegalArgumentException("A lista de estações não pode ser nula.");
        }
        for (Estacao estacao : estacoes) {
            if (estacao == null) {
                throw new IllegalArgumentException("A lista não pode conter estações nulas.");
            }
        }

        try (ObjectOutputStream output = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(nomeArquivo)))) {
            output.writeInt(estacoes.size());
            for (Estacao estacao : estacoes) {
                output.writeObject(estacao);
            }
        }
    }

    public ArrayList<Estacao> carregar() throws IOException, ClassNotFoundException {
        ArrayList<Estacao> estacoes = new ArrayList<>();
        try (ObjectInputStream input = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(nomeArquivo)))) {
            int quantidade = input.readInt();
            if (quantidade < 0) {
                throw new StreamCorruptedException("Quantidade de estações inválida no arquivo.");
            }

            for (int i = 0; i < quantidade; i++) {
                Object objeto = input.readObject();
                if (!(objeto instanceof Estacao estacao)) {
                    throw new StreamCorruptedException("O arquivo contém um objeto que não é uma estação.");
                }
                estacoes.add(estacao);
            }
        }

        for (Estacao estacao : estacoes) {
            Estacao.atualizarContador(estacao.getCodigo());
        }
        return estacoes;
    }
}
