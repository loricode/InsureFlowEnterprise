# InsureFlow Enterprise · Arquitectura

> Versión 1. Dice **cómo** se reparte el trabajo. El **qué** está en [requisitos.md](requisitos.md); las tablas, en
> [modelo-de-datos.md](modelo-de-datos.md), y el **porqué** de cada decisión, en [adr/](adr/).
> **Hoy existen** `shared` y una primera parte de `organizations` e `identity`: sus tablas y una lectura cada uno. El resto es diseño hasta su módulo.

## 1. Vista general

```mermaid
flowchart LR
  U[Navegador · Angular] -- HTTPS · REST --> API
  subgraph API[Una aplicación · Java 21 + Spring Boot]
    direction TB
    CTX[Contexto: quién, en qué organización y con qué permisos] --> MOD[Módulos de negocio]
  end
  API --> DB[(MySQL)]
  API --> R[(Redis · caché)]
  API --> S[(S3 · documentos)]
  API --> IA[Claude API]
```

Es un **monolito modular** ([ADR-0001](adr/0001-monolito-modular.md)): un despliegue, una base, módulos con límites que se comprueban.

## 2. Módulos

Cada módulo se explica con una frase. Nadie lee las tablas de otro: se pide por su interfaz pública o se escucha su evento.
Lo público está en la raíz del paquete; lo demás, en `internal`. Lo comprueban `ModularityTest` y `TableOwnershipTest` (ADR-0001).

| Paquete `com.insureflow.` | Su única responsabilidad | Tablas propias | Módulo |
|---|---|---|---|
| `organizations` | Qué organizaciones existen y a qué entidades atienden | `tenants`, `business_entities`, `tenant_entities` | 03 |
| `identity` | Quién eres, dónde estás trabajando y qué puedes hacer | `users`, `tenant_memberships`, `entity_memberships` | 03 |
| `platform` | Planes, límites y estado de las organizaciones | por definir (P7) | 03 |
| `products` | Qué ofrece cada relación | productos | 04 |
| `formdesigner` | Editar el borrador de un formulario | formularios | 05 |
| `formruntime` | Entregar un formulario publicado y recibir respuestas | — | 06 |
| `rulesengine` | Evaluar reglas declarativas. Java puro, sin base de datos | — | 07 |
| `versioning` | Publicar, comparar y proteger versiones | versiones | 08 |
| `submissions` | El recorrido de una solicitud | solicitudes | 09 |
| `documents` | Guardar archivos y decidir quién los descarga | documentos | 09 |
| `audit` | Registrar quién hizo qué | eventos de auditoría | 09 |
| `aiassistant` | Proponer, nunca aplicar | — | 10 |
| `shared` | Contexto, seguridad y errores comunes | — | 00 |

## 3. Cómo se protege una petición

Cuatro barreras. Cada una supone que la anterior puede fallar.

| # | Barrera | Qué detiene | Estado |
|---|---|---|---|
| 1 | **Puerta cerrada por defecto.** Una ruta nueva nace protegida | Una ruta que alguien olvidó proteger | ✅ |
| 2 | **Contexto del servidor.** La organización activa sale de la sesión y se comprueba la pertenencia ([ADR-0004](adr/0004-contexto-resuelto-en-el-servidor.md)) | Un `tenantId` manipulado en el navegador | 03 |
| 3 | **Consultas con alcance.** Todo repositorio filtra por organización y relación | Adivinar el id de un registro ajeno | 03 |
| 4 | **Claves foráneas compuestas** ([ADR-0003](adr/0003-tenant-id-en-las-claves.md)) | Un error del código que enlaza registros de dos organizaciones | ✅ |

La barrera 4 impide **enlazar** registros de dos organizaciones, pero no impide **leerlos**: MySQL no tiene seguridad por
fila, como PostgreSQL. Por eso la 3 lleva pruebas de acceso cruzado por cada recurso nuevo.

## 4. Contexto

```
userId · tenantId · tenantEntityId · roles · permissions
```

`POST /api/context/switch` pide cambiar; el servidor comprueba la membresía y responde con un contexto nuevo. Un id de entidad
en la URL elige **qué** se pide; nunca concede permiso para verlo.

## 5. API

| Método | Ruta | Función | Módulo |
|---|---|---|---|
| GET | `/api/system/info` | Nombre, versión y entorno | ✅ 00 |
| POST | `/api/platform/tenants` | Crear organización | 03 |
| GET | `/api/tenants/me` | Organización actual | 03 |
| GET, POST | `/api/tenants/{id}/entities` | Consultar y asociar entidades | 03 |
| GET | `/api/context/current` | Contexto actual | 03 |
| POST | `/api/context/switch` | Cambiar de contexto | 03 |
| POST | `/api/entities/{id}/products` | Crear producto | 04 |
| GET, POST | `/api/entities/{id}/forms` | Listar y crear formularios | 05 |
| POST | `/api/forms/{id}/versions` | Crear versión | 08 |
| POST | `/api/forms/{id}/validate` | Validar la definición | 05 |
| POST | `/api/forms/{id}/publish` | Publicar | 08 |
| GET | `/api/runtime/forms/{code}` | Formulario publicado | 06 |
| POST | `/api/submissions` | Iniciar solicitud | 06 |
| PUT | `/api/submissions/{id}/answers` | Guardar respuestas | 06 |
| POST | `/api/submissions/{id}/submit` | Enviar | 06 |

Errores en formato `ProblemDetail`, en español y sin la excepción; el `401` ya lo cumple y es idéntico exista o no la ruta. En estas rutas, `{id}` de entidad es el de la **relación** (`tenantEntityId`), no el de la empresa.

## 6. Qué pasa si algo se cae

| Se cae | Se nota en | Sigue funcionando |
|---|---|---|
| MySQL | La salud responde 503 en unos 2 s y nombra la pieza | La API contesta; no hay datos |
| Redis | Los formularios se leen de MySQL, más despacio (diseño, módulo 06) | Todo |
| S3 | No se suben ni descargan documentos (diseño, módulo 09) | Formularios y solicitudes |
| Claude API | No hay sugerencias (regla A4; diseño, módulo 10) | El diseñador |
