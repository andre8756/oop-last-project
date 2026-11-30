package model;

import model.Exceptions.ContaInativaException;
import model.Exceptions.EstacaoSemVagasException;
import model.Exceptions.SaldoInsuficienteException;
import model.Exceptions.VeiculoIndisponivelException;
import model.Exceptions.ViagemNaoEstaEmAndamentoException;
import model.Enums.StatusVeiculo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

public class Viagem implements Serializable {
    private static final long serialVersionUID = 1L;


    private final int codigo;
    private static int contadorViagem = 0;
    private final LocalDateTime dataInicio;
    private LocalDateTime dataFim;

    private final Usuario usuario;
    private final Veiculo veiculo;

    private final Estacao estacaoPartida;
    private Estacao estacaoChegada;

    private double valorTotal;


    Viagem(Usuario usuario, Veiculo veiculo, Estacao estacaoPartida){
        this(usuario, veiculo, estacaoPartida, LocalDateTime.now());
    }

    // Construtor com a data/hora de início informada pelo usuário
    Viagem(Usuario usuario, Veiculo veiculo, Estacao estacaoPartida, LocalDateTime dataInicio){

        if(dataInicio == null){
            throw new IllegalArgumentException("A data e a hora de início devem ser informadas.");
        }

        if (usuario == null) {
            throw new IllegalArgumentException("Usuário não pode ser nulo.");
        }
        if (!usuario.isContaAtiva()) {
            throw new ContaInativaException(
                    "Não é possível iniciar uma viagem com a conta inativa.");
        }

        if(veiculo == null){
            throw new IllegalArgumentException("model.Veiculo não pode ser null para inicar uma viagem.");
        }

        if(estacaoPartida == null){
            throw new IllegalArgumentException("Estação de partida não pode ser null para inicar uma viagem.");
        }

        if (!estacaoPartida.possuiVeiculo(veiculo.getCodigo())) {
            throw new VeiculoIndisponivelException(
                    "O veículo não está disponível na estação de partida.");
        }

        if (veiculo.getStatus() != StatusVeiculo.DISPONIVEL) {
            throw new VeiculoIndisponivelException(
                    "O veículo não está disponível para iniciar uma viagem.");
        }

        if(usuario.getCarteira().getSaldo() < 5){
            throw new SaldoInsuficienteException(
                    "É necessário ter pelo menos R$ 5,00 de saldo para iniciar uma viagem.");
        }

        if (!veiculo.possuiCargaMinimaParaViagem()) {
            throw new VeiculoIndisponivelException(
                    "O veículo elétrico não possui a carga mínima para iniciar uma viagem.");
        }

        estacaoPartida.removerVeiculo(veiculo);

        this.usuario = usuario;
        this.veiculo = veiculo;
        this.estacaoPartida = estacaoPartida;
        this.dataInicio = dataInicio;

        contadorViagem++;
        codigo = contadorViagem;

    }

    // Encerra com a data/hora atual (comportamento original)
    public boolean encerrarViagem(Estacao estacaoChegada){
        return finalizarViagem(estacaoChegada, LocalDateTime.now(), false);
    }

    // Encerra com a data/hora informada: precisa ser posterior ao início
    public boolean encerrarViagem(Estacao estacaoChegada, LocalDateTime dataFim){

        if(dataFim == null){
            throw new IllegalArgumentException("A data e a hora de término devem ser informadas.");
        }

        return finalizarViagem(estacaoChegada, dataFim, true);
    }

    private boolean finalizarViagem(Estacao estacaoChegada, LocalDateTime dataFim, boolean exigirPosterior){

        if(!isEmAndamento()){
            throw new ViagemNaoEstaEmAndamentoException(
                    "A viagem já foi encerrada e não pode ser encerrada novamente.");
        }

        if(estacaoChegada == null){
            throw new IllegalArgumentException("model.Estacao de chegada não pode ser null para encerrar uma viagem.");
        }

        // esse vai verificar se tem vaga na estacaoChegada
        if(!estacaoChegada.possuiVagaDisponivel()){
            throw new EstacaoSemVagasException(
                    "A estação de chegada não possui vagas disponíveis.");
        }

        if(exigirPosterior ? !dataFim.isAfter(dataInicio) : dataFim.isBefore(dataInicio)){
            throw new IllegalArgumentException("A data e a hora de término precisam ser posteriores às de início.");
        }

        // faz o calculo para so depois atribuir a variavel
        double calcularValorTotal = calcularValorTotal(
                Duration.between(dataInicio, dataFim).toMinutes());

        if (valorTotal > usuario.getCarteira().getSaldo()) {
            throw new SaldoInsuficienteException(
                    "Saldo insuficiente para pagar o valor da viagem.");
        }

        // adiciona o veiculo e ja faz a validacao
        if(!estacaoChegada.estacionarVeiculo(veiculo)){
            throw new IllegalStateException("Não foi possívle adicionar o veículo à estação de chegada!");
        }

        // Metodo para consumir bateria do veiculo
        veiculo.consumirEnergia(Duration.between(dataInicio, dataFim).toMinutes());
        String descricao = "Viagem #" + codigo + " - " + veiculo.getTipo()
                + " " + veiculo.getModelo() + " - "
                + estacaoPartida.getNome() + " para " + estacaoChegada.getNome();
        usuario.getCarteira().registrarViagem(
                valorTotal, dataFim, codigo, descricao);

        this.valorTotal = valorTotal;
        this.dataFim = dataFim;
        this.estacaoChegada = estacaoChegada;

        return true;
    }

    private double calcularValorTotal(long minutos) {
        return BigDecimal.valueOf(usuario.getPlano().calcularViagem(veiculo, minutos))
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    public long calcularDuracao() {

        if (isEmAndamento()) {
            throw new IllegalStateException("Não é possível calcular a duração de uma viagem em andamento!");
        }

        return Duration.between(dataInicio, dataFim).toMinutes();
    }

    public int getCodigo() {
        return codigo;
    }

    public static int getContadorViagem() {
        return contadorViagem;
    }

    public static void atualizarContador(int codigo) {
        contadorViagem = Math.max(contadorViagem, codigo);
    }

    // returna true se a dataFim == null
    public boolean isEmAndamento() {
        return dataFim == null;
    }

    public LocalDateTime getDataInicio() {
        return dataInicio;
    }

    public LocalDateTime getDataFim() {
        return dataFim;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public Estacao getEstacaoPartida() {
        return estacaoPartida;
    }

    public Estacao getEstacaoChegada() {
        return estacaoChegada;
    }

    // verifica se a viagem ainda esta em andamento antes de retornar o valorTotal
    public double getValorTotal(){

        if(isEmAndamento()){
            throw new IllegalStateException("O valor total ainda não pode ser calculado!");
        }

        return valorTotal;
    }
}
