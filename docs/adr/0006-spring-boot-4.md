# ADR-0006 · Spring Boot 4

**Estado:** aceptada · 2026-12-19

## Contexto
El producto pide Java 21 y Spring Boot, sin decir la versión. El soporte gratuito de Spring Boot 3.5, la última rama 3, terminó el
30 de junio de 2026.

## Decisión
Spring Boot **4.2** con Java 21. Es un proyecto nuevo: no hay nada que migrar.

## Consecuencias
- A favor: recibe correcciones de seguridad, algo obligatorio si se guardan datos de otras empresas.
- En contra: muchos tutoriales son de la 3. Cambian nombres de *starters* (`starter-webmvc`), paquetes de pruebas, Jackson 3 y Testcontainers 2.

## Alternativa descartada
**Quedarse en la 3.5.** Es lo que aún usan muchas empresas, y por eso la enseña el curso IntelliOps AI. Empezar hoy un producto
sobre una rama sin soporte no se justifica.
