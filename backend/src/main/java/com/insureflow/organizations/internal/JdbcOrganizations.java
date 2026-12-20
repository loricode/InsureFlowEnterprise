package com.insureflow.organizations.internal;

import com.insureflow.organizations.Organizations;
import com.insureflow.organizations.Relation;
import com.insureflow.organizations.RelationStatus;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

// Sin «public»: desde otro paquete, ni siquiera compila
@Repository
class JdbcOrganizations implements Organizations {

    private final JdbcClient db;

    JdbcOrganizations(JdbcClient db) {
        this.db = db;
    }

    @Override
    public List<Relation> relations(UUID tenantId, Collection<UUID> tenantEntityIds) {
        if (tenantEntityIds.isEmpty()) {
            return List.of(); // «IN ()» no es SQL válido
        }
        String ids = String.join(", ", Collections.nCopies(tenantEntityIds.size(), "UUID_TO_BIN(?)"));
        return db.sql("""
                        SELECT BIN_TO_UUID(id) AS id, display_name, status
                        FROM tenant_entities
                        WHERE tenant_id = UUID_TO_BIN(?) AND id IN (%s)
                        ORDER BY display_name""".formatted(ids))
                .param(tenantId.toString())
                .params(tenantEntityIds.stream().map(UUID::toString).toList())
                .query((row, n) -> new Relation(UUID.fromString(row.getString("id")), row.getString("display_name"),
                        RelationStatus.valueOf(row.getString("status"))))
                .list();
    }
}
