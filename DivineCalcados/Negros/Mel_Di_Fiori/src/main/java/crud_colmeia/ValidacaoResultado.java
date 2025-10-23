package crud_colmeia;

import java.util.ArrayList;
import java.util.List;

public class ValidacaoResultado {
    private boolean valido;
    private List<String> mensagensErro;
    
    public ValidacaoResultado() {
        this.valido = true;
        this.mensagensErro = new ArrayList<>();
    }
    
    public void adicionarErro(String mensagem) {
        this.mensagensErro.add(mensagem);
        this.valido = false;
    }
    
    public boolean isValido() {
        return valido;
    }
    
    public String getMensagensErro() {
        return String.join("\n• ", mensagensErro);
    }
}