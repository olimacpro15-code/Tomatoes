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
