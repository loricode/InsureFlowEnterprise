package com.insureflow;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/** Las paredes de ADR-0001: nadie usa lo interno de otro módulo, no hay ciclos y cada uno depende solo de lo que declara. */
class ModularityTest {

    @Test
    void losModulosRespetanSusLimites() {
        ApplicationModules.of(InsureFlowApplication.class).verify();
    }
}
