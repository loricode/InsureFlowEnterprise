# ADR-0004 · El contexto lo resuelve el servidor

**Estado:** aceptada · 2026-12-19 · se construye en el módulo 03

## Contexto
Una persona puede pertenecer a varias organizaciones y tener un rol distinto en cada entidad. El servidor tiene que saber en
cuál está trabajando ahora.

## Decisión
La organización activa sale de la sesión autenticada. Cambiar es una petición (`/api/context/switch`) que comprueba la membresía y
queda auditada. Cualquier `tenantId` que llegue del navegador se compara con el contexto; nunca lo sustituye (T2).
Pedir algo de otra organización responde `404`, no `403` (T5).

## Consecuencias
- A favor: manipular la petición no cambia lo que se puede ver.
- En contra: dos pestañas con dos organizaciones a la vez necesitan un diseño explícito. Se resuelve en 03-02.

## Alternativa descartada
**Una cabecera `X-Tenant-Id`.** Es cómoda, pero basta olvidar una comprobación para que cualquiera elija organización.
