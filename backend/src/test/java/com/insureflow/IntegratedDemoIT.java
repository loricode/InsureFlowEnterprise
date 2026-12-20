package com.insureflow;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

/**
 * La demostración integral de docs/requisitos.md (sección 9): el examen que InsureFlow tiene que aprobar al final.
 * Cada criterio lleva la regla que comprueba y, si todavía no se puede probar, el módulo que lo hará posible.
 * {@code node samples/reglas.mjs} hace el recuento.
 */
@SpringBootTest
@Import(Containers.class)
@Transactional
class IntegratedDemoIT {

    @Autowired
    JdbcClient db;

    @Test
    @Tag("T1")
    @Tag("T5")
    @Disabled("Módulo 09")
    @DisplayName("Un usuario de A pide una solicitud de B con su id correcto: 404")
    void loAjenoRespondeComoLoQueNoExiste() {
        pending();
    }

    @Test
    @Tag("T2")
    @Disabled("Módulo 03")
    @DisplayName("Un usuario de A envía el tenantId de B: recibe lo mismo que si no lo hubiera enviado")
    void elTenantIdDelNavegadorNoAutoriza() {
        pending();
    }

    @Test
    @Tag("T3")
    @DisplayName("Algo intenta enlazar un registro de A con uno de B: MySQL lo rechaza")
    void laBaseDeDatosNoEnlazaOrganizacionesDistintas() {
        assertThatThrownBy(() -> db.sql("""
                        INSERT INTO entity_memberships (tenant_id, tenant_entity_id, user_id, role)
                        VALUES (UUID_TO_BIN(?), UUID_TO_BIN(?), UUID_TO_BIN(?), 'VIEWER')""")
                .params(TenantIsolationIT.TENANT_A, TenantIsolationIT.ABC_EN_B, TenantIsolationIT.ANA).update())
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("fk_entity_memberships_entity");
    }

    @Test
    @Tag("F1")
    @Tag("F2")
    @Disabled("Módulo 08")
    @DisplayName("A modifica y publica su formulario: el de B no cambia")
    void publicarEnUnaRelacionNoCambiaLaOtra() {
        pending();
    }

    @Test
    @Tag("F3")
    @Tag("F4")
    @Disabled("Módulo 09")
    @DisplayName("Se publica la versión 2: una solicitud llenada con la 1 se ve igual que antes")
    void laSolicitudAntiguaConservaSuVersion() {
        pending();
    }

    @Test
    @Tag("T1")
    @Disabled("Módulo 09")
    @DisplayName("A y B registran una solicitud de Empresa ABC: cada aseguradora ve solo la suya")
    void laMismaEmpresaTieneSolicitudesEnLosDosContextos() {
        pending();
    }

    @Test
    @Tag("T4")
    @Disabled("Módulo 05")
    @DisplayName("Ana, consultora de Beta Logística, intenta editar un formulario de Beta: 403")
    void quienSoloConsultaNoEdita() {
        pending();
    }

    /** Quitar el @Disabled sin escribir la prueba la deja en rojo: una prueba vacía daría un verde falso. */
    private static void pending() {
        throw new AssertionError("Este criterio todavía no tiene prueba: escríbela antes de quitar @Disabled");
    }
}
