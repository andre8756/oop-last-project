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

public class VeiculoArquivo {
    private String nomeArquivo;

    public VeiculoArquivo(String nomeArquivo) {
        this.nomeArquivo = nomeArquivo;
    }

    public void salvar(ArrayList<Veiculo> veiculos) throws IOException {
        if (veiculos == null) {
            throw new IllegalArgumentException("A lista de veículos não pode ser nula.");
        }
        for (Veiculo veiculo : veiculos) {
            if (veiculo == null) {
                throw new IllegalArgumentException("A lista não pode conter veículos nulos.");
            }
        }

        try (ObjectOutputStream output = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(nomeArquivo)))) {
            output.writeInt(veiculos.size());
            for (Veiculo veiculo : veiculos) {
                output.writeObject(veiculo);
            }
        }
    }

    public ArrayList<Veiculo> carregar() throws IOException, ClassNotFoundException {
        ArrayList<Veiculo> veiculos = new ArrayList<>();
        try (ObjectInputStream input = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(nomeArquivo)))) {
            int quantidade = input.readInt();
            if (quantidade < 0) {
                throw new StreamCorruptedException("Quantidade de veículos inválida no arquivo.");
            }

            for (int i = 0; i < quantidade; i++) {
                Object objeto = input.readObject();
                if (!(objeto instanceof Veiculo veiculo)) {
                    throw new StreamCorruptedException("O arquivo contém um objeto que não é um veículo.");
                }
                veiculos.add(veiculo);
            }
        }

        for (Veiculo veiculo : veiculos) {
            Veiculo.atualizarContador(veiculo.getCodigo());
        }
        return veiculos;
    }
}
