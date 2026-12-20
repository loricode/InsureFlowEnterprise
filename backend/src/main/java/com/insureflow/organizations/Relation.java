package com.insureflow.organizations;

import java.util.UUID;

/** Una empresa, vista desde la organización que la atiende (TenantEntity). */
public record Relation(UUID tenantEntityId, String displayName, RelationStatus status) {
}
