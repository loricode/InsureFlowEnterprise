-- El escenario de la primera demostración: dos aseguradoras atienden a la misma empresa.
-- Los identificadores son fijos y fáciles de reconocer: a… es de la Aseguradora A, b… de la B.
-- Se puede ejecutar varias veces (INSERT IGNORE): no duplica ni borra nada.

INSERT IGNORE INTO tenants (id, name, type) VALUES
  (UUID_TO_BIN('a0000000-0000-0000-0000-000000000001'), 'Aseguradora A', 'INSURER'),
  (UUID_TO_BIN('b0000000-0000-0000-0000-000000000001'), 'Aseguradora B', 'INSURER');

INSERT IGNORE INTO business_entities (id, country, tax_id) VALUES
  (UUID_TO_BIN('e0000000-0000-0000-0000-000000000001'), 'CO', '900000001-ABC'),
  (UUID_TO_BIN('e0000000-0000-0000-0000-000000000002'), 'CO', '900000002-BET');

-- Empresa ABC aparece dos veces: una relación por aseguradora, cada una con su propio estado
INSERT IGNORE INTO tenant_entities (id, tenant_id, entity_id, display_name, status) VALUES
  (UUID_TO_BIN('a0000000-0000-0000-0000-0000000000e1'), UUID_TO_BIN('a0000000-0000-0000-0000-000000000001'), UUID_TO_BIN('e0000000-0000-0000-0000-000000000001'), 'Empresa ABC', 'ACTIVE'),
  (UUID_TO_BIN('a0000000-0000-0000-0000-0000000000e2'), UUID_TO_BIN('a0000000-0000-0000-0000-000000000001'), UUID_TO_BIN('e0000000-0000-0000-0000-000000000002'), 'Beta Logística', 'ACTIVE'),
  (UUID_TO_BIN('b0000000-0000-0000-0000-0000000000e1'), UUID_TO_BIN('b0000000-0000-0000-0000-000000000001'), UUID_TO_BIN('e0000000-0000-0000-0000-000000000001'), 'Empresa ABC', 'PENDING');

INSERT IGNORE INTO users (id, email, full_name) VALUES
  (UUID_TO_BIN('a0000000-0000-0000-0000-0000000000f1'), 'ana@aseguradora-a.example', 'Ana (Aseguradora A)'),
  (UUID_TO_BIN('b0000000-0000-0000-0000-0000000000f1'), 'bruno@aseguradora-b.example', 'Bruno (Aseguradora B)');

INSERT IGNORE INTO tenant_memberships (tenant_id, user_id, role) VALUES
  (UUID_TO_BIN('a0000000-0000-0000-0000-000000000001'), UUID_TO_BIN('a0000000-0000-0000-0000-0000000000f1'), 'MEMBER'),
  (UUID_TO_BIN('b0000000-0000-0000-0000-000000000001'), UUID_TO_BIN('b0000000-0000-0000-0000-0000000000f1'), 'MEMBER');

-- Ana administra una entidad y solo consulta la otra: el rol depende de dónde está parada
INSERT IGNORE INTO entity_memberships (tenant_id, tenant_entity_id, user_id, role) VALUES
  (UUID_TO_BIN('a0000000-0000-0000-0000-000000000001'), UUID_TO_BIN('a0000000-0000-0000-0000-0000000000e1'), UUID_TO_BIN('a0000000-0000-0000-0000-0000000000f1'), 'ENTITY_ADMIN'),
  (UUID_TO_BIN('a0000000-0000-0000-0000-000000000001'), UUID_TO_BIN('a0000000-0000-0000-0000-0000000000e2'), UUID_TO_BIN('a0000000-0000-0000-0000-0000000000f1'), 'VIEWER'),
  (UUID_TO_BIN('b0000000-0000-0000-0000-000000000001'), UUID_TO_BIN('b0000000-0000-0000-0000-0000000000e1'), UUID_TO_BIN('b0000000-0000-0000-0000-0000000000f1'), 'ANALYST');
