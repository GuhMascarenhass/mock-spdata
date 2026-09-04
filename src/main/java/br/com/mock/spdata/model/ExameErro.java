package br.com.mock.spdata.model;

public class ExameErro {
    private final long id;
    private final String motivo;
    public ExameErro(long id, String motivo){this.id=id;this.motivo=motivo;}
    public long getId(){return id;}
    public String getMotivo(){return motivo;}
}
