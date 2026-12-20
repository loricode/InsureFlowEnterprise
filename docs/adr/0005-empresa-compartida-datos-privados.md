# ADR-0005 · La empresa se comparte; lo que se sabe de ella, no

**Estado:** aceptada · 2026-12-19

## Contexto
Empresa ABC puede ser cliente de dos aseguradoras. Guardarla dos veces impide saber que es la misma; guardarla una vez con todos
sus datos hace que una aseguradora vea, o cambie, lo que escribió la otra.

## Decisión
`business_entities` guarda solo país e identificación tributaria. Nombre visible, contactos y estado van en `tenant_entities`.
Al asociar una empresa, la respuesta es la misma exista o no de antes (T9).

## Consecuencias
- A favor: ninguna organización descubre con quién más trabaja su cliente.
- En contra: el nombre puede escribirse distinto en cada organización. Es correcto: es su dato.

## Alternativa descartada
**Una ficha global con nombre y contactos.** El primero que la registra decide por todos, y editarla es escribir en los datos de otro.
