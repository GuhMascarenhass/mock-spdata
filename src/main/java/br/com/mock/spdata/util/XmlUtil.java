package br.com.mock.spdata.util;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.StringReader;
import java.io.StringWriter;

public final class XmlUtil {
    private XmlUtil(){}

    public static Document toDocument(Source source) {
        try {
            Transformer t=TransformerFactory.newInstance().newTransformer();
            StringWriter sw=new StringWriter();
            t.transform(source,new StreamResult(sw));
            DocumentBuilderFactory f=DocumentBuilderFactory.newInstance();
            f.setNamespaceAware(true);
            try { f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true); } catch(Exception ignored){}
            return f.newDocumentBuilder().parse(new InputSource(new StringReader(sw.toString())));
        } catch(Exception e) { throw new IllegalArgumentException("XML SOAP inválido: "+e.getMessage(),e); }
    }


    public static String toXml(Document document) {
        try {
            Transformer t = TransformerFactory.newInstance().newTransformer();
            StringWriter sw = new StringWriter();
            t.transform(new DOMSource(document), new StreamResult(sw));
            return sw.toString();
        } catch (Exception e) {
            throw new IllegalArgumentException(
                    "Não foi possível serializar o XML: " + e.getMessage(),
                    e
            );
        }
    }

    public static Element first(Element parent,String name){
        NodeList list=parent.getChildNodes();
        for(int i=0;i<list.getLength();i++){
            Node n=list.item(i);
            if(n.getNodeType()==Node.ELEMENT_NODE && name.equals(n.getLocalName()!=null?n.getLocalName():n.getNodeName())) return (Element)n;
        }
        return null;
    }

    public static java.util.List<Element> children(Element parent,String name){
        java.util.List<Element> out=new java.util.ArrayList<>();
        NodeList list=parent.getChildNodes();
        for(int i=0;i<list.getLength();i++){
            Node n=list.item(i);
            if(n.getNodeType()==Node.ELEMENT_NODE && name.equals(n.getLocalName()!=null?n.getLocalName():n.getNodeName())) out.add((Element)n);
        }
        return out;
    }

    public static String text(Element parent,String name){
        Element e=first(parent,name);
        return e==null?null:e.getTextContent();
    }

    public static String textTrim(Element parent,String name){
        String v=text(parent,name); return v==null?null:v.trim();
    }
}
