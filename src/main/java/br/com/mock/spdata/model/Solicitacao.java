package br.com.mock.spdata.model;

import java.util.ArrayList;
import java.util.List;

public class Solicitacao {
    private String acao;
    private Integer ato;
    private Long idSolicitacao;
    private String localAtendimento;
    private Integer idPaciente;
    private String nomePaciente;
    private String dataNascimento;
    private String sexo;
    private String nomeMae;
    private String bloco;
    private String acomodacao;
    private String leito;
    private Integer crmMedico;
    private String nomeMedico;
    private String ufMedico;
    private Short convenio;
    private Short unidade;
    private List<ExameSolicitacao> exames = new ArrayList<>();

    public String getAcao(){return acao;} public void setAcao(String v){acao=v;}
    public Integer getAto(){return ato;} public void setAto(Integer v){ato=v;}
    public Long getIdSolicitacao(){return idSolicitacao;} public void setIdSolicitacao(Long v){idSolicitacao=v;}
    public String getLocalAtendimento(){return localAtendimento;} public void setLocalAtendimento(String v){localAtendimento=v;}
    public Integer getIdPaciente(){return idPaciente;} public void setIdPaciente(Integer v){idPaciente=v;}
    public String getNomePaciente(){return nomePaciente;} public void setNomePaciente(String v){nomePaciente=v;}
    public String getDataNascimento(){return dataNascimento;} public void setDataNascimento(String v){dataNascimento=v;}
    public String getSexo(){return sexo;} public void setSexo(String v){sexo=v;}
    public String getNomeMae(){return nomeMae;} public void setNomeMae(String v){nomeMae=v;}
    public String getBloco(){return bloco;} public void setBloco(String v){bloco=v;}
    public String getAcomodacao(){return acomodacao;} public void setAcomodacao(String v){acomodacao=v;}
    public String getLeito(){return leito;} public void setLeito(String v){leito=v;}
    public Integer getCrmMedico(){return crmMedico;} public void setCrmMedico(Integer v){crmMedico=v;}
    public String getNomeMedico(){return nomeMedico;} public void setNomeMedico(String v){nomeMedico=v;}
    public String getUfMedico(){return ufMedico;} public void setUfMedico(String v){ufMedico=v;}
    public Short getConvenio(){return convenio;} public void setConvenio(Short v){convenio=v;}
    public Short getUnidade(){return unidade;} public void setUnidade(Short v){unidade=v;}
    public List<ExameSolicitacao> getExames(){return exames;}
}
