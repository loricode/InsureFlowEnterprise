# InsureFlow Enterprise · Formularios dinámicos multi-tenant

Plataforma SaaS en la que aseguradoras, intermediarios y empresas de servicios atienden a varias entidades, cada una con sus
propios formularios, reglas y solicitudes. **Ninguna organización ve lo de otra.**

Proyecto del curso en video **"SaaS Multi-Tenant con IA"**.

> **Estado:** proyecto base. Funcionan la API (estado del sistema, todo lo demás cerrado), la pantalla de inicio, las tablas de
> organizaciones e identidad con su aislamiento, y la infraestructura local. Todavía no hay inicio de sesión ni formularios: se
> construyen módulo a módulo.

## Requisitos
JDK 21 · Node.js 24 LTS · Docker Desktop. Maven no hace falta: viene el *wrapper* (`mvnw`).

```sh
export JAVA_HOME="C:/Program Files/Java/jdk-21"      # Git Bash, solo esta terminal (ajusta la ruta)
setx JAVA_HOME "C:\Program Files\Java\jdk-21"        # Windows, para siempre (abre otra terminal después)
```

Los comandos son para Git Bash, macOS o Linux. En PowerShell, usa `.\mvnw.cmd` en lugar de `./mvnw`.

## Arrancar en desarrollo
```sh
docker compose up -d --wait                          # MySQL y Redis
cd backend && ./mvnw spring-boot:run                 # API → http://localhost:8095/api/system/info
cd frontend && npm install && npm start              # Web → http://localhost:4200
```

## Base de datos
Todos los scripts de SQL están en [database/](database/README.md), numerados y en orden. La API aplica lo que falta al arrancar.

```sh
docker compose run --rm flyway                       # registro: qué se aplicó, cuándo y qué falta
```

## Intentar romper el aislamiento
```sh
node samples/aislamiento.mjs                         # tres cruces entre dos aseguradoras: MySQL rechaza los tres
```

## Pruebas
```sh
cd backend && ./mvnw test                            # unitarias
cd backend && ./mvnw verify                          # + integración (MySQL y Redis desechables: necesita Docker)
cd frontend && npm test -- --watch=false             # interfaz, sin servidor
```

## Todo en Docker
```sh
docker compose --profile full up -d --build --wait   # → http://localhost:8096
docker compose --profile full down                   # apagar (los datos se conservan)
```

## Stack
Java 21 · Spring Boot 4.2 · Spring Security · Spring Modulith · Flyway · MySQL 8.4 · Redis 8 · Angular 22 · Angular Material · Tailwind 4 · Testcontainers · Docker

Planeado en los siguientes módulos: OAuth2/OIDC · Angular CDK · S3 · Claude API · Terraform · AWS · GitHub Actions

## Documentación
[Requisitos](docs/requisitos.md) · [Arquitectura](docs/arquitectura.md) · [Modelo de datos](docs/modelo-de-datos.md) · [Motor de formularios (borrador)](docs/motor-de-formularios.md) · [Decisiones (ADR)](docs/adr/) · [Ejemplos](samples/README.md)
