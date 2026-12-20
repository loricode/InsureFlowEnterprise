# InsureFlow Enterprise · Motor de formularios

> **Borrador** (versión 0). Es el punto de partida para los módulos 05 a 08, no un contrato cerrado: depende de las preguntas P4
> y P6 de [requisitos.md](requisitos.md#10-preguntas-abiertas). Nada de este documento está construido todavía.

## 1. Cuatro piezas, un documento

El **diseñador** escribe una definición. El **validador** la acepta o dice qué le falta. La **versión** la congela. El **motor**
la dibuja y comprueba las respuestas. Las cuatro leen el mismo documento JSON.

```json
{
  "schemaVersion": 1,
  "steps": [
    { "id": "vehicle", "title": "El vehículo", "fields": [
      { "id": "vehicleType", "type": "SELECT", "label": "Tipo de vehículo",
        "options": [{ "value": "CAR", "label": "Automóvil" }, { "value": "TRUCK", "label": "Camión" }],
        "validations": { "required": true } },
      { "id": "cargoCapacity", "type": "NUMBER", "label": "Capacidad de carga (kg)",
        "validations": { "min": 1 } }
    ] }
  ],
  "rules": [
    { "ruleCode": "SHOW_CARGO_FIELDS",
      "condition": { "field": "vehicleType", "operator": "EQUALS", "value": "TRUCK" },
      "actions": [
        { "type": "SHOW", "target": "cargoCapacity" },
        { "type": "REQUIRED", "target": "cargoCapacity" }
      ] }
  ]
}
```

## 2. Catálogo

| Categoría | Componentes |
|---|---|
| Básicos | `TEXT`, `TEXTAREA`, `NUMBER`, `EMAIL` |
| Selección | `SELECT`, `RADIO`, `CHECKBOX`, `SWITCH` |
| Fechas | `DATE`, `DATETIME` |
| Financieros | `CURRENCY`, `PERCENTAGE` |
| Estructura | `SECTION`, `DIVIDER`, `TABS` |
| Avanzados | `TABLE`, `REPEATER`, `SUBFORM` |
| Documentos | `FILE_UPLOAD` |
| Especiales | `CALCULATED`, `READ_ONLY` |

## 3. Reglas

- **Operadores:** `EQUALS`, `NOT_EQUALS`, `GREATER_THAN`, `LESS_THAN`, `CONTAINS`, `IS_EMPTY`, `IS_NOT_EMPTY`, `IN`, `NOT_IN`, `AND`, `OR`, `NOT`.
- **Acciones:** `SHOW`, `HIDE`, `ENABLE`, `DISABLE`, `REQUIRED`, `OPTIONAL`, `SET_VALUE`, `CALCULATE`, `FILTER_OPTIONS`, `NAVIGATE_TO_STEP`.

Una regla es un **dato**, no un programa (F6). El mismo formulario se evalúa en el navegador, para responder al instante, y en
Java, para decidir. Los dos motores se prueban con **los mismos casos**, guardados en un archivo común.

## 4. Lo que hay que decidir antes de construir

| Tema | Pregunta |
|---|---|
| Campo oculto | ¿Su respuesta se borra, se conserva o se ignora al enviar? Cambia lo que recibe la aseguradora |
| Conflicto | Dos reglas, `SHOW` y `HIDE`, sobre el mismo campo a la vez: ¿error al publicar o gana la última? |
| Dinero | `CURRENCY` nunca en coma flotante. ¿La moneda es del campo o del formulario? |
| Profundidad | ¿Cuántos niveles de subformulario? «Controlada», dice el PRD, sin número |
| Cálculos | ¿Qué operaciones admite `CALCULATE`? Sin código arbitrario |

## 5. Qué comprueba el validador antes de publicar (F7)

1. La estructura cumple el JSON Schema.
2. No hay dos campos con el mismo `id`.
3. Toda regla apunta a campos y pasos que existen.
4. El operador encaja con el tipo: `GREATER_THAN` no sirve para un `EMAIL`.
5. No hay dependencias circulares entre reglas.
6. No hay acciones incompatibles con la misma condición.
