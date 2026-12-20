package com.insureflow.identity.internal;

import com.insureflow.identity.EntityRole;
import com.insureflow.identity.Workplace;
import com.insureflow.identity.Workplaces;
import com.insureflow.organizations.Organizations;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class JdbcWorkplaces implements Workplaces {

    private final JdbcClient db;
    private final Organizations organizations;

    JdbcWorkplaces(JdbcClient db, Organizations organizations) {
        this.db = db;
        this.organizations = organizations;
    }

    @Override
    public List<Workplace> of(UUID tenantId, UUID userId) {
        Map<UUID, EntityRole> roles = new HashMap<>();
        db.sql("""
                        SELECT BIN_TO_UUID(tenant_entity_id) AS id, role
                        FROM entity_memberships
                        WHERE tenant_id = UUID_TO_BIN(?) AND user_id = UUID_TO_BIN(?)""")
                .params(tenantId.toString(), userId.toString())
                .query(row -> {
                    roles.put(UUID.fromString(row.getString("id")), EntityRole.valueOf(row.getString("role")));
                });

        // El nombre es de Organizaciones: se le pide. Un JOIN ahorraría esta consulta y ataría los dos módulos (ADR-0001)
        return organizations.relations(tenantId, roles.keySet()).stream()
                .map(r -> new Workplace(r.tenantEntityId(), r.displayName(), roles.get(r.tenantEntityId())))
                .toList();
    }
}
