# InsureFlow Enterprise · Requisitos

> Versión 2. Describe **qué** debe hacer la plataforma, no **cómo**. Sale del PRD del producto.
> Cada regla tiene un código (T1, F3…) para citarla en pruebas, commits y videos.
> Lo que el PRD no decide está en la [sección 10](#10-preguntas-abiertas): no se resuelve por nuestra cuenta.

## 1. El producto

InsureFlow es una plataforma SaaS multi-tenant. Aseguradoras, intermediarios y empresas de servicios administran varias
entidades, construyen formularios dinámicos independientes, configuran reglas de negocio y gestionan solicitudes con
aislamiento, auditoría y trazabilidad.

Dos decisiones son la base de todo:

| Decisión | Valor | Qué significa |
|---|---|---|
| Modelo comercial | `BOTH` | La contratan aseguradoras y también empresas que atienden a varias entidades |
| Formularios | `INDEPENDENT` | Cada entidad tiene los suyos. No hereda de otra entidad ni de su organización |

## 2. Vocabulario

| Término | Qué es | Ejemplo |
|---|---|---|
| **Tenant** | Organización que contrata InsureFlow | Aseguradora A |
| **Entity** | Empresa del mundo real | Empresa ABC |
| **TenantEntity** | La relación entre las dos. **Aquí viven los formularios y los datos** | Empresa ABC, atendida por la Aseguradora A |

Tipos de tenant: `INSURER`, `BROKER`, `SERVICE_PROVIDER` y `ENTERPRISE`. El tipo cambia las funciones disponibles, nunca el aislamiento.

## 3. Actores

| Actor | Qué hace |
|---|---|
| **Administrador de plataforma** | Registra, activa y suspende organizaciones; define planes. **No ve documentos de los clientes** |
| **Administrador de organización** | Gestiona usuarios, entidades y configuración de su organización |
| **Administrador de entidad** | Gestiona productos y formularios de una relación |
| **Analista** | El funcional de la organización: llena la información del seguro en los formularios y revisa solicitudes |
| **Consultor** | Solo lee |

Empresa ABC **no** tiene usuarios en la versión 1: los formularios los llena la organización ([ADR-0008](adr/0008-formularios-para-usuarios-internos.md)).

## 4. Dominios funcionales

| Código | Dominio | Entrega | Módulo del curso |
|---|---|---|---|
| INS-01 | Administración de la plataforma | 1 | 03 |
| INS-02 | Administración de organizaciones | 1 | 03 |
| INS-03 | Administración de entidades | 1 | 03 |
| INS-04 | Identidad y acceso | 1 | 03 |
| INS-05 | Productos | 2 | 04 |
| INS-06 | Diseñador de formularios | 3 | 05 |
| INS-07 | Motor de reglas | 5 | 07 |
| INS-08 | Ejecución de formularios | 4 | 06 |
| INS-09 | Solicitudes | 7 | 09 |
| INS-10 | Versiones, auditoría e IA | 6 y 8 | 08, 09 y 10 |

## 5. Reglas de aislamiento

En las tablas de reglas, «Módulo» es el que la construye. Qué reglas tienen ya su prueba lo dice `node samples/reglas.mjs`.

| Código | Regla | Módulo |
|---|---|---|
| **T1** | Ninguna consulta de negocio depende solo del id del registro: también comprueba su organización y su relación | 03 |
| **T2** | Un `tenantId` enviado por el navegador (URL, cuerpo o cabecera) **nunca** es prueba de autorización | 03 |
| **T3** | Un registro no puede apuntar a otro de una organización distinta. Lo impide la base de datos, no solo el código | 00 |
| **T4** | El rol no es global: depende de la organización y de la entidad | 03 |
| **T5** | Pedir algo ajeno responde igual que pedir algo que no existe (`404`): la respuesta no revela que existe | 03 |
| **T6** | Toda clave de caché, ruta de archivo y exportación incluye organización y relación | 06 |
| **T7** | El acceso excepcional de un administrador de plataforma requiere autorización y queda auditado | 09 |
| **T8** | Cambiar de organización es una operación del servidor, validada y auditada. No es un filtro de la pantalla | 03 |
| **T9** | Asociar una empresa que ya existe no revela qué otras organizaciones la atienden | 03 |

## 6. Reglas de los formularios

| Código | Regla | Módulo |
|---|---|---|
| **F1** | Un formulario pertenece a una sola relación. No hay herencia ni plantillas obligatorias | 05 |
| **F2** | Duplicar crea una copia con identificadores propios. Cambiar el original no cambia la copia, ni al revés | 05 |
| **F3** | Una versión publicada no se modifica: se crea otra | 08 |
| **F4** | Una solicitud guarda la versión exacta con la que se llenó, y se sigue viendo con ella | 09 |
| **F5** | El identificador técnico de un campo no cambia nunca, aunque cambie su etiqueta | 05 |
| **F6** | Las reglas son declarativas. No se guarda ni se ejecuta código dentro de un formulario | 05 |
| **F7** | No se publica con referencias a campos inexistentes, dependencias circulares o reglas incompatibles | 07 |
| **F8** | El servidor vuelve a validar las respuestas. La validación del navegador es comodidad, no seguridad | 06 |

## 7. Estados

```
Relación:   PENDING → ACTIVE → SUSPENDED → TERMINATED

Solicitud:  DRAFT → IN_PROGRESS → SUBMITTED → UNDER_REVIEW → APPROVED
                                                           → REJECTED
```

No hay saltos fuera de estas flechas. Cada cambio guarda quién, cuándo y por qué.

## 8. Reglas de la IA

| Código | Regla | Módulo |
|---|---|---|
| **A1** | La IA propone; una persona aprueba. Ninguna sugerencia se aplica ni se publica sola | 10 |
| **A2** | Lo que propone pasa por el mismo validador que lo que escribe una persona (F5, F6 y F7) | 10 |
| **A3** | La IA solo recibe datos de la relación activa, y nunca respuestas de solicitudes para diseñar formularios | 10 |
| **A4** | Si la IA falla o tarda, el diseñador sigue funcionando | 10 |

A2 a A4 concretan el requisito del PRD («validación y aprobación humana»).

## 9. Criterios de aceptación: la demostración integral

Dos aseguradoras atienden a Empresa ABC. A tiene un formulario de 5 pasos; B, uno de 3. Cada criterio es una prueba de
[IntegratedDemoIT](../backend/src/test/java/com/insureflow/IntegratedDemoIT.java); las que aún no se pueden probar dicen qué módulo las espera.

- **Dado** un usuario de A, **cuando** pide una solicitud de B con su id correcto, **entonces** recibe `404`.
- **Dado** un usuario de A, **cuando** envía el `tenantId` de B, **entonces** recibe lo mismo que si no lo hubiera enviado.
- **Dado** un registro de A, **cuando** algo intenta enlazarlo con uno de B, **entonces** MySQL lo rechaza.
- **Dado** el formulario de A, **cuando** A lo modifica y lo publica, **entonces** el de B no cambia.
- **Dada** una solicitud llenada con la versión 1, **cuando** se publica la 2, **entonces** la solicitud se ve igual que antes.
- **Dada** Empresa ABC, **cuando** A y B registran una solicitud cada una, **entonces** cada aseguradora ve solo la suya.
- **Dada** Ana, administradora de Empresa ABC y consultora de Beta Logística, **cuando** intenta editar un formulario de Beta, **entonces** recibe `403`.

Objetivos de rendimiento (p95), **por comprobar** con pruebas de carga en el módulo 11: lectura < 500 ms, guardar respuestas < 800 ms,
primer dibujo de un formulario < 1 s sin contar descargas externas.

## 10. Preguntas abiertas

El PRD no las responde, o se contradice. Cada una se cierra antes de construir el módulo indicado.

| # | Pregunta | Propuesta | Módulo |
|---|---|---|---|
| P2 | ¿Una relación `SUSPENDED` puede volver a `ACTIVE`? La flecha del PRD solo va hacia adelante | Sí, con motivo. `TERMINATED` es final | 03 |
| P3 | ¿Cómo se llama y entre qué estados va «corrección o información adicional»? | `CHANGES_REQUESTED`, entre `UNDER_REVIEW` y `SUBMITTED` | 09 |
| P4 | El PRD pide tablas `form_steps` y `form_fields` **y** un JSON Schema. ¿Cuál manda? | Borrador y versión como un documento JSON validado; tablas solo para lo que se consulte | 05 |
| P5 | La tabla se llama `insurance_products`, pero también la usarán empresas que no son de seguros | Llamarla `products` | 04 |
| P6 | ¿Las reglas cuelgan del campo (PRD 6.3) o de la versión (PRD 6.1)? | De la versión: una regla usa varios campos | 05 |
| P7 | ¿Qué límites tiene cada plan (usuarios, entidades, almacenamiento)? | — | 03 |
| P8 | ¿Cuánto tiempo se conservan solicitudes y documentos, y quién puede eliminarlos? | Lo exige el negocio y la ley de cada país: no lo decide el equipo técnico | 09 |
| P9 | El motor de la entrega 4 «interpretará las definiciones publicadas», pero publicar llega en la entrega 6. ¿Qué ejecuta mientras tanto? | Publicar lo mínimo, una versión que no cambia, en el módulo 06; historial y comparación, en el 08 | 06 |
| P10 | Cada campo tiene «permisos de edición». ¿De quién: de quien diseña o de quien llena? | De quien llena, por rol; sin permisos especiales, vale el rol de la entidad | 05 |
| P11 | ¿Puede aprobar una solicitud la misma persona que la llenó? El PRD no lo dice | No: la aprueba otra persona de la misma relación | 09 |

### Preguntas cerradas

| # | Pregunta | Decisión | Dónde |
|---|---|---|---|
| P1 | ¿Quién llena un formulario: solo usuarios internos o también alguien de Empresa ABC? | Usuarios internos, en la versión 1 | [ADR-0008](adr/0008-formularios-para-usuarios-internos.md) |

## 11. Fuera de alcance

- Cotizar, emitir pólizas, cobrar o gestionar siniestros.
- Firma electrónica.
- Acceso de Empresa ABC a sus formularios (ADR-0008).
- Sincronizar formularios entre entidades (contradice F1).
- Oracle: se evita lo que impida llegar a él, pero no se construye ni se prueba en el curso.

---

**De dónde sale cada regla.** T1 a T4, T6 a T8, F1 a F8 y A1 están en el PRD. T5, T9 y A2 a A4 las concretan: no están en
el PRD, se añadieron en la versión 1 y la 2 las confirma.
