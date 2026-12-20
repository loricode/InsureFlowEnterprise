package com.insureflow.identity;

import java.util.UUID;

/** Un lugar donde una persona trabaja, con el rol que tiene ahí (T4). */
public record Workplace(UUID tenantEntityId, String displayName, EntityRole role) {
}
