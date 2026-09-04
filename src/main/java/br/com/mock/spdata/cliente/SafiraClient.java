package br.com.mock.spdata.cliente;

import javax.xml.transform.Source;

import org.springframework.stereotype.Component;
import org.springframework.ws.client.core.SourceExtractor;
import org.springframework.ws.client.core.WebServiceTemplate;
@Component
public class SafiraClient {

    private static final String SAFIRA_ENDPOINT =
            "http://localhost:8082/ws/spdata";

    private final WebServiceTemplate webServiceTemplate;

    public SafiraClient(WebServiceTemplate webServiceTemplate) {
        this.webServiceTemplate = webServiceTemplate;
    }

    

    public Source enviarRequisicao(Source request) {
        System.out.println(
                        "Enviando requisição recebida do HTML para: "
                        + SAFIRA_ENDPOINT
                );

        Source response =
                webServiceTemplate.sendSourceAndReceive(
                        SAFIRA_ENDPOINT,
                        request,
                        new SourceExtractor<Source>() {

                            @Override
                            public Source extractData(Source source) {
                                return source;
                            }
                        }
                );

       System.out.println(
                "Resposta recebida do Safira."
        );

        return response;
    }  
}