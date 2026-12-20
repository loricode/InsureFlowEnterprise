package com.insureflow.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import com.insureflow.Containers;
import com.insureflow.organizations.Organizations;
import com.insureflow.organizations.Relation;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

/** Dos módulos que colaboran por su puerta. Los datos son los de database/demo. */
@SpringBootTest
@Import(Containers.class)
@Transactional
class WorkplacesIT {

    static final UUID TENANT_A = UUID.fromString("a0000000-0000-0000-0000-000000000001");
    static final UUID TENANT_B = UUID.fromString("b0000000-0000-0000-0000-000000000001");
    static final UUID ABC_EN_A = UUID.fromString("a0000000-0000-0000-0000-0000000000e1");
    static final UUID ABC_EN_B = UUID.fromString("b0000000-0000-0000-0000-0000000000e1");
    static final UUID ANA = UUID.fromString("a0000000-0000-0000-0000-0000000000f1");

    @Autowired
    Workplaces workplaces;

    @Autowired
    Organizations organizations;

    @Test
    @Tag("T4")
    void anaTieneUnRolDistintoEnCadaEntidad() {
        assertThat(workplaces.of(TENANT_A, ANA))
                .extracting(Workplace::displayName, Workplace::role)
                .containsExactly(
                        tuple("Beta Logística", EntityRole.VIEWER),
                        tuple("Empresa ABC", EntityRole.ENTITY_ADMIN));
    }

    @Test
    @Tag("T1")
    void enLaOtraOrganizacionAnaNoTrabajaEnNingunSitio() {
        assertThat(workplaces.of(TENANT_B, ANA)).isEmpty();
    }

    @Test
    @Tag("T1")
    void unaRelacionAjenaNoApareceAunqueElIdSeaCorrecto() {
        assertThat(organizations.relations(TENANT_A, List.of(ABC_EN_A, ABC_EN_B)))
                .extracting(Relation::tenantEntityId)
                .containsExactly(ABC_EN_A);
    }
}
