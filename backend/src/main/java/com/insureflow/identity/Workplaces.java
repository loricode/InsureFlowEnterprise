package com.insureflow.identity;

import java.util.List;
import java.util.UUID;

public interface Workplaces {

    /** Dónde trabaja esa persona dentro de esa organización. Vacío si no trabaja ahí. */
    List<Workplace> of(UUID tenantId, UUID userId);
}
