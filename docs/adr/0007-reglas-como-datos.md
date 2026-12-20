# ADR-0007 · Las reglas son datos, no código

**Estado:** aceptada · 2026-12-19 · se construye en el módulo 07

## Contexto
Cada entidad configura condiciones propias: «si el vehículo es un camión, pide la capacidad de carga». Lo más flexible sería
dejar que escriban JavaScript.

## Decisión
Las reglas se guardan como JSON con operadores y acciones de una lista cerrada (F6). Un evaluador en Java decide; otro en el
navegador da respuesta inmediata. Los dos pasan los mismos casos de prueba.

## Consecuencias
- A favor: nadie ejecuta código en el navegador de otro ni en el servidor, y una regla se puede validar antes de publicarla.
- En contra: lo que no esté en la lista no se puede expresar, y hay dos evaluadores que mantener iguales.

## Alternativa descartada
**JavaScript en un entorno aislado.** Más potente, pero obliga a confiar en ese aislamiento, y saber si un programa tiene dependencias
circulares o termina no es posible en general.
