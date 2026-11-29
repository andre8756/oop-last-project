package model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.StreamCorruptedException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlataformaArquivoTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("PAF-01 - rejeitar caminho nulo ou em branco")
    void PAF_01_rejeitarCaminhoNuloOuEmBranco() {
        assertThrows(IllegalArgumentException.class, () -> new PlataformaArquivo(null));
        assertThrows(IllegalArgumentException.class, () -> new PlataformaArquivo(" "));
    }

    @Test
    @DisplayName("PAF-02 - rejeitar plataforma nula ao salvar")
    void PAF_02_rejeitarPlataformaNulaAoSalvar() {
        PlataformaArquivo persistencia = new PlataformaArquivo(
                tempDir.resolve("plataforma.dat").toString());

        assertThrows(IllegalArgumentException.class, () -> persistencia.salvar(null));
    }

    @Test
    @DisplayName("PAF-03 - salvar e carregar plataforma completa")
    void PAF_03_salvarECarregarPlataformaCompleta() throws IOException, ClassNotFoundException {
        Path arquivo = tempDir.resolve("dados/plataforma.dat");
        PlataformaArquivo persistencia = new PlataformaArquivo(arquivo.toString());
        Plataforma plataforma = new Plataforma();
        plataforma.cadastrarPlano(new PlanoAvulso());
        Usuario usuario = new Usuario("12345678900", "Ana Silva", "ana@example.com",
                "11999999999", new PlanoAvulso());
        usuario.getCarteira().recarregar(10.00);
        assertTrue(plataforma.cadastrarUsuario(usuario));

        Estacao estacao = new Estacao("Central", 3, "12345678",
                "Rua A", "10", "Centro", "Cidade", "SC");
        BicicletaEletrica veiculo = new BicicletaEletrica("Eletrica urbana");
        veiculo.consumirBateria(20);
        assertTrue(plataforma.cadastrarVeiculo(veiculo, estacao));
        BicicletaMecanica veiculoEmViagem = new BicicletaMecanica("Urbana");
        assertTrue(plataforma.cadastrarVeiculo(veiculoEmViagem, estacao));
        assertTrue(plataforma.iniciarViagem(usuario, veiculoEmViagem, estacao));

        persistencia.salvar(plataforma);
        Plataforma carregada = persistencia.carregar();

        assertTrue(Files.exists(arquivo));
        assertEquals(1, carregada.getUsuarios().size());
        assertEquals("Ana Silva", carregada.getUsuarios().get(0).getNome());
        assertEquals(2, carregada.getVeiculos().size());
        assertEquals(80, ((BicicletaEletrica) carregada.getVeiculos().get(0)).getCargaBateria());
        assertEquals(1, carregada.getEstacoes().size());
        assertSame(carregada.getVeiculos().get(0), carregada.getEstacoes().get(0).getFrota().get(0));
        assertEquals(1, carregada.getViagens().size());
        assertTrue(carregada.getViagens().get(0).isEmAndamento());
        assertSame(carregada.getVeiculos().get(1), carregada.getViagens().get(0).getVeiculo());
    }

    @Test
    @DisplayName("PAF-04 - rejeitar carregamento de arquivo inexistente")
    void PAF_04_rejeitarArquivoInexistente() {
        PlataformaArquivo persistencia = new PlataformaArquivo(
                tempDir.resolve("inexistente.dat").toString());

        assertThrows(FileNotFoundException.class, persistencia::carregar);
    }

    @Test
    @DisplayName("PAF-05 - rejeitar objeto carregado que nao seja plataforma")
    void PAF_05_rejeitarObjetoQueNaoSejaPlataforma() throws IOException {
        Path arquivo = tempDir.resolve("objeto-invalido.dat");
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(arquivo))) {
            output.writeObject("Nao e uma plataforma");
        }
        PlataformaArquivo persistencia = new PlataformaArquivo(arquivo.toString());

        assertThrows(StreamCorruptedException.class, persistencia::carregar);
    }
}
