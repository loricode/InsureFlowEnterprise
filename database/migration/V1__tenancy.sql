-- Quién es quién, y quién puede ver qué. Todo lo demás de InsureFlow cuelga de estas tablas.
--
-- La idea central (ADR-0003): tenant_id viaja en todas las tablas de negocio y forma parte de las claves foráneas.
-- Así, un registro de una organización no puede apuntar a otro de una organización distinta: lo impide MySQL,
-- aunque el código Java tenga un error.

CREATE TABLE tenants (
  id          BINARY(16)   NOT NULL,
  name        VARCHAR(160) NOT NULL,
  type        VARCHAR(20)  NOT NULL,
  status      VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
  created_at  TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  CONSTRAINT ck_tenants_type   CHECK (type IN ('INSURER', 'BROKER', 'SERVICE_PROVIDER', 'ENTERPRISE')),
  CONSTRAINT ck_tenants_status CHECK (status IN ('ACTIVE', 'SUSPENDED'))
);

-- La empresa en el mundo real, una sola vez. Solo su identificación: lo que cada organización sabe de ella
-- vive en tenant_entities, porque es información privada de esa organización.
CREATE TABLE business_entities (
  id          BINARY(16)   NOT NULL,
  country     CHAR(2)      NOT NULL,
  tax_id      VARCHAR(40)  NOT NULL,
  created_at  TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  CONSTRAINT uq_business_entities_tax UNIQUE (country, tax_id)
);

-- La relación: el «expediente» que una organización abre sobre una empresa.
CREATE TABLE tenant_entities (
  id            BINARY(16)   NOT NULL,
  tenant_id     BINARY(16)   NOT NULL,
  entity_id     BINARY(16)   NOT NULL,
  display_name  VARCHAR(160) NOT NULL,
  status        VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
  created_at    TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  -- Parece redundante (id ya es único), pero es lo que permite que otras tablas apunten a la pareja completa
  CONSTRAINT uq_tenant_entities_scope  UNIQUE (tenant_id, id),
  CONSTRAINT uq_tenant_entities_entity UNIQUE (tenant_id, entity_id),
  CONSTRAINT fk_tenant_entities_tenant FOREIGN KEY (tenant_id) REFERENCES tenants (id),
  CONSTRAINT fk_tenant_entities_entity FOREIGN KEY (entity_id) REFERENCES business_entities (id),
  CONSTRAINT ck_tenant_entities_status CHECK (status IN ('PENDING', 'ACTIVE', 'SUSPENDED', 'TERMINATED'))
);

CREATE TABLE users (
  id          BINARY(16)   NOT NULL,
  email       VARCHAR(254) NOT NULL,
  full_name   VARCHAR(160) NOT NULL,
  created_at  TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (id),
  CONSTRAINT uq_users_email UNIQUE (email)
);

-- Pertenecer a una organización. El rol está aquí y no en users: nadie tiene un rol «global».
CREATE TABLE tenant_memberships (
  tenant_id   BINARY(16)   NOT NULL,
  user_id     BINARY(16)   NOT NULL,
  role        VARCHAR(30)  NOT NULL,
  created_at  TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (tenant_id, user_id),
  CONSTRAINT fk_tenant_memberships_tenant FOREIGN KEY (tenant_id) REFERENCES tenants (id),
  CONSTRAINT fk_tenant_memberships_user   FOREIGN KEY (user_id)   REFERENCES users (id),
  CONSTRAINT ck_tenant_memberships_role   CHECK (role IN ('TENANT_ADMIN', 'MEMBER'))
);

-- Trabajar con una entidad concreta, con un rol propio en ella.
CREATE TABLE entity_memberships (
  tenant_id         BINARY(16)   NOT NULL,
  tenant_entity_id  BINARY(16)   NOT NULL,
  user_id           BINARY(16)   NOT NULL,
  role              VARCHAR(30)  NOT NULL,
  created_at        TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  PRIMARY KEY (tenant_entity_id, user_id),
  -- Las dos claves comparten tenant_id: la entidad y la persona tienen que ser de la misma organización
  CONSTRAINT fk_entity_memberships_entity FOREIGN KEY (tenant_id, tenant_entity_id) REFERENCES tenant_entities (tenant_id, id),
  CONSTRAINT fk_entity_memberships_member FOREIGN KEY (tenant_id, user_id)          REFERENCES tenant_memberships (tenant_id, user_id),
  CONSTRAINT ck_entity_memberships_role   CHECK (role IN ('ENTITY_ADMIN', 'ANALYST', 'VIEWER'))
);
