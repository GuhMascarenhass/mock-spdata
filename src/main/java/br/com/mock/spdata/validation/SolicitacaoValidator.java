package br.com.mock.spdata.validation;

import br.com.mock.spdata.exception.ValidationException;
import br.com.mock.spdata.model.ExameSolicitacao;
import br.com.mock.spdata.model.Solicitacao;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class SolicitacaoValidator {
    public void validate(Solicitacao s) {
        required(s.getAcao(), "solicitacao.acao");
        if (!"I".equals(s.getAcao()) && !"A".equals(s.getAcao()) && !"E".equals(s.getAcao()))
            fail("solicitacao.acao deve ser I, A ou E");
        required(s.getIdSolicitacao(), "solicitacao.id_solicitacao");
        required(s.getLocalAtendimento(), "solicitacao.local_atendimento");
        required(s.getIdPaciente(), "solicitacao.id_paciente");
        required(s.getNomePaciente(), "solicitacao.nome_paciente");
        max(s.getNomePaciente(), 70, "solicitacao.nome_paciente");
        required(s.getDataNascimento(), "solicitacao.data_nascimento");
        try { LocalDate.parse(s.getDataNascimento(), DateTimeFormatter.ofPattern("dd/MM/yyyy")); }
        catch (DateTimeParseException e) { fail("solicitacao.data_nascimento formato deve ser DD/MM/YYYY"); }
        required(s.getSexo(), "solicitacao.sexo");
        max(s.getSexo(), 20, "solicitacao.sexo");
        max(s.getNomeMae(), 70, "solicitacao.nome_mae");
        max(s.getBloco(), 70, "solicitacao.bloco");
        max(s.getAcomodacao(), 70, "solicitacao.acomodacao");
        max(s.getLeito(), 10, "solicitacao.leito");
        required(s.getCrmMedico(), "solicitacao.crm_medico");
        required(s.getNomeMedico(), "solicitacao.nome_medico");
        max(s.getNomeMedico(), 70, "solicitacao.nome_medico");
        max(s.getUfMedico(), 2, "solicitacao.ufmedico");
        required(s.getConvenio(), "solicitacao.convenio");

        if (s.getExames().isEmpty()) fail("solicitacao deve possuir pelo menos um exame");

        for (int i=0; i<s.getExames().size(); i++) validateExam(s.getExames().get(i), i);
    }

    private void validateExam(ExameSolicitacao e, int i) {
        String p="exames["+i+"]";
        required(e.getAcao(), p+".acao");
        if (!"I".equals(e.getAcao()) && !"A".equals(e.getAcao()) && !"E".equals(e.getAcao()))
            fail(p+".acao deve ser I, A ou E");
        required(e.getIdLancExame(), p+".id_lanc_exame");
        required(e.getCodigoExame(), p+".codigo_exame");
        size(e.getCodigoExame(), 1, 4, p+".codigo_exame");
        required(e.getUrgencia(), p+".urgencia");
        if (!"T".equals(e.getUrgencia()) && !"F".equals(e.getUrgencia()))
            fail(p+".urgencia deve ser T ou F");
        required(e.getCodigoMaterial(), p+".codigo_material");
    }

    private void required(Object v, String field){ if(v==null || (v instanceof String && ((String)v).trim().isEmpty())) fail(field+" deve ser informado");}
    private void max(String v,int n,String f){if(v!=null && v.length()>n) fail(f+" tamanho máximo deve ser "+n);}
    private void size(String v,int min,int max,String f){if(v==null || v.length()<min || v.length()>max) fail(f+" tamanho deve estar entre "+min+" e "+max);}
    private void fail(String m){throw new ValidationException(m);}
}
