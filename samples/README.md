# Datos y pruebas de ejemplo

## aislamiento.mjs · ¿se pueden mezclar dos organizaciones?

Habla directamente con MySQL, sin pasar por Java, e intenta tres cruces entre la Aseguradora A y la Aseguradora B. Los tres
deben terminar en `ERROR 1452`: los rechaza la clave foránea compuesta ([ADR-0003](../docs/adr/0003-tenant-id-en-las-claves.md)).

```sh
docker compose up -d --wait        # infraestructura
# arranca la API una vez: crea las tablas y los datos de demostración
node samples/aislamiento.mjs
```

No deja nada escrito: cada intento va en una transacción que se deshace. Termina con error si algún intento no es rechazado.

Los datos salen de [R__demo_dos_aseguradoras.sql](../database/demo/R__demo_dos_aseguradoras.sql):

| Organización | Entidad | Estado | Quién trabaja ahí |
|---|---|---|---|
| Aseguradora A | Empresa ABC | `ACTIVE` | Ana, `ENTITY_ADMIN` |
| Aseguradora A | Beta Logística | `ACTIVE` | Ana, `VIEWER` |
| Aseguradora B | Empresa ABC | `PENDING` | Bruno, `ANALYST` |

## reglas.mjs · ¿qué reglas tienen prueba?

Cruza las reglas de [requisitos.md](../docs/requisitos.md) con las pruebas que las llevan en su `@Tag`. Solo lee archivos: no
necesita Docker.

```sh
node samples/reglas.mjs
```

Una prueba con `@Disabled` cuenta como pendiente. Termina con error si el código o la documentación citan una regla que no existe.
Dice qué reglas **tienen** prueba, no si pasa: eso lo dice `./mvnw verify`.
