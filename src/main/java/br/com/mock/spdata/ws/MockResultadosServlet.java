package br.com.mock.spdata.ws;

import java.io.IOException;
import java.io.InputStream;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.util.StreamUtils;

public class MockResultadosServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String CONTENT_TYPE =
            "text/html;charset=UTF-8";

    private static final String PAGE =
            "static/resultadoshtml.html";

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        Resource resource =
                new ClassPathResource(PAGE);

        if (!resource.exists()) {

            response.setStatus(
                    HttpServletResponse.SC_NOT_FOUND
            );

            response.setContentType(
                    "text/plain;charset=UTF-8"
            );

            response.getWriter().write(
                    "Página não encontrada: " + PAGE
            );

            return;
        }

        response.setStatus(
                HttpServletResponse.SC_OK
        );

        response.setContentType(
                CONTENT_TYPE
        );

        try (InputStream inputStream =
                     resource.getInputStream()) {

            StreamUtils.copy(
                    inputStream,
                    response.getOutputStream()
            );
        }
    }
}