# InsureFlow · Base de datos

El registro de la base de datos: cada cambio de estructura es un archivo numerado, en orden, que se revisa como código. Este es el
**único** sitio donde viven los scripts de SQL; el backend los toma de aquí al construirse.

| Carpeta | Qué contiene | ¿Llega a producción? |
|---|---|---|
| `migration/` | La estructura: `V1__…`, `V2__…` Cada una se aplica una sola vez | Sí |
| `demo/` | Dos aseguradoras y la Empresa ABC: `R__…`, se repite cuando el archivo cambia | No |

## Ver el registro y aplicar los cambios
Con Docker, sin necesidad de Java:

```sh
docker compose run --rm flyway            # info: qué se aplicó, cuándo y qué falta
docker compose run --rm flyway validate   # ¿alguien cambió un script ya aplicado?
docker compose run --rm flyway migrate    # aplicar lo que falta
```

La API también aplica lo que falta al arrancar. Las dos formas usan los mismos archivos y la misma tabla de registro,
`flyway_schema_history`, que guarda versión, fecha, usuario y huella de cada script.

## Añadir un cambio
1. Crea `migration/V<siguiente>__<qué_cambia>.sql`, por ejemplo `V2__products.sql`, con un comentario que diga **por qué**.
2. **No edites uno ya aplicado**: Flyway compara su huella y se niega a seguir. Para corregirlo, escribe otro.
3. Toda tabla de negocio lleva `tenant_id` y `tenant_entity_id` en sus claves ([ADR-0003](../docs/adr/0003-tenant-id-en-las-claves.md)).
4. Una tabla nueva necesita un módulo dueño en `TableOwnershipTest`.
5. Comprueba: `cd backend && ./mvnw verify` crea una base desde cero y la prueba.

El diseño de las tablas y su porqué están en [modelo-de-datos.md](../docs/modelo-de-datos.md).
