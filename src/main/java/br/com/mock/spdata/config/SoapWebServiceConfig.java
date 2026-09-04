package br.com.mock.spdata.config;

import javax.servlet.Servlet;


import br.com.mock.spdata.ws.MockIndexServlet;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.config.annotation.WsConfigurerAdapter;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.ws.wsdl.wsdl11.SimpleWsdl11Definition;
import br.com.mock.spdata.ws.MockResultadosServlet;
import br.com.mock.spdata.ws.MockWorkerServlet;


@EnableWs
@Configuration
@EnableConfigurationProperties(SpdataProperties.class)
public class SoapWebServiceConfig extends WsConfigurerAdapter {

    @Bean
    public ServletRegistrationBean<MessageDispatcherServlet> messageDispatcherServlet(
            ApplicationContext context) {

        MessageDispatcherServlet servlet =
                new MessageDispatcherServlet();

        servlet.setApplicationContext(context);

        servlet.setTransformWsdlLocations(true);

        return new ServletRegistrationBean<>(
                servlet,
                "/ws/*"
        );
    }

    @Bean
    public ServletRegistrationBean<Servlet> mockIndexServlet() {

        MockIndexServlet servlet =
                new MockIndexServlet();

        return new ServletRegistrationBean<>(
                servlet,
                "/ws/index"
        );
    }

    @Bean
    public ServletRegistrationBean<Servlet> mockResultadosServlet(){
        MockResultadosServlet servlet =
                new MockResultadosServlet();

        return new ServletRegistrationBean<>(
                servlet,
                "/ws/resultadoshtml"
        );

    }

    @Bean
    public ServletRegistrationBean<Servlet> mockWorkerServlet(){
        MockWorkerServlet servlet =
                new MockWorkerServlet();

        return new ServletRegistrationBean<>(
                servlet,
                "/ws/workerhtml"
        );
    }

    @Bean(name = "spdata")
    public SimpleWsdl11Definition spdataWsdl() {

        return new SimpleWsdl11Definition(
                new ClassPathResource(
                        "wsdl/spdata.wsdl"
                )
        );
    }

    @Bean(name = "resultados")
    public SimpleWsdl11Definition resultadosWsdl() {

        return new SimpleWsdl11Definition(
                new ClassPathResource(
                        "wsdl/resultados.wsdl"
                )
        );
    }

    @Bean
    public WebServiceTemplate webServiceTemplate() {

        return new WebServiceTemplate();
    }
}