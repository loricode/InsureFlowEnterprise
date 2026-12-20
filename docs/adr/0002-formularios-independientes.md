# ADR-0002 · Formularios independientes: copia, no herencia

**Estado:** aceptada · 2026-12-19

## Contexto
Dos entidades de la misma aseguradora suelen empezar con formularios parecidos. Es tentador crear una plantilla común de la que
hereden.

## Decisión
Cada formulario pertenece a una sola relación (F1). Duplicar crea uno nuevo con ids propios (F2). No se guarda un vínculo que el
sistema use para sincronizar; el origen de la copia solo puede quedar en la auditoría.

## Consecuencias
- A favor: cambiar un formulario nunca rompe otro. Se puede razonar sobre cada uno por separado.
- En contra: corregir el mismo error en veinte formularios son veinte cambios. Se acepta a sabiendas.

## Alternativa descartada
**Plantilla maestra con excepciones.** Reduce el trabajo repetido, pero cada cambio de la plantilla obliga a preguntarse a quién
afecta, y las excepciones terminan siendo la mayoría.
