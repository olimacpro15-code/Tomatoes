# Delta-spec — Sprint 3

## Alcance aprobado

Extender los flujos de Compras, Talento Humano, Calidad y Contabilidad; verificar el consumo de insumos entre microservicios; conservar los estilos y patrones actuales. Los roles ya definidos en `Rol` se reutilizan.

## Requisitos

### REQ-S3-01 — Órdenes de compra y seguimiento

- El Analista de Compras crea y da seguimiento a órdenes originadas por solicitudes existentes.
- El ciclo permitido es `SOLICITADA → EMITIDA → RECIBIDA` o `SOLICITADA/EMITIDA → CANCELADA`; una orden recibida no se cancela ni se recibe nuevamente.
- Solo el Analista de Compras emite o cancela. Bodega registra la recepción.
- Recibir una orden incrementa el stock del insumo y registra un movimiento de entrada asociado a la orden. La recepción repetida no puede duplicar el stock.

### REQ-S3-02 — Facturas de proveedores

- El Contador registra y consulta facturas asociadas a órdenes recibidas.
- Cada factura guarda proveedor, orden, referencia/número, fecha y monto. La referencia de una factura no se duplica para el mismo proveedor; se permiten varias facturas por orden.
- Este incremento registra facturas; no procesa pagos ni modifica el costo unitario del catálogo de insumos.

### REQ-S3-03 — Aprobación de jornadas

- Las jornadas registradas por el Operario quedan `PENDIENTE`.
- El Responsable de Talento Humano puede aprobar o rechazar jornadas pendientes, con observación opcional. Una jornada ya revisada no se vuelve a revisar en este flujo.
- El estado de revisión y quién/cuándo revisó quedan visibles en consulta.

### REQ-S3-04 — Inspección y aprobación de calidad

- El Inspector de Calidad registra el resultado (`PRIMERA`, `SEGUNDA` o `TERCERA`), observación opcional y decisión `APROBADA` o `RECHAZADA` para una cosecha no finalizada.
- Una cosecha solo puede pasar a `FINALIZADA` cuando su inspección está aprobada, además de cumplir las validaciones actuales de producción.
- La calidad descriptiva existente y la decisión de inspección son datos distintos; el Supervisor conserva la gestión del ciclo de cosecha.

### REQ-S3-05 — Consumo REST entre microservicios

- Registrar un consumo desde una cosecha invoca `ms-insumos` por REST con el JWT de la petición, descuenta el stock y genera una salida asociada a la cosecha.
- Si el servicio de insumos rechaza el consumo o no está disponible, la cosecha no registra el insumo como consumido y se informa el error.
- Las pruebas cubren éxito, stock insuficiente y fallo/no disponibilidad del servicio remoto.

### REQ-S3-06 — Historial de movimientos

- Se conserva la consulta de entradas y salidas con filtros por insumo, tipo y fechas; las salidas por consumo muestran su cosecha asociada.
- El historial existente y sus permisos no se reducen.

### REQ-S3-07 — Costo de insumos por cosecha

- El detalle y el reporte de cosechas exponen el costo de insumos de cada cosecha, calculado con cantidades consumidas por el costo unitario guardado al registrar el consumo.
- Se conserva el reporte agregado por lote y su costo total.

### REQ-S3-08 — Costo de mano de obra por periodo

- El Contador consulta el costo por empleado y total para un rango inclusivo de fechas.
- Se incluyen únicamente jornadas aprobadas. El costo es horas aprobadas por la tarifa vigente del empleado.
- El reporte advierte que el resultado no es histórico: el modelo actual no conserva vigencias de tarifas.

## Criterios de aceptación

1. Las transiciones de órdenes, permisos y recepción impiden transiciones inválidas y entradas duplicadas de inventario.
2. No se registra una factura con orden no recibida ni se permite duplicar su referencia para un proveedor.
3. Jornadas pendientes pueden aprobarse o rechazarse por Talento Humano; otras jornadas no alteran los costos por periodo.
4. Una cosecha sin inspección aprobada no se finaliza; un Inspector puede registrar la decisión permitida y el resultado queda consultable.
5. El consumo REST solo agrega el insumo a la cosecha cuando la operación remota fue exitosa; el historial conserva la salida.
6. El costo de insumos por cosecha coincide con la suma de cantidad por costo unitario almacenado.
7. El reporte de mano de obra aplica límites de fecha inclusivos, estado aprobado y tarifa actual, con indicación no histórica.
8. La web mantiene el layout y componentes visuales existentes y expone cada acción solo a los roles aprobados.
9. Pruebas focalizadas y compilación de los módulos afectados pasan.

## Fuera de alcance

Pagos de facturas, historial de cambios de tarifa, nómina, cambios de diseño, nuevos roles, modificación del proceso base de inventario/cosecha fuera de estos criterios.
