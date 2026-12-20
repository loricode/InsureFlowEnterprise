package com.insureflow.shared;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.insureflow.InsureFlowApplication;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.info.BuildProperties;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

/** La puerta de la aplicación, sin base de datos: qué está abierto y qué no. */
@WebMvcTest
@ContextConfiguration(classes = InsureFlowApplication.class)
@ComponentScan("com.insureflow.shared")
@Import(SystemControllerTest.Build.class)
class SystemControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void cuentaQuienEsSinPedirSesion() throws Exception {
        mvc.perform(get("/api/system/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("InsureFlow"))
                .andExpect(jsonPath("$.version").value("9.9.9"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/tenants/me", "/api/ruta-que-alguien-olvido-proteger", "/actuator/env", "/"})
    void todoLoDemasNaceCerrado(String path) throws Exception {
        mvc.perform(get(path)).andExpect(status().isUnauthorized());
    }

    @Test
    void explicaQueFaltaIniciarSesionSinContarNadaMas() throws Exception {
        mvc.perform(get("/api/tenants/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(content().json("""
                        {
                          "status": 401,
                          "title": "Necesitas iniciar sesión",
                          "detail": "Inicia sesión y vuelve a intentarlo."
                        }""", JsonCompareMode.STRICT));
    }

    @TestConfiguration
    static class Build {
        @Bean
        BuildProperties buildProperties() {
            Properties properties = new Properties();
            properties.setProperty("version", "9.9.9");
            return new BuildProperties(properties);
        }
    }
}
