import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.StreamCorruptedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsuarioArquivoTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("UAR-01 - salvar e carregar lista vazia")
    void UAR_01_salvarECarregarListaVazia() throws IOException, ClassNotFoundException {
        Path arquivo = tempDir.resolve("usuarios-vazios.dat");
        UsuarioArquivo persistencia = new UsuarioArquivo(arquivo.toString());

        persistencia.salvar(new ArrayList<>());
        ArrayList<Usuario> usuarios = persistencia.carregar();

        assertTrue(usuarios.isEmpty());
    }

    @Test
    @DisplayName("UAR-02 - salvar e carregar usuario")
    void UAR_02_salvarECarregarUsuario() throws IOException, ClassNotFoundException {
        Path arquivo = tempDir.resolve("usuario.dat");
        UsuarioArquivo persistencia = new UsuarioArquivo(arquivo.toString());
        Usuario usuario = novoUsuario();
        ArrayList<Usuario> usuarios = new ArrayList<>();
        usuarios.add(usuario);

        persistencia.salvar(usuarios);
        ArrayList<Usuario> carregados = persistencia.carregar();

        assertEquals(1, carregados.size());
        assertEquals("12345678900", carregados.get(0).getCpf());
        assertEquals("Ana Silva", carregados.get(0).getNome());
        assertEquals("ana@example.com", carregados.get(0).getEmail());
        assertEquals("11999999999", carregados.get(0).getTelefone());
        assertNotNull(carregados.get(0).getPlano());
    }

    @Test
    @DisplayName("UAR-03 - rejeitar lista nula")
    void UAR_03_rejeitarListaNula() {
        UsuarioArquivo persistencia = new UsuarioArquivo(
                tempDir.resolve("usuarios.dat").toString());

        assertThrows(IllegalArgumentException.class, () -> persistencia.salvar(null));
    }

    @Test
    @DisplayName("UAR-04 - rejeitar usuario nulo na lista")
    void UAR_04_rejeitarUsuarioNuloNaLista() {
        UsuarioArquivo persistencia = new UsuarioArquivo(
                tempDir.resolve("usuarios.dat").toString());
        ArrayList<Usuario> usuarios = new ArrayList<>();
        usuarios.add(null);

        assertThrows(IllegalArgumentException.class, () -> persistencia.salvar(usuarios));
    }

    @Test
    @DisplayName("UAR-05 - rejeitar carregamento de arquivo inexistente")
    void UAR_05_rejeitarArquivoInexistente() {
        UsuarioArquivo persistencia = new UsuarioArquivo(
                tempDir.resolve("inexistente.dat").toString());

        assertThrows(FileNotFoundException.class, persistencia::carregar);
    }

    @Test
    @DisplayName("UAR-06 - rejeitar quantidade negativa")
    void UAR_06_rejeitarQuantidadeNegativa() throws IOException {
        Path arquivo = tempDir.resolve("quantidade-negativa.dat");
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(arquivo))) {
            output.writeInt(-1);
        }
        UsuarioArquivo persistencia = new UsuarioArquivo(arquivo.toString());

        assertThrows(StreamCorruptedException.class, persistencia::carregar);
    }

    @Test
    @DisplayName("UAR-07 - rejeitar objeto que nao seja usuario")
    void UAR_07_rejeitarObjetoQueNaoSejaUsuario() throws IOException {
        Path arquivo = tempDir.resolve("objeto-invalido.dat");
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(arquivo))) {
            output.writeInt(1);
            output.writeObject("Nao e um usuario");
        }
        UsuarioArquivo persistencia = new UsuarioArquivo(arquivo.toString());

        assertThrows(StreamCorruptedException.class, persistencia::carregar);
    }

    @Test
    @DisplayName("UAR-08 - preservar viagem e atualizar contador")
    void UAR_08_preservarViagemEAtualizarContador()
            throws IOException, ClassNotFoundException {
        Path arquivo = tempDir.resolve("usuario-com-viagem.dat");
        UsuarioArquivo persistencia = new UsuarioArquivo(arquivo.toString());
        Usuario usuario = novoUsuario();
        usuario.getCarteira().recarregar(10.00);
        Estacao partida = new Estacao("Central", 1, "12345678",
                "Rua A", "10", "Centro", "Cidade", "SC");
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        partida.estacionarVeiculo(veiculo);
        assertTrue(usuario.iniciarViagem(veiculo, partida));
        int codigoViagem = usuario.getViagens().get(0).getCodigo();
        ArrayList<Usuario> usuarios = new ArrayList<>();
        usuarios.add(usuario);

        persistencia.salvar(usuarios);
        ArrayList<Usuario> carregados = persistencia.carregar();

        assertEquals(1, carregados.size());
        assertEquals(1, carregados.get(0).getViagens().size());
        assertEquals(codigoViagem, carregados.get(0).getViagens().get(0).getCodigo());
        assertTrue(Viagem.getContadorViagem() >= codigoViagem);
    }

    private static Usuario novoUsuario() {
        return new Usuario("12345678900", "Ana Silva", "ana@example.com",
                "11999999999", new PlanoAvulso());
    }
}
