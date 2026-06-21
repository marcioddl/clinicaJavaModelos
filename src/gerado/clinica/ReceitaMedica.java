package gerado.clinica;

import java.util.List;

public class ReceitaMedica {

    private String dataEmissao;
    private List<ItemReceita> itens = new java.util.ArrayList<>();

    // Getters e Setters
    public String getDataEmissao() {
        return this.dataEmissao;
    }

    public void setDataEmissao(String dataEmissao) {
        this.dataEmissao = dataEmissao;
    }

    public List<ItemReceita> getItens() {
        return this.itens;
    }

    public void setItens(List<ItemReceita> itens) {
        this.itens = itens;
    }

}
