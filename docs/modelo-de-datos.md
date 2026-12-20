# InsureFlow Enterprise · Modelo de datos

> Versión 1. Las tablas de la sección 1 **existen** ([V1__tenancy.sql](../database/migration/V1__tenancy.sql))
> y están probadas. Las de la sección 3 son **diseño**: cada una se crea en su módulo, con su migración.

## 1. Organizaciones e identidad (existe)

```mermaid
erDiagram
    TENANTS ||--o{ TENANT_ENTITIES : atiende
    BUSINESS_ENTITIES ||--o{ TENANT_ENTITIES : "es atendida"
    TENANTS ||--o{ TENANT_MEMBERSHIPS : tiene
    USERS ||--o{ TENANT_MEMBERSHIPS : pertenece
    TENANT_ENTITIES ||--o{ ENTITY_MEMBERSHIPS : autoriza
    TENANT_MEMBERSHIPS ||--o{ ENTITY_MEMBERSHIPS : habilita
```

| Tabla | Qué guarda | Clave importante |
|---|---|---|
| `tenants` | Organización, tipo y estado | `id` |
| `business_entities` | La empresa real: país e identificación tributaria. **Nada más** | `UNIQUE (country, tax_id)` |
| `tenant_entities` | La relación: nombre visible y estado | `UNIQUE (tenant_id, id)`, `UNIQUE (tenant_id, entity_id)` |
| `users` | La persona. Sin rol | `UNIQUE (email)` |
| `tenant_memberships` | Pertenecer a una organización, con rol | `PRIMARY KEY (tenant_id, user_id)` |
| `entity_memberships` | Trabajar en una relación, con rol propio | dos claves foráneas que comparten `tenant_id` |

## 2. Por qué no se pueden mezclar dos organizaciones

```
entity_memberships (tenant_id, tenant_entity_id) → tenant_entities    (tenant_id, id)
entity_memberships (tenant_id, user_id)          → tenant_memberships (tenant_id, user_id)
```

Las dos flechas comparten **la misma columna** `tenant_id`. Para autorizar a Ana en una relación, la relación y la membresía de
Ana tienen que ser de la misma organización. No existe un valor de `tenant_id` que permita cruzarlas.

`UNIQUE (tenant_id, id)` parece redundante, porque `id` ya es único. Existe para que otras tablas puedan apuntar a la pareja.

Compruébalo: `node samples/aislamiento.mjs` (tres intentos directos en MySQL) y `TenantIsolationIT`.

## 3. Formularios y solicitudes (diseño)

```mermaid
erDiagram
    TENANT_ENTITIES ||--o{ PRODUCTS : ofrece
    PRODUCTS ||--o{ FORM_DEFINITIONS : usa
    FORM_DEFINITIONS ||--o{ FORM_VERSIONS : versiona
    FORM_VERSIONS ||--o{ FORM_SUBMISSIONS : "se llena con"
    FORM_SUBMISSIONS ||--o{ SUBMISSION_DOCUMENTS : adjunta
    TENANT_ENTITIES ||--o{ AUDIT_EVENTS : registra
```

Todas llevan `tenant_id` y `tenant_entity_id`, con esta receta:

```sql
CONSTRAINT uq_hijo_scope UNIQUE (tenant_id, tenant_entity_id, id),
CONSTRAINT fk_hijo_padre FOREIGN KEY (tenant_id, tenant_entity_id, padre_id)
                         REFERENCES padre (tenant_id, tenant_entity_id, id)
```

Pasos, campos y reglas no aparecen como tablas porque P4 sigue abierta (ver [requisitos](requisitos.md#10-preguntas-abiertas)).
`audit_events` necesitará admitir hechos de la plataforma, que no tienen relación: se decide en el módulo 09.

## 4. Convenciones

- **Ids** `BINARY(16)`: un UUID ocupa 16 bytes en lugar de 36. La aplicación los generará en la versión 7, que respeta el orden de llegada.
- **Un id difícil de adivinar no es seguridad.** Aparece en URL, correos y registros. Lo que protege es la regla T1.
- **Fechas** en UTC, `TIMESTAMP(6)`. `TIMESTAMP` de MySQL termina en 2038: las fechas de negocio lejanas (vigencias) irán en `DATE` o `DATETIME`.
- **Enumerados** en `VARCHAR` con `CHECK`, no `ENUM`: añadir un valor es una migración normal y Oracle también lo entiende.
- **Migraciones** con Flyway, en su propio proyecto: [database/](../database/README.md). Una migración publicada no se edita: se escribe otra.
- **Datos de demostración** en `database/demo`, fuera de las migraciones: producción arranca con `FLYWAY_LOCATIONS=classpath:db/migration`.
