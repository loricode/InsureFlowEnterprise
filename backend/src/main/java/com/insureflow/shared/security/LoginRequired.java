package com.insureflow.shared.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/** Qué responde la API a quien no ha iniciado sesión. Siempre lo mismo, exista o no la ruta: no da pistas. */
@Component
class LoginRequired implements AuthenticationEntryPoint {

    private final JsonMapper json;

    LoginRequired(JsonMapper json) {
        this.json = json;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException reason)
            throws IOException {
        // «reason» viene en inglés y habla de Spring: le sirve a quien programa, no a quien usa la API
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED, "Inicia sesión y vuelve a intentarlo.");
        problem.setTitle("Necesitas iniciar sesión");

        response.setStatus(problem.getStatus());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        // Se escriben bytes: JSON siempre es UTF-8, y el escritor de texto de un servlet no lo es de fábrica
        response.getOutputStream().write(json.writeValueAsBytes(problem));
    }
}
