# ADR-0003 · La organización forma parte de las claves foráneas

**Estado:** aceptada · 2026-12-19

## Contexto
Todas las organizaciones comparten base de datos y tablas. Un `WHERE tenant_id = ?` olvidado es una fuga de datos. Además, MySQL
no tiene seguridad por fila.

## Decisión
`tenant_id` (y `tenant_entity_id` donde corresponda) va en **todas** las tablas de negocio, aunque se pueda deducir, y las claves
foráneas lo incluyen: `(tenant_id, tenant_entity_id) → tenant_entities (tenant_id, id)`.

## Consecuencias
- A favor: la base rechaza un enlace entre dos organizaciones aunque el código se equivoque.
- En contra: más columnas, y un índice único adicional por tabla.
- **No cubre las lecturas.** Un `SELECT` sin filtro sigue devolviendo todo: eso lo cubren el contexto, los repositorios y las pruebas de
  acceso cruzado.

## Alternativas descartadas
- **Una base por organización.** El aislamiento más fuerte, pero con cientos de clientes son cientos de migraciones y conexiones.
  Puede ofrecerse más adelante a un cliente que lo exija.
- **PostgreSQL con seguridad por fila.** Cubriría también las lecturas. El producto ya decidió MySQL; queda escrito lo que cuesta.

## Cómo se comprueba
`TenantIsolationIT` y `node samples/aislamiento.mjs`.
