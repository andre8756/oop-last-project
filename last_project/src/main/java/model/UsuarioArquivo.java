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

public class UsuarioArquivo {
    private String nomeArquivo;

    public UsuarioArquivo(String nomeArquivo) {
        this.nomeArquivo = nomeArquivo;
    }

    public void salvar(ArrayList<Usuario> usuarios) throws IOException {
        if (usuarios == null) {
            throw new IllegalArgumentException("A lista de usuários não pode ser nula.");
        }
        for (Usuario usuario : usuarios) {
            if (usuario == null) {
                throw new IllegalArgumentException("A lista não pode conter usuários nulos.");
            }
        }

        try (ObjectOutputStream output = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(nomeArquivo)))) {
            output.writeInt(usuarios.size());
            for (Usuario usuario : usuarios) {
                output.writeObject(usuario);
            }
        }
    }

    public ArrayList<Usuario> carregar() throws IOException, ClassNotFoundException {
        ArrayList<Usuario> usuarios = new ArrayList<>();
        try (ObjectInputStream input = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(nomeArquivo)))) {
            int quantidade = input.readInt();
            if (quantidade < 0) {
                throw new StreamCorruptedException("Quantidade de usuários inválida no arquivo.");
            }

            for (int i = 0; i < quantidade; i++) {
                Object objeto = input.readObject();
                if (!(objeto instanceof Usuario usuario)) {
                    throw new StreamCorruptedException("O arquivo contém um objeto que não é um usuário.");
                }
                usuarios.add(usuario);
            }
        }

        for (Usuario usuario : usuarios) {
            for (Viagem viagem : usuario.getViagens()) {
                Viagem.atualizarContador(viagem.getCodigo());
            }
        }
        return usuarios;
    }
}
