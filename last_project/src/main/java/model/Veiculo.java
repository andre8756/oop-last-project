package model;

import model.Exceptions.VeiculoIndisponivelException;
import model.Enums.StatusVeiculo;
import model.Enums.TipoVeiculo;
import java.io.Serializable;

public abstract class Veiculo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int codigo;
    private static int contadorVeiculo = 0;
    private String modelo;
    private StatusVeiculo status;

    public Veiculo(String modelo) {
        setModelo(modelo);
        disponibilizarVeiculo();


        contadorVeiculo++;
        codigo = contadorVeiculo;
    }

    public abstract double taxaDesbloqueio();

    public abstract double valorMinuto();

    // Por padrao o veiculo aceita desconto
    public boolean aceitaDesconto(){
        return true;
    }

    // Nome do tipo do veiculo, mostrado nas consultas (cada subclasse informa o seu)
    public abstract String getTipo();

    public abstract TipoVeiculo getCategoria();

    public boolean possuiCargaMinimaParaViagem() {
        return true;
    }

    // Texto da carga para exibicao; veiculo mecanico nao tem bateria,
    // e os eletricos sobrescrevem (evita instanceof na tela)
    public String getDescricaoBateria() {
        return "-";
    }

    public void enviarManutencao(){
        if(status == StatusVeiculo.EM_USO){
            throw new VeiculoIndisponivelException(
                    "Um veículo em uso não pode ser enviado para manutenção.");
        }

        status = StatusVeiculo.EM_MANUTENCAO;
    }

    public void disponibilizarVeiculo(){
        status = StatusVeiculo.DISPONIVEL;
    }

    // Volta o veiculo para a operacao depois da manutencao
    public void retornarDaManutencao(){
        if(status != StatusVeiculo.EM_MANUTENCAO){
            throw new IllegalStateException("Apenas veículos em manutenção podem voltar à operação!");
        }

        status = StatusVeiculo.DISPONIVEL;
    }

    public void utilizarVeiculo(){
        if(status != StatusVeiculo.DISPONIVEL){
            throw new VeiculoIndisponivelException(
                    "Apenas veículos disponíveis podem ser utilizados.");
        }

        status = StatusVeiculo.EM_USO;
    }

    // Para veiculos mecanicos não faz nada,
    //serve para não preciser de instanceof
    public void consumirEnergia(long minutos) {
    }

    public int getCodigo() {
        return codigo;
    }

    public static int getContadorVeiculo() {
        return contadorVeiculo;
    }

    public static void atualizarContador(int codigo) {
        contadorVeiculo = Math.max(contadorVeiculo, codigo);
    }

    public String getModelo() {
        return modelo;
    }

    // Unica forma de trocar o modelo depois de criado, mantendo a validacao
    public void atualizarModelo(String modelo) {
        setModelo(modelo);
    }

    private void setModelo(String modelo) {
        if(modelo == null ||  modelo.isBlank()) {
            throw new IllegalArgumentException("o campo Modelo não pode estar vazio!");
        }

        this.modelo = modelo;

    }

    public StatusVeiculo getStatus(){
        return status;
    }

}
