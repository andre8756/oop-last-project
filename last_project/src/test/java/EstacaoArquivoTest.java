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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EstacaoArquivoTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("EAR-01 - salvar e carregar lista vazia")
    void EAR_01_salvarECarregarListaVazia() throws IOException, ClassNotFoundException {
        Path arquivo = tempDir.resolve("estacoes-vazias.dat");
        EstacaoArquivo persistencia = new EstacaoArquivo(arquivo.toString());

        persistencia.salvar(new ArrayList<>());
        ArrayList<Estacao> estacoes = persistencia.carregar();

        assertTrue(estacoes.isEmpty());
    }

    @Test
    @DisplayName("EAR-02 - salvar e carregar estacao")
    void EAR_02_salvarECarregarEstacao() throws IOException, ClassNotFoundException {
        Path arquivo = tempDir.resolve("estacao.dat");
        EstacaoArquivo persistencia = new EstacaoArquivo(arquivo.toString());
        Estacao estacao = novaEstacao();
        ArrayList<Estacao> estacoes = new ArrayList<>();
        estacoes.add(estacao);

        persistencia.salvar(estacoes);
        ArrayList<Estacao> carregadas = persistencia.carregar();

        assertEquals(1, carregadas.size());
        assertEquals("Central", carregadas.get(0).getNome());
        assertEquals(12345678, Integer.parseInt(carregadas.get(0).getCep()));
        assertEquals("Rua A, 10 - Centro, Cidade/SC - CEP 12345-678",
                carregadas.get(0).getEndereco());
    }

    @Test
    @DisplayName("EAR-03 - rejeitar lista nula")
    void EAR_03_rejeitarListaNula() {
        EstacaoArquivo persistencia = new EstacaoArquivo(
                tempDir.resolve("estacoes.dat").toString());

        assertThrows(IllegalArgumentException.class, () -> persistencia.salvar(null));
    }

    @Test
    @DisplayName("EAR-04 - rejeitar estacao nula na lista")
    void EAR_04_rejeitarEstacaoNulaNaLista() {
        EstacaoArquivo persistencia = new EstacaoArquivo(
                tempDir.resolve("estacoes.dat").toString());
        ArrayList<Estacao> estacoes = new ArrayList<>();
        estacoes.add(null);

        assertThrows(IllegalArgumentException.class, () -> persistencia.salvar(estacoes));
    }

    @Test
    @DisplayName("EAR-05 - rejeitar carregamento de arquivo inexistente")
    void EAR_05_rejeitarArquivoInexistente() {
        EstacaoArquivo persistencia = new EstacaoArquivo(
                tempDir.resolve("inexistente.dat").toString());

        assertThrows(FileNotFoundException.class, persistencia::carregar);
    }

    @Test
    @DisplayName("EAR-06 - rejeitar quantidade negativa")
    void EAR_06_rejeitarQuantidadeNegativa() throws IOException {
        Path arquivo = tempDir.resolve("quantidade-negativa.dat");
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(arquivo))) {
            output.writeInt(-1);
        }
        EstacaoArquivo persistencia = new EstacaoArquivo(arquivo.toString());

        assertThrows(StreamCorruptedException.class, persistencia::carregar);
    }

    @Test
    @DisplayName("EAR-07 - rejeitar objeto que nao seja estacao")
    void EAR_07_rejeitarObjetoQueNaoSejaEstacao() throws IOException {
        Path arquivo = tempDir.resolve("objeto-invalido.dat");
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(arquivo))) {
            output.writeInt(1);
            output.writeObject("Nao e uma estacao");
        }
        EstacaoArquivo persistencia = new EstacaoArquivo(arquivo.toString());

        assertThrows(StreamCorruptedException.class, persistencia::carregar);
    }

    @Test
    @DisplayName("EAR-08 - preservar frota e atualizar contador")
    void EAR_08_preservarFrotaEAtualizarContador()
            throws IOException, ClassNotFoundException {
        Path arquivo = tempDir.resolve("estacao-com-frota.dat");
        EstacaoArquivo persistencia = new EstacaoArquivo(arquivo.toString());
        Estacao estacao = novaEstacao();
        BicicletaMecanica veiculo = new BicicletaMecanica("Urbana");
        estacao.estacionarVeiculo(veiculo);
        int codigoEstacao = estacao.getCodigo();
        ArrayList<Estacao> estacoes = new ArrayList<>();
        estacoes.add(estacao);

        persistencia.salvar(estacoes);
        ArrayList<Estacao> carregadas = persistencia.carregar();

        assertEquals(1, carregadas.size());
        assertEquals(1, carregadas.get(0).getQuantidadeVeiculos());
        assertEquals(veiculo.getCodigo(),
                carregadas.get(0).getFrota().get(0).getCodigo());
        assertTrue(Estacao.getContadorEstacao() >= codigoEstacao);
    }

    private static Estacao novaEstacao() {
        return new Estacao("Central", 2, "12345678",
                "Rua A", "10", "Centro", "Cidade", "SC");
    }
}
