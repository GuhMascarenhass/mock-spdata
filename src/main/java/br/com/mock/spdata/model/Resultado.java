package br.com.mock.spdata.model;

import java.util.ArrayList;
import java.util.List;

public class Resultado {
    private String acao;
    private Integer crmProfissionalResponsavel;
    private String nomeProfissionalResponsavel;
    private String usuarioOrigem;
    private Integer idPaciente;
    private String nomePaciente;
    private String laudo;
    private String assinatura;
    private String dataHoraAssinatura;
    private String chavePublica;
    private String hashSha512;
    private List<ExameResultado> exames = new ArrayList<>();

    public String getAcao(){return acao;} public void setAcao(String v){acao=v;}
    public Integer getCrmProfissionalResponsavel(){return crmProfissionalResponsavel;} public void setCrmProfissionalResponsavel(Integer v){crmProfissionalResponsavel=v;}
    public String getNomeProfissionalResponsavel(){return nomeProfissionalResponsavel;} public void setNomeProfissionalResponsavel(String v){nomeProfissionalResponsavel=v;}
    public String getUsuarioOrigem(){return usuarioOrigem;} public void setUsuarioOrigem(String v){usuarioOrigem=v;}
    public Integer getIdPaciente(){return idPaciente;} public void setIdPaciente(Integer v){idPaciente=v;}
    public String getNomePaciente(){return nomePaciente;} public void setNomePaciente(String v){nomePaciente=v;}
    public String getLaudo(){return laudo;} public void setLaudo(String v){laudo=v;}
    public String getAssinatura(){return assinatura;} public void setAssinatura(String v){assinatura=v;}
    public String getDataHoraAssinatura(){return dataHoraAssinatura;} public void setDataHoraAssinatura(String v){dataHoraAssinatura=v;}
    public String getChavePublica(){return chavePublica;} public void setChavePublica(String v){chavePublica=v;}
    public String getHashSha512(){return hashSha512;} public void setHashSha512(String v){hashSha512=v;}
    public List<ExameResultado> getExames(){return exames;}
}
