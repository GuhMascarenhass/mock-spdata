package br.com.mock.spdata.service;

import br.com.mock.spdata.config.SpdataProperties;
import br.com.mock.spdata.exception.BusinessException;
import br.com.mock.spdata.model.*;
import br.com.mock.spdata.repository.ExameImportadoRepository;
import br.com.mock.spdata.validation.ResultadoValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ResultadoService {
    private static final Logger log=LoggerFactory.getLogger(ResultadoService.class);
    private final ResultadoValidator validator=new ResultadoValidator();
    private final ExameImportadoRepository repository;
    private final SpdataProperties properties;

    public ResultadoService(ExameImportadoRepository repository, SpdataProperties properties){
        this.repository=repository; this.properties=properties;
    }

    public RetornoResultados process(String senha,String cnpj,String nomeSistema,java.util.List<Resultado> resultados){
        if(properties.getMode()==SpdataProperties.SimulationMode.VALIDATION_ERROR)
            throw new br.com.mock.spdata.exception.ValidationException("Modo de simulação VALIDATION_ERROR");
        if(properties.getMode()==SpdataProperties.SimulationMode.INVALID_PASSWORD)
            throw new BusinessException("Senha inválida");
        if(properties.getMode()==SpdataProperties.SimulationMode.MISSING_RESULT)
            throw new br.com.mock.spdata.exception.ValidationException("exame.resultado deve ser informado");
        if(properties.getMode()==SpdataProperties.SimulationMode.INVALID_EXAM_CODE)
            throw new br.com.mock.spdata.exception.ValidationException("exames[0].codigo tamanho deve estar entre 1 e 4");
        validator.validate(senha,cnpj,nomeSistema,resultados);
        if (properties.getExpectedPassword() != null && !properties.getExpectedPassword().equals(senha))
            throw new BusinessException("Senha inválida");
        if (properties.isStrictCnpj() && properties.getExpectedCnpj() != null && !properties.getExpectedCnpj().equals(cnpj))
            throw new BusinessException("cnpjOrigem inválido");

        RetornoResultados retorno=new RetornoResultados();
        for(Resultado r:resultados){
            for(ExameResultado e:r.getExames()){
                long id=e.getId().longValue();
                if(properties.getMode()==SpdataProperties.SimulationMode.DUPLICATE_EXAM || repository.contains(id)){
                    retorno.getExamesComErro().add(new ExameErro(id,"O exame com id "+id+" já foi importado"));
                } else {
                    repository.add(id);
                    retorno.getExamesImportados().add(id);
                    log.info("Resultado importado: id={}, codigo={}, paciente={}",id,e.getCodigo(),r.getNomePaciente());
                }
            }
        }
        return retorno;
    }
}
