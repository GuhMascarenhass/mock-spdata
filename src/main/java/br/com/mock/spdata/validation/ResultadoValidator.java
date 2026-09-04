package br.com.mock.spdata.validation;

import br.com.mock.spdata.exception.ValidationException;
import br.com.mock.spdata.model.ExameResultado;
import br.com.mock.spdata.model.ItemExame;
import br.com.mock.spdata.model.Resultado;

import java.time.Instant;
import java.time.format.DateTimeParseException;

public class ResultadoValidator {
    public void validate(String senha, String cnpj, String nomeSistema, java.util.List<Resultado> resultados) {
        required(senha, "Senha");
        required(cnpj, "cnpjOrigem");
        required(nomeSistema, "nomeSistemaOrigem");
        if (resultados == null || resultados.isEmpty()) fail("resultados deve ser informado");
        for (int r=0;r<resultados.size();r++) {
            Resultado result=resultados.get(r);
            String p="resultados["+r+"]";
            required(result.getAcao(), p+".acao");
            if (!"INSERT".equals(result.getAcao())) fail(p+".acao deve ser INSERT");
            required(result.getIdPaciente(), p+".idPaciente");
            required(result.getNomePaciente(), p+".nomePaciente");
            size(result.getNomePaciente(),1,100,p+".nomePaciente");
            if (result.getLaudo()==null || result.getLaudo().trim().isEmpty()) {
                // assinatura/hash are intentionally not validated; requested by user.
            }
            if (result.getExames().isEmpty()) fail(p+".exames deve ser informado");
            for(int e=0;e<result.getExames().size();e++) validateExam(result.getExames().get(e), p+".exames["+e+"]");
        }
    }

    private void validateExam(ExameResultado e,String p){
        required(e.getCodigo(), p+".codigo");
        size(e.getCodigo(),1,4,p+".codigo");
        required(e.getDataHora(), p+".dataHora");
        try { Instant.parse(e.getDataHora()); } catch (DateTimeParseException ex) { fail(p+".dataHora formato inválido"); }
        required(e.getDescricao(), p+".descricao");
        size(e.getDescricao(),1,100,p+".descricao");
        required(e.getId(), p+".id");
        if(e.getItens().isEmpty()) required(e.getResultado(), p+".resultado");
        else for(int i=0;i<e.getItens().size();i++) validateItem(e.getItens().get(i),p+".itens["+i+"]");
        if(e.getUnidade()!=null) size(e.getUnidade(),0,20,p+".unidade");
    }

    private void validateItem(ItemExame i,String p){
        required(i.getCodigo(),p+".codigo"); size(i.getCodigo(),1,4,p+".codigo");
        required(i.getDescricao(),p+".descricao"); size(i.getDescricao(),1,50,p+".descricao");
        required(i.getResultado(),p+".resultado");
        required(i.getUnidade(),p+".unidade"); size(i.getUnidade(),1,20,p+".unidade");
        required(i.getValorReferencia(),p+".valorReferencia");
    }

    private void required(Object v,String f){if(v==null || (v instanceof String && ((String)v).trim().isEmpty())) fail(f+" deve ser informado");}
    private void size(String v,int min,int max,String f){if(v==null || v.length()<min || v.length()>max) fail(f+" tamanho deve estar entre "+min+" e "+max);}
    private void fail(String m){throw new ValidationException(m);}
}
