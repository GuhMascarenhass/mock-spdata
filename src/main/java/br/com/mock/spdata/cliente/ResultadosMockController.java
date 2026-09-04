
package br.com.mock.spdata.cliente;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/mock/resultados")
public class ResultadosMockController {

    private static final String NOBILIS_URL =
            "http://localhost:8080/nobilis/servlet/wsdlservices/resultados";

    @GetMapping(
            value = "/{idExterno}",
            produces = MediaType.TEXT_XML_VALUE
    )
    public ResponseEntity<String> consultarResultados(
            @PathVariable String idExterno) {

        String soapRequest =
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +

                "<soapenv:Envelope " +
                    "xmlns:soapenv=" +
                    "\"http://schemas.xmlsoap.org/soap/envelope/\" " +
                    "xmlns:ws=" +
                    "\"http://wsdl.servicios.jalisco.com/\">" +

                    "<soapenv:Header/>" +

                    "<soapenv:Body>" +

                        "<ws:obtenerResultadosPorOrden>" +

                            "<idExterno>" +
                                idExterno +
                            "</idExterno>" +

                        "</ws:obtenerResultadosPorOrden>" +

                    "</soapenv:Body>" +

                "</soapenv:Envelope>";


        System.out.println();
        System.out.println("========================================");
        System.out.println("CONSULTA DE RESULTADOS");
        System.out.println("========================================");

        System.out.println("Endpoint Nobilis:");
        System.out.println(NOBILIS_URL);

        System.out.println();
        System.out.println("ID externo:");
        System.out.println(idExterno);

        System.out.println();
        System.out.println("SOAP enviado:");
        System.out.println(soapRequest);


        HttpURLConnection connection = null;

        try {

            URL url =
                    new URL(NOBILIS_URL);

            connection =
                    (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("POST");

            connection.setDoOutput(true);

            connection.setDoInput(true);

            connection.setRequestProperty(
                    "Content-Type",
                    "text/xml; charset=UTF-8"
            );

            connection.setRequestProperty(
                    "Accept",
                    "text/xml"
            );

            /*
             * O WSDL informa:
             *
             * <soap:operation soapAction=""/>
             *
             * Portanto o SOAPAction é vazio.
             */
            connection.setRequestProperty(
                    "SOAPAction",
                    "\"\""
            );


            byte[] requestBytes =
                    soapRequest.getBytes(
                            StandardCharsets.UTF_8
                    );


            connection.setRequestProperty(
                    "Content-Length",
                    String.valueOf(requestBytes.length)
            );


            try (OutputStream output =
                    connection.getOutputStream()) {

                output.write(requestBytes);

                output.flush();
            }


            int status =
                    connection.getResponseCode();


            InputStream inputStream;

            if (status >= 200 && status < 400) {

                inputStream =
                        connection.getInputStream();

            } else {

                inputStream =
                        connection.getErrorStream();
            }


            String response =
                    readResponse(inputStream);


            System.out.println();
            System.out.println("HTTP Status:");
            System.out.println(status);

            System.out.println();
            System.out.println("SOAP recebido:");
            System.out.println(response);

            System.out.println(
                    "========================================"
            );
            System.out.println();


            return ResponseEntity
                    .status(status)
                    .contentType(
                            MediaType.TEXT_XML
                    )
                    .body(response);


        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .status(500)
                    .contentType(
                            MediaType.TEXT_PLAIN
                    )
                    .body(
                        "Erro ao consultar Nobilis: "
                        + e.getMessage()
                    );

        } finally {

            if (connection != null) {

                connection.disconnect();
            }
        }
    }


    private String readResponse(
            InputStream inputStream)
            throws Exception {

        if (inputStream == null) {

            return "";
        }


        StringBuilder response =
                new StringBuilder();


        try (BufferedReader reader =
                new BufferedReader(
                    new InputStreamReader(
                        inputStream,
                        StandardCharsets.UTF_8
                    )
                )) {

            String line;

            while ((line = reader.readLine()) != null) {

                response
                        .append(line)
                        .append('\n');
            }
        }


        return response.toString();
    }
}