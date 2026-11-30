# Tareas — Sprint 3

## T001 — Documentar y trazar el delta-spec
- **Estado:** Completada
- **Requisitos:** REQ-S3-01 a REQ-S3-08
- **Entregables:** `spec.md`, `ADR-003-sprint3.md` y este desglose de tareas.
- **Criterio:** reglas aprobadas y cada requisito vinculado a tareas y criterios verificables.

## T002 — Implementar órdenes, recepción y movimientos
- **Estado:** Completada
- **Requisitos:** REQ-S3-01, REQ-S3-06
- **Dependencia:** T001
- **Ámbito:** `ms-insumos`; estados, permisos, recepción idempotente, ajuste de stock e historial.
- **Criterio:** transiciones autorizadas y stock/movimiento correctos sin duplicar recepción.

## T003 — Registrar facturas de proveedores
- **Estado:** Completada
- **Requisitos:** REQ-S3-02
- **Dependencia:** T002
- **Ámbito:** `ms-insumos`; factura única por proveedor/referencia, ligada a orden recibida y acceso Contador.
- **Criterio:** entradas válidas consultables y referencias inválidas/repetidas rechazadas.

## T004 — Aprobar jornadas y calcular costos laborales
- **Estado:** Completada
- **Requisitos:** REQ-S3-03, REQ-S3-08
- **Dependencia:** T001
- **Ámbito:** `ms-empleados`; estado/autoría de revisión, autorización Talento Humano y reporte monetario inclusivo por periodo.
- **Criterio:** solo jornadas aprobadas contribuyen a costos y se documenta el uso de tarifa vigente.

## T005 — Inspeccionar y aprobar calidad
- **Estado:** Completada
- **Requisitos:** REQ-S3-04
- **Dependencia:** T001
- **Ámbito:** `ms-cosechas`; decisión/observación de inspección, permisos de Inspector y barrera de finalización.
- **Criterio:** cosechas no aprobadas no pueden finalizar; inspección autorizada queda persistida.

## T006 — Validar consumo REST y costo por cosecha
- **Estado:** Completada
- **Requisitos:** REQ-S3-05, REQ-S3-06, REQ-S3-07
- **Dependencia:** T001
- **Ámbito:** `ms-cosechas` y `ms-insumos`; pruebas del contrato de consumo, fallos remotos, movimiento y costo desglosado por cosecha.
- **Criterio:** el error remoto no registra consumo local y el costo coincide con el snapshot consumido.

## T007 — Integrar la experiencia web por rol
- **Estado:** Completada
- **Requisitos:** REQ-S3-01 a REQ-S3-08
- **Dependencias:** T002, T003, T004, T005 y T006
- **Ámbito:** `web-agrogestion`; pantallas para seguimiento/recepción/facturas, revisión de jornadas, inspección y reportes.
- **Criterio:** las acciones respetan roles y el diseño existente se conserva.

## T008 — Ejecutar pruebas y cerrar Sprint 3
- **Estado:** Completada
- **Requisitos:** REQ-S3-01 a REQ-S3-08
- **Dependencia:** T007
- **Ámbito:** pruebas focalizadas, compilación, revisión del diff y documentación de resultados.
- **Criterio:** pruebas y compilaciones relevantes pasan; no quedan cambios fuera del sprint.

## Mapeo de requisitos

| Requisito | Tareas |
|---|---|
| REQ-S3-01 — Órdenes y seguimiento | T002, T007 |
| REQ-S3-02 — Facturas | T003, T007 |
| REQ-S3-03 — Aprobación de jornadas | T004, T007 |
| REQ-S3-04 — Inspección de calidad | T005, T007 |
| REQ-S3-05 — Consumo REST | T006, T007 |
| REQ-S3-06 — Historial | T002, T006, T007 |
| REQ-S3-07 — Costo por cosecha | T006, T007 |
| REQ-S3-08 — Costo laboral por periodo | T004, T007 |

## Validación de cierre

| Módulo | Pruebas | Resultado |
|---|---:|---|
| `ms-empleados` | 10 | Pasaron |
| `ms-insumos` | 21 | Pasaron |
| `ms-cosechas` | 17 | Pasaron |
| `web-agrogestion` | 6 | Pasaron; renderizado de vistas Sprint 3 |

La integración de consumo REST se verificó con un servidor HTTP simulado (éxito, stock insuficiente y servicio no disponible). No se ejecutó una prueba contra una base MongoDB real.

## Delta de integración, regresión y release — 29 de noviembre de 2026

### T009 — Registrar pagos completos y cuentas por pagar
- **Estado:** Completada
- **Requisitos:** REQ-S3-09, REQ-S3-13
- **Dependencia:** T003
- **Criterio:** Contador puede registrar una sola vez el pago total; CxP suma únicamente facturas pendientes y el panel muestra el saldo.

### T010 — Registrar visitas técnicas realizadas
- **Estado:** Completada
- **Requisitos:** REQ-S3-10
- **Dependencia:** T001
- **Criterio:** Técnico Agrónomo registra visita por lote, con cosecha opcional validada contra el lote, fecha, hallazgos y recomendaciones.

### T011 — Solicitar y aprobar desactivaciones
- **Estado:** Completada
- **Requisitos:** REQ-S3-11
- **Dependencia:** T001
- **Criterio:** empleados, insumos, proveedores y lotes requieren solicitud; un Administrador distinto decide y quedan auditoría y restricciones previas.

### T012 — Consolidar costos por lote y periodo
- **Estado:** Completada
- **Requisitos:** REQ-S3-12
- **Dependencias:** T004, T006
- **Criterio:** se combinan insumos y mano de obra aprobada con fechas inclusivas; jornadas sin cosecha asociada se presentan separadamente.

### T013 — Verificar permisos de los diez roles
- **Estado:** Completada
- **Requisitos:** REQ-S3-14
- **Dependencias:** T009, T010, T011, T012
- **Criterio:** pruebas focalizadas validan accesos permitidos y denegados de las funciones nuevas, junto con regresión de módulos.

### T014 — Preparar UAT y recomendar release
- **Estado:** Completada; ejecución de UAT de negocio pendiente de validación del usuario
- **Requisitos:** REQ-S3-15
- **Dependencia:** T013
- **Entregables:** checklist de UAT por rol y registro de recomendación técnica.
- **Criterio:** evidencia automatizada adjunta; UAT de negocio se mantiene pendiente hasta la validación del usuario, sin Go automático.

## Mapeo adicional de requisitos

| Requisito | Tareas |
|---|---|
| REQ-S3-09 — Pagos completos | T009 |
| REQ-S3-10 — Visitas técnicas | T010 |
| REQ-S3-11 — Desactivaciones pendientes | T011 |
| REQ-S3-12 — Costos consolidados | T012 |
| REQ-S3-13 — Panel y cuentas por pagar | T009 |
| REQ-S3-14 — Diez roles y regresión | T013 |
| REQ-S3-15 — UAT y release | T014 |

### Evidencia de validación del alcance ampliado

| Módulo | Pruebas ejecutadas | Resultado |
|---|---:|---|
| `ms-empleados` | 14 | Pasaron |
| `ms-insumos` | 27 | Pasaron |
| `ms-cosechas` | 22 | Pasaron |
| `web-agrogestion` | 16 | Pasaron, incluyendo vistas, inicio por rol y matriz de permisos |
| **Total** | **79** | **Pasaron** |

El checklist de UAT y la recomendación técnica están en `uat-checklist.md` y `release-readiness.md`. La UAT de negocio sigue pendiente; no se ha probado la integración contra MongoDB ni contra los microservicios desplegados. La recomendación registrada es mantener el release en espera hasta completar esas validaciones.

La regresión final también confirma que Bodega ve `Recibir` solo para órdenes `EMITIDA`; si la solicitud sigue `SOLICITADA`, la vista indica que Compras debe emitirla primero. Se alinearon las tarjetas de inicio y permisos de solo lectura para los flujos de los cinco roles nuevos.
