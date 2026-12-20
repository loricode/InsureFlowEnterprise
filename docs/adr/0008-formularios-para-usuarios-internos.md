# ADR-0008 · Los formularios los llenan usuarios internos

**Estado:** aceptada para la versión 1 · 2026-12-19 · cierra P1

## Contexto
El PRD habla de «usuario responsable» y de «captura de información», pero no dice quién escribe las respuestas: alguien de la
organización, o alguien de Empresa ABC desde fuera. No es un detalle de pantalla: cambia quién puede entrar.

## Decisión
En la versión 1, un formulario lo llena un usuario con sesión y membresía en la relación: el funcional que se encarga
de la información del seguro (rol analista) o el administrador de entidad.
Empresa ABC entrega sus datos como hasta ahora, y la organización los captura. Ninguna ruta de solicitudes es pública.

## Consecuencias
- A favor: toda respuesta tiene autor conocido, y vale una sola regla de acceso para leer y para escribir (T1 a T5).
- En contra: alguien de la organización sigue transcribiendo. Es el trabajo que el acceso externo quitaría después.
- Queda preparado: la solicitud guarda quién la capturó, así que más adelante ese autor puede ser externo.

## Alternativa descartada
**Un enlace público para Empresa ABC.** Necesita decidir cómo se comprueba quién lo abre, cuándo caduca, qué pasa si se reenvía, cómo
se frenan los envíos automáticos y qué archivos se aceptan de un desconocido. Es un módulo de seguridad propio, no una casilla.
