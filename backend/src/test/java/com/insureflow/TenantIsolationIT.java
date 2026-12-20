package com.insureflow;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

/**
 * La última barrera: aunque el código Java se equivoque, la base de datos no mezcla organizaciones (reglas T3 y T4).
 * Los datos son los de database/demo: la Aseguradora A y la B atienden a la misma Empresa ABC.
 */
@SpringBootTest
@Import(Containers.class)
@Transactional // cada prueba deshace lo que escribió
class TenantIsolationIT {

    static final String TENANT_A = "a0000000-0000-0000-0000-000000000001";
    static final String TENANT_B = "b0000000-0000-0000-0000-000000000001";
    static final String ABC_EN_A = "a0000000-0000-0000-0000-0000000000e1";
    static final String ABC_EN_B = "b0000000-0000-0000-0000-0000000000e1";
    static final String EMPRESA_ABC = "e0000000-0000-0000-0000-000000000001";
    static final String ANA = "a0000000-0000-0000-0000-0000000000f1";
    static final String BRUNO = "b0000000-0000-0000-0000-0000000000f1";

    @Autowired
    JdbcClient db;

    @Test
    void lasDosAseguradorasAtiendenALaMismaEmpresaConRelacionesDistintas() {
        var estados = db.sql("SELECT status FROM tenant_entities WHERE entity_id = UUID_TO_BIN(?) ORDER BY status")
                .param(EMPRESA_ABC).query(String.class).list();

        assertThat(estados).containsExactly("ACTIVE", "PENDING");
    }

    @Test
    @Tag("T4")
    void elRolDeUnaPersonaDependeDeLaEntidad() {
        var roles = db.sql("SELECT role FROM entity_memberships WHERE user_id = UUID_TO_BIN(?) ORDER BY role")
                .param(ANA).query(String.class).list();

        assertThat(roles).containsExactly("ENTITY_ADMIN", "VIEWER");
    }

    @Test
    @Tag("T3")
    void anaNoPuedeEntrarEnLaRelacionDeLaOtraAseguradoraConSuPropiaOrganizacion() {
        assertThatThrownBy(() -> autorizar(TENANT_A, ABC_EN_B, ANA))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("fk_entity_memberships_entity");
    }

    @Test
    @Tag("T3")
    void niDiciendoQueEsDeLaOtraOrganizacion() {
        assertThatThrownBy(() -> autorizar(TENANT_B, ABC_EN_B, ANA))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("fk_entity_memberships_member");
    }

    @Test
    @Tag("T3")
    void unaPersonaDeFueraNoEntraEnUnaRelacionAjena() {
        assertThatThrownBy(() -> autorizar(TENANT_A, ABC_EN_A, BRUNO))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("fk_entity_memberships_member");
    }

    @Test
    @Tag("T3")
    void unaRelacionNoSePuedeMudarDeOrganizacion() {
        assertThatThrownBy(() -> db.sql("UPDATE tenant_entities SET tenant_id = UUID_TO_BIN(?) WHERE id = UUID_TO_BIN(?)")
                .params(TENANT_B, "a0000000-0000-0000-0000-0000000000e2").update())
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private void autorizar(String tenant, String tenantEntity, String user) {
        db.sql("INSERT INTO entity_memberships (tenant_id, tenant_entity_id, user_id, role) "
                        + "VALUES (UUID_TO_BIN(?), UUID_TO_BIN(?), UUID_TO_BIN(?), 'VIEWER')")
                .params(tenant, tenantEntity, user).update();
    }
}
