# InsureFlow Enterprise · instrucciones para Claude Code

Proyecto del curso en video "SaaS Multi-Tenant con IA". El plan y el backlog están en SPEC.md (solo en local: no va en Git); los requisitos, en docs/requisitos.md; la arquitectura, en docs/arquitectura.md; las tablas, en docs/modelo-de-datos.md, y cada decisión, en docs/adr/.

## Estructura
- `backend/` · Java 21, Spring Boot 4.2, monolito modular en `com.insureflow`. Hoy existen `shared` y una primera parte de `organizations` e `identity`; cada módulo entra en el video que lo construye.
- `database/` · todos los scripts de SQL (Flyway). Único sitio: el backend los empaqueta desde ahí (ver database/README.md).
- `frontend/` · Angular 22 (señales, sin Zone.js) + Angular Material + Tailwind 4.
- `docker-compose.yml` · infraestructura siempre; el perfil `full` añade la API y la web.
- `samples/` · pruebas que el estudiante repite a mano (ver samples/README.md).
- `videos/` · motor, guiones y videos del curso (ver videos/LEEME.md). Solo en local: no va en Git.

## Comandos
- El JDK 21 debe estar en `JAVA_HOME` (en este equipo: `C:\Program Files\Java\jdk-21.0.12.1`; el `java` del PATH puede ser otro).
- Infraestructura: `docker compose up -d --wait`
- Registro de la base de datos: `docker compose run --rm flyway` (`info`; también `validate` y `migrate`)
- API: `cd backend && ./mvnw spring-boot:run` → http://localhost:8095/api/system/info
- Pruebas unitarias: `cd backend && ./mvnw test` · todas, con Testcontainers: `./mvnw verify` (Docker encendido)
- Frontend: `cd frontend && npm start` → http://localhost:4200 · pruebas: `npm test -- --watch=false`
- Aislamiento a mano: `node samples/aislamiento.mjs` · reglas y sus pruebas: `node samples/reglas.mjs`
- Todo en Docker: `docker compose --profile full up -d --build --wait` → http://localhost:8096

## Puertos
MySQL **3307** · Redis **6380** · API 8095 · web 8096 / 4200

## Aislamiento (lo primero)
- Toda tabla de negocio lleva `tenant_id` y `tenant_entity_id`, y sus claves foráneas los incluyen (ADR-0003; receta en docs/modelo-de-datos.md).
- Toda consulta de negocio filtra por organización y relación. Buscar solo por id es un error aunque «ya se haya comprobado antes» (T1).
- El `tenantId` que llega del navegador nunca autoriza: la organización sale del contexto (T2, ADR-0004).
- Cada recurso nuevo lleva su prueba de acceso cruzado: un usuario de A pide lo de B y recibe `404` (T5).
- Claves de caché, rutas de archivo y exportaciones incluyen organización y relación (T6).
- Las rutas nacen cerradas. Abrir una en `SecurityConfig.PUBLIC` necesita una razón escrita.

## Reglas
- Código y nombres de tipos en inglés; pruebas, comentarios, mensajes al usuario y documentación en español.
- `-Xlint:all -Werror`: las advertencias se corrigen, no se silencian.
- Las reglas se citan por su código (T1, F3, A2). Nunca inventes una: si falta, está en «Preguntas abiertas» de docs/requisitos.md o hay que añadirla ahí y preguntar.
- Los errores de la API son `ProblemDetail`, en español, para quien la usa. Nunca muestran la excepción ni dicen si algo ajeno existe (T5).
- Cada prueba de una regla lleva su `@Tag("T1")`. Los criterios de `IntegratedDemoIT` pierden su `@Disabled` cuando se escriben, nunca antes.
- Módulos (ADR-0001): lo público, en la raíz del paquete; lo demás, en `internal` y sin `public`. `package-info.java` declara de quién depende.
- Nada de `JOIN` con tablas de otro módulo: se le piden los datos por su interfaz. Toda tabla nueva entra en `TableOwnershipTest.OWNERS`.
- El SQL de estructura va en `database/migration`, nunca en el backend. Una migración de Flyway ya publicada no se edita: se escribe otra.
- Los formularios se copian, no se heredan (ADR-0002). Sus reglas son datos: nada de `eval` ni código guardado (ADR-0007).
- La IA propone y una persona aprueba: ningún código aplica ni publica una sugerencia solo (A1).
- Una decisión de arquitectura nueva lleva su ADR, con la alternativa descartada y lo que cuesta.
- Las pruebas de integración terminan en `IT` y usan las mismas imágenes que `docker-compose.yml`. Nada de H2.
- Angular Material pone los componentes; Tailwind, solo la disposición.
- Cada cambio de comportamiento lleva prueba. Explica el porqué de cada decisión: el código se enseña en video.
- En los guiones, las salidas de terminal y las capturas son reales; lo que aún no existe se presenta como diseño.
