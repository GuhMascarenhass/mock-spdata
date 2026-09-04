package br.com.mock.spdata.ws;

import br.com.mock.spdata.cliente.SafiraClient;
import br.com.mock.spdata.model.ExameSolicitacao;
import br.com.mock.spdata.model.Solicitacao;
import br.com.mock.spdata.service.SolicitacaoService;
import br.com.mock.spdata.util.XmlUtil;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.transform.Source;

@Endpoint
public class RecebeRequisicaoSpdataEndpoint {

    private static final Logger log =
            LoggerFactory.getLogger(
                    RecebeRequisicaoSpdataEndpoint.class
            );

    private static final String NAMESPACE = "gts";

    private final SolicitacaoService service;

    private final SafiraClient safiraClient;

    public RecebeRequisicaoSpdataEndpoint(
            SolicitacaoService service,
            SafiraClient safiraClient) {

        this.service = service;
        this.safiraClient = safiraClient;
    }

    @PayloadRoot(
            namespace = NAMESPACE,
            localPart = "RecebeRequisicaoSpdata"
    )
    @ResponsePayload
    public Source recebe(
            @RequestPayload Source request) {

        Document doc =
                XmlUtil.toDocument(request);

        Element root =
                doc.getDocumentElement();

        Element operacao =
                XmlUtil.first(
                        root,
                        "Operacao"
                );

        if (operacao == null) {

            throw new br.com.mock.spdata.exception.ValidationException(
                    "Operacao deve ser informada"
            );
        }

        Element solicitacaoElement =
                XmlUtil.first(
                        operacao,
                        "solicitacao"
                );

        if (solicitacaoElement == null) {

            throw new br.com.mock.spdata.exception.ValidationException(
                    "solicitacao deve ser informada"
            );
        }

        Solicitacao model =
                parse(solicitacaoElement);

        log.info(
                "RecebeRequisicaoSpdata: solicitacao={}, paciente={}, exames={}",
                model.getIdSolicitacao(),
                model.getNomePaciente(),
                model.getExames().size()
        );

        try {

            /*
             * Primeiro valida os dados recebidos.
             */
            service.process(model);

            /*
             * Depois envia exatamente o XML recebido
             * pelo HTML para o Safira.
             */
            Source response =
                    safiraClient.enviarRequisicao(
                            request
                    );

            /*
             * Retorna ao HTML a resposta recebida
             * do Safira.
             */
            return response;

        } catch (RuntimeException ex) {

            log.warn(
                    "Solicitação rejeitada: {}",
                    ex.getMessage()
            );

            return response(
                    doc,
                    false,
                    ex.getMessage()
            );
        }
    }

    private Solicitacao parse(
            Element e) {

        Solicitacao s =
                new Solicitacao();

        s.setAcao(
                XmlUtil.textTrim(
                        e,
                        "acao"
                )
        );

        s.setAto(
                integer(
                    XmlUtil.textTrim(
                        e,
                        "ato"
                    )
                )
        );

        s.setIdSolicitacao(
                longValue(
                    XmlUtil.textTrim(
                        e,
                        "id_solicitacao"
                    )
                )
        );

        s.setLocalAtendimento(
                XmlUtil.textTrim(
                        e,
                        "local_atendimento"
                )
        );

        s.setIdPaciente(
                integer(
                    XmlUtil.textTrim(
                        e,
                        "id_paciente"
                    )
                )
        );

        s.setNomePaciente(
                XmlUtil.textTrim(
                        e,
                        "nome_paciente"
                )
        );

        s.setDataNascimento(
                XmlUtil.textTrim(
                        e,
                        "data_nascimento"
                )
        );

        s.setSexo(
                XmlUtil.textTrim(
                        e,
                        "sexo"
                )
        );

        s.setNomeMae(
                XmlUtil.textTrim(
                        e,
                        "nome_mae"
                )
        );

        s.setBloco(
                XmlUtil.textTrim(
                        e,
                        "bloco"
                )
        );

        s.setAcomodacao(
                XmlUtil.textTrim(
                        e,
                        "acomodacao"
                )
        );

        s.setLeito(
                XmlUtil.textTrim(
                        e,
                        "leito"
                )
        );

        s.setCrmMedico(
                integer(
                    XmlUtil.textTrim(
                        e,
                        "crm_medico"
                    )
                )
        );

        s.setNomeMedico(
                XmlUtil.textTrim(
                        e,
                        "nome_medico"
                )
        );

        s.setUfMedico(
                XmlUtil.textTrim(
                        e,
                        "ufmedico"
                )
        );

        s.setConvenio(
                shortValue(
                    XmlUtil.textTrim(
                        e,
                        "convenio"
                    )
                )
        );

        s.setUnidade(
                shortValue(
                    XmlUtil.textTrim(
                        e,
                        "unidade"
                    )
                )
        );

        for (Element x :
                XmlUtil.children(
                        e,
                        "exames"
                )) {

            ExameSolicitacao m =
                    new ExameSolicitacao();

            m.setAcao(
                    XmlUtil.textTrim(
                            x,
                            "acao"
                    )
            );

            m.setIdLancExame(
                    doubleValue(
                        XmlUtil.textTrim(
                            x,
                            "id_lanc_exame"
                        )
                    )
            );

            m.setCodigoExame(
                    XmlUtil.textTrim(
                            x,
                            "codigo_exame"
                    )
            );

            m.setObsExame(
                    XmlUtil.textTrim(
                            x,
                            "obs_exame"
                    )
            );

            m.setUrgencia(
                    XmlUtil.textTrim(
                            x,
                            "urgencia"
                    )
            );

            m.setCodigoMaterial(
                    shortValue(
                        XmlUtil.textTrim(
                            x,
                            "codigo_material"
                        )
                    )
            );

            s.getExames().add(m);
        }

        return s;
    }

    private Source response(
            Document source,
            boolean success,
            String message) {

        try {

            javax.xml.parsers.DocumentBuilderFactory
                    factory =
                    javax.xml.parsers.DocumentBuilderFactory
                            .newInstance();

            Document d =
                    factory
                            .newDocumentBuilder()
                            .newDocument();

            Element op =
                    d.createElement(
                            "operacao"
                    );

            op.setAttribute(
                    "valor",
                    "solicitacao"
            );

            d.appendChild(op);

            Element code =
                    d.createElement(
                            "codigo"
                    );

            code.setTextContent(
                    success
                            ? "0"
                            : "1"
            );

            op.appendChild(code);

            Element msg =
                    d.createElement(
                            "mensagem"
                    );

            msg.setTextContent(
                    message
            );

            op.appendChild(msg);

            return new javax.xml.transform.dom.DOMSource(d);

        } catch (Exception ex) {

            throw new IllegalStateException(
                    ex
            );
        }
    }

    private Integer integer(
            String v) {

        return v == null || v.isEmpty()
                ? null
                : Integer.valueOf(v);
    }

    private Long longValue(
            String v) {

        return v == null || v.isEmpty()
                ? null
                : Long.valueOf(v);
    }

    private Double doubleValue(
            String v) {

        return v == null || v.isEmpty()
                ? null
                : Double.valueOf(v);
    }

    private Short shortValue(
            String v) {

        return v == null || v.isEmpty()
                ? null
                : Short.valueOf(v);
    }
}