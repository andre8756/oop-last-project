import java.util.ArrayList;
import java.util.List;

public class Plataforma {

    private ArrayList<Veiculo> veiculos = new ArrayList<>();
    private ArrayList<Usuario> usuarios = new ArrayList<>();
    private ArrayList<Estacao> estacaos = new ArrayList<>();

    Plataforma(){}

    public List getVeiculos(){
        return List.copyOf(veiculos);
    }

    public boolean adicionarVeiculo(Veiculo veiculo, Estacao estacao){

        if(veiculo == null) {
            throw new IllegalArgumentException("Veículo não pode ser null ao adicionar à plataforma!");
        }

        if(estacao == null) {
            throw new IllegalArgumentException("Veículo não pode ser null ao adicionar à plataforma!");
        }

        if(estacao.estacionarVeiculo(veiculo)) {
            return true;
        }

        return false;
    }

    public List getUsuarios(){
        return List.copyOf(usuarios);
    }

    public List getEstacaos(){
        return List.copyOf(estacaos);
    }

}
