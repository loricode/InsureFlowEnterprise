# ADR-0001 · Un monolito modular

**Estado:** aceptada · 2026-12-19

## Contexto
InsureFlow tiene más de diez módulos, pero un solo equipo y ningún cliente todavía. Publicar un formulario toca el diseñador,
las versiones y la auditoría: debe ocurrir todo o nada.

## Decisión
Una aplicación y una base de datos, divididas en módulos. Cada módulo es dueño de sus tablas y los demás lo usan por su interfaz
pública o por sus eventos. Tres paredes lo comprueban en cada construcción:

| Pared | Detiene | No ve |
|---|---|---|
| El compilador: lo interno no es `public` | Usar una clase interna desde otro paquete | Que alguien la haga pública |
| `ModularityTest` (Spring Modulith) | Usar lo interno, ciclos y dependencias sin declarar en `package-info.java` | El SQL: para Java es un texto |
| `TableOwnershipTest` | Consultar la tabla de otro módulo; crear una tabla sin dueño | Un nombre de tabla armado a pedazos |

**Las claves foráneas sí cruzan módulos**, a propósito: son la barrera que impide mezclar organizaciones (T3, [ADR-0003](0003-tenant-id-en-las-claves.md)).

## Consecuencias
- A favor: una transacción de verdad, un despliegue y una sola cosa que depurar.
- En contra: se escala entero, y un módulo que agota la memoria afecta a todos.
- En contra: reunir datos de dos módulos cuesta una consulta más que un `JOIN`.
- En contra: las claves foráneas compartidas harán más difícil sacar un módulo a su propia base.
- Los límites dejan abierta la puerta: un módulo puede salir a su propio servicio si un día hay una razón medida.

## Alternativa descartada
**Microservicios desde el primer día.** Cada llamada entre módulos pasaría a ser una llamada de red que puede fallar, y el
aislamiento entre organizaciones habría que repetirlo en cada servicio.
