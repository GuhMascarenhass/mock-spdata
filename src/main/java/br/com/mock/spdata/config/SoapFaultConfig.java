package br.com.mock.spdata.config;

import br.com.mock.spdata.exception.BusinessException;
import br.com.mock.spdata.exception.ValidationException;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ws.soap.server.endpoint.SoapFaultDefinition;
import org.springframework.ws.soap.server.endpoint.SoapFaultMappingExceptionResolver;

import java.util.Properties;

@Configuration
public class SoapFaultConfig {

    @Bean
    public SoapFaultMappingExceptionResolver soapFaultMappingExceptionResolver() {

        SoapFaultMappingExceptionResolver resolver =
                new SoapFaultMappingExceptionResolver();

        Properties mappings = new Properties();

        mappings.setProperty(
                ValidationException.class.getName(),
                "SERVER"
        );

        mappings.setProperty(
                BusinessException.class.getName(),
                "SERVER"
        );

        resolver.setExceptionMappings(mappings);

        SoapFaultDefinition defaultFault = new SoapFaultDefinition();

        defaultFault.setFaultCode(SoapFaultDefinition.SERVER);

        resolver.setDefaultFault(defaultFault);

        resolver.setOrder(1);

        return resolver;
    }
}