package br.com.mock.spdata.service;

import br.com.mock.spdata.config.SpdataProperties;
import br.com.mock.spdata.model.Solicitacao;
import br.com.mock.spdata.validation.SolicitacaoValidator;
import org.springframework.stereotype.Service;

@Service
public class SolicitacaoService {
    private final SolicitacaoValidator validator = new SolicitacaoValidator();
    private final SpdataProperties properties;

    public SolicitacaoService(SpdataProperties properties){this.properties=properties;}

    public void process(Solicitacao solicitacao) {
        if(properties.getMode()==SpdataProperties.SimulationMode.VALIDATION_ERROR)
            throw new br.com.mock.spdata.exception.ValidationException("Modo de simulação VALIDATION_ERROR");
        validator.validate(solicitacao);
    }
}
