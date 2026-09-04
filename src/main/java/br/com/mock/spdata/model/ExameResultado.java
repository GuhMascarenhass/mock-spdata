package br.com.mock.spdata.model;

import java.util.ArrayList;
import java.util.List;

public class ExameResultado {
    private String codigo;
    private String dataHora;
    private String descricao;
    private Double id;
    private String metodo;
    private String resultado;
    private String unidade;
    private String valorReferencia;
    private List<ItemExame> itens = new ArrayList<>();

    public String getCodigo(){return codigo;} public void setCodigo(String v){codigo=v;}
    public String getDataHora(){return dataHora;} public void setDataHora(String v){dataHora=v;}
    public String getDescricao(){return descricao;} public void setDescricao(String v){descricao=v;}
    public Double getId(){return id;} public void setId(Double v){id=v;}
    public String getMetodo(){return metodo;} public void setMetodo(String v){metodo=v;}
    public String getResultado(){return resultado;} public void setResultado(String v){resultado=v;}
    public String getUnidade(){return unidade;} public void setUnidade(String v){unidade=v;}
    public String getValorReferencia(){return valorReferencia;} public void setValorReferencia(String v){valorReferencia=v;}
    public List<ItemExame> getItens(){return itens;}
}
