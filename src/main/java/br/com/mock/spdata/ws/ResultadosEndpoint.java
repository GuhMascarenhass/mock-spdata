package br.com.mock.spdata.ws;

import br.com.mock.spdata.model.*;
import br.com.mock.spdata.service.ResultadoService;
import br.com.mock.spdata.util.XmlUtil;
import br.com.mock.spdata.worker.WorkerDataStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Source;
import javax.xml.transform.dom.DOMSource;
import java.util.List;

@Endpoint
public class ResultadosEndpoint {

    private static final Logger log =
            LoggerFactory.getLogger(ResultadosEndpoint.class);

    private static final String NAMESPACE =
            "http://ws.integracaoresultados.spdata.com.br/";

    private final ResultadoService service;
    private final WorkerDataStore workerDataStore;

    public ResultadosEndpoint(
            ResultadoService service,
            WorkerDataStore workerDataStore) {

        this.service = service;
        this.workerDataStore = workerDataStore;
    }

    @PayloadRoot(
            namespace = NAMESPACE,
            localPart = "enviar"
    )
    @ResponsePayload
    public Source enviar(
            @RequestPayload Source request) {

        Document doc = XmlUtil.toDocument(request);

        // Captura o XML recebido pelo endpoint SOAP para o monitor.
        workerDataStore.receive(
                XmlUtil.toXml(doc),
                "text/xml",
                "SOAP/ResultadosEndpoint"
        );

        // restante do seu código...

        Element root=doc.getDocumentElement();
        String senha=XmlUtil.textTrim(root,"senha");
        String cnpj=XmlUtil.textTrim(root,"cnpjOrigem");
        String sistema=XmlUtil.textTrim(root,"nomeSistemaOrigem");
        List<Resultado> resultados=parseResultados(root);
        log.info("enviar: cnpj={}, sistema={}, resultados={}",cnpj,sistema,resultados.size());
        RetornoResultados retorno=service.process(senha,cnpj,sistema,resultados);
        return buildResponse(retorno);
    }

    private List<Resultado> parseResultados(Element root){
        java.util.List<Resultado> out=new java.util.ArrayList<>();
        for(Element r:XmlUtil.children(root,"resultados")){
            Resultado x=new Resultado();
            x.setAcao(XmlUtil.textTrim(r,"acao"));
            x.setCrmProfissionalResponsavel(integer(XmlUtil.textTrim(r,"crmProfissionalResponsavel")));
            x.setNomeProfissionalResponsavel(XmlUtil.textTrim(r,"nomeProfissionalResponsavel"));
            x.setUsuarioOrigem(XmlUtil.textTrim(r,"usuarioOrigem"));
            x.setIdPaciente(integer(XmlUtil.textTrim(r,"idPaciente")));
            x.setNomePaciente(XmlUtil.textTrim(r,"nomePaciente"));
            x.setLaudo(XmlUtil.textTrim(r,"laudo"));
            x.setAssinatura(XmlUtil.textTrim(r,"assinatura"));
            x.setDataHoraAssinatura(XmlUtil.textTrim(r,"dataHoraAssinatura"));
            x.setChavePublica(XmlUtil.textTrim(r,"chavePublica"));
            x.setHashSha512(XmlUtil.textTrim(r,"hashSha512"));
            for(Element e:XmlUtil.children(r,"exames")){
                ExameResultado er=new ExameResultado();
                er.setCodigo(XmlUtil.textTrim(e,"codigo"));
                er.setDataHora(XmlUtil.textTrim(e,"dataHora"));
                er.setDescricao(XmlUtil.textTrim(e,"descricao"));
                er.setId(doubleValue(XmlUtil.textTrim(e,"id")));
                er.setMetodo(XmlUtil.textTrim(e,"metodo"));
                er.setResultado(XmlUtil.textTrim(e,"resultado"));
                er.setUnidade(XmlUtil.textTrim(e,"unidade"));
                er.setValorReferencia(XmlUtil.textTrim(e,"valorReferencia"));
                for(Element i:XmlUtil.children(e,"itens")){
                    for(Element item:XmlUtil.children(i,"item")){
                        er.getItens().add(parseItem(item));
                    }
                    // Also accept repeated <itens> directly containing item fields.
                    if(XmlUtil.text(i,"codigo")!=null) er.getItens().add(parseItem(i));
                }
                x.getExames().add(er);
            }
            out.add(x);
        }
        return out;
    }

    private ItemExame parseItem(Element e){
        ItemExame i=new ItemExame();
        i.setCodigo(XmlUtil.textTrim(e,"codigo"));
        i.setDescricao(XmlUtil.textTrim(e,"descricao"));
        i.setResultado(XmlUtil.textTrim(e,"resultado"));
        i.setUnidade(XmlUtil.textTrim(e,"unidade"));
        i.setValorReferencia(XmlUtil.textTrim(e,"valorReferencia"));
        return i;
    }

    private Source buildResponse(RetornoResultados retorno){
        try{
            Document d=DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            Element response=d.createElementNS(NAMESPACE,"ns2:enviarResponse");
            response.setAttribute("xmlns:ns2",NAMESPACE);
            d.appendChild(response);
            Element ret=d.createElement("retorno"); response.appendChild(ret);
            for(Long id:retorno.getExamesImportados()){
                Element e=d.createElement("examesImportados"); e.setTextContent(String.valueOf(id)); ret.appendChild(e);
            }
            for(ExameErro er:retorno.getExamesComErro()){
                Element e=d.createElement("examesComErro");
                Element id=d.createElement("id"); id.setTextContent(String.valueOf(er.getId()));
                Element m=d.createElement("motivo"); m.setTextContent(er.getMotivo());
                e.appendChild(id); e.appendChild(m); ret.appendChild(e);
            }
            return new DOMSource(d);
        }catch(Exception ex){throw new IllegalStateException(ex);}
    }
    private Integer integer(String v){return v==null||v.isEmpty()?null:Integer.valueOf(v);}
    private Double doubleValue(String v){return v==null||v.isEmpty()?null:Double.valueOf(v);}
}
