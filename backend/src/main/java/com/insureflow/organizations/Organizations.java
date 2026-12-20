package com.insureflow.organizations;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/** La recepción del módulo: lo único que los demás pueden usar. */
public interface Organizations {

    /** Las relaciones pedidas que sean de esa organización. Las ajenas no aparecen, ni siquiera como error (T1, T5). */
    List<Relation> relations(UUID tenantId, Collection<UUID> tenantEntityIds);
}
