import Enums.StatusVeiculo;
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

class VeiculoArquivoTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("VAR-01 - salvar e carregar lista vazia")
    void VAR_01_salvarECarregarListaVazia() throws IOException, ClassNotFoundException {
        Path arquivo = tempDir.resolve("veiculos-vazios.dat");
        VeiculoArquivo persistencia = new VeiculoArquivo(arquivo.toString());

        persistencia.salvar(new ArrayList<>());
        ArrayList<Veiculo> veiculos = persistencia.carregar();

        assertTrue(veiculos.isEmpty());
    }

    @Test
    @DisplayName("VAR-02 - salvar e carregar veiculo")
    void VAR_02_salvarECarregarVeiculo() throws IOException, ClassNotFoundException {
        Path arquivo = tempDir.resolve("veiculo.dat");
        VeiculoArquivo persistencia = new VeiculoArquivo(arquivo.toString());
        BicicletaEletrica veiculo = new BicicletaEletrica("Eletrica urbana");
        veiculo.consumirBateria(20);
        ArrayList<Veiculo> veiculos = new ArrayList<>();
        veiculos.add(veiculo);

        persistencia.salvar(veiculos);
        ArrayList<Veiculo> carregados = persistencia.carregar();

        assertEquals(1, carregados.size());
        assertTrue(carregados.get(0) instanceof BicicletaEletrica);
        BicicletaEletrica carregada = (BicicletaEletrica) carregados.get(0);
        assertEquals("Eletrica urbana", carregada.getModelo());
        assertEquals(StatusVeiculo.DISPONIVEL, carregada.getStatus());
        assertEquals(80, carregada.getCargaBateria());
    }

    @Test
    @DisplayName("VAR-03 - rejeitar lista nula")
    void VAR_03_rejeitarListaNula() {
        VeiculoArquivo persistencia = new VeiculoArquivo(
                tempDir.resolve("veiculos.dat").toString());

        assertThrows(IllegalArgumentException.class, () -> persistencia.salvar(null));
    }

    @Test
    @DisplayName("VAR-04 - rejeitar veiculo nulo na lista")
    void VAR_04_rejeitarVeiculoNuloNaLista() {
        VeiculoArquivo persistencia = new VeiculoArquivo(
                tempDir.resolve("veiculos.dat").toString());
        ArrayList<Veiculo> veiculos = new ArrayList<>();
        veiculos.add(null);

        assertThrows(IllegalArgumentException.class, () -> persistencia.salvar(veiculos));
    }

    @Test
    @DisplayName("VAR-05 - rejeitar carregamento de arquivo inexistente")
    void VAR_05_rejeitarArquivoInexistente() {
        VeiculoArquivo persistencia = new VeiculoArquivo(
                tempDir.resolve("inexistente.dat").toString());

        assertThrows(FileNotFoundException.class, persistencia::carregar);
    }

    @Test
    @DisplayName("VAR-06 - rejeitar quantidade negativa")
    void VAR_06_rejeitarQuantidadeNegativa() throws IOException {
        Path arquivo = tempDir.resolve("quantidade-negativa.dat");
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(arquivo))) {
            output.writeInt(-1);
        }
        VeiculoArquivo persistencia = new VeiculoArquivo(arquivo.toString());

        assertThrows(StreamCorruptedException.class, persistencia::carregar);
    }

    @Test
    @DisplayName("VAR-07 - rejeitar objeto que nao seja veiculo")
    void VAR_07_rejeitarObjetoQueNaoSejaVeiculo() throws IOException {
        Path arquivo = tempDir.resolve("objeto-invalido.dat");
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(arquivo))) {
            output.writeInt(1);
            output.writeObject("Nao e um veiculo");
        }
        VeiculoArquivo persistencia = new VeiculoArquivo(arquivo.toString());

        assertThrows(StreamCorruptedException.class, persistencia::carregar);
    }

    @Test
    @DisplayName("VAR-08 - preservar tipos e atualizar contador")
    void VAR_08_preservarTiposEAtualizarContador()
            throws IOException, ClassNotFoundException {
        Path arquivo = tempDir.resolve("veiculos.dat");
        VeiculoArquivo persistencia = new VeiculoArquivo(arquivo.toString());
        BicicletaMecanica mecanica = new BicicletaMecanica("Urbana");
        PatineteEletrico patinete = new PatineteEletrico("Eletrico urbano");
        int codigoMaior = patinete.getCodigo();
        ArrayList<Veiculo> veiculos = new ArrayList<>();
        veiculos.add(mecanica);
        veiculos.add(patinete);

        persistencia.salvar(veiculos);
        ArrayList<Veiculo> carregados = persistencia.carregar();

        assertEquals(2, carregados.size());
        assertTrue(carregados.get(0) instanceof BicicletaMecanica);
        assertTrue(carregados.get(1) instanceof PatineteEletrico);
        assertTrue(Veiculo.getContadorVeiculo() >= codigoMaior);
    }
}
