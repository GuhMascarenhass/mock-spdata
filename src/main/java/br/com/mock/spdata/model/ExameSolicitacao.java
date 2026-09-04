package br.com.mock.spdata.model;

public class ExameSolicitacao {
    private String acao;
    private Double idLancExame;
    private String codigoExame;
    private String obsExame;
    private String urgencia;
    private Short codigoMaterial;

    public String getAcao(){return acao;} public void setAcao(String v){acao=v;}
    public Double getIdLancExame(){return idLancExame;} public void setIdLancExame(Double v){idLancExame=v;}
    public String getCodigoExame(){return codigoExame;} public void setCodigoExame(String v){codigoExame=v;}
    public String getObsExame(){return obsExame;} public void setObsExame(String v){obsExame=v;}
    public String getUrgencia(){return urgencia;} public void setUrgencia(String v){urgencia=v;}
    public Short getCodigoMaterial(){return codigoMaterial;} public void setCodigoMaterial(Short v){codigoMaterial=v;}
}
