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

Historial de cambios de tarifa, nómina, cambios de diseño, nuevos roles y modificación del proceso base de inventario/cosecha fuera de estos criterios. Los pagos completos se incorporan en el delta de integración descrito a continuación; no se incluyen pagos parciales.

## Alcance ampliado — Integración, validación y release

Se conserva el alcance anterior del Sprint 3. Este delta añade los siguientes requisitos, solicitados el 29 de noviembre de 2026:

### REQ-S3-09 — Pagos completos y cuentas por pagar

- El Contador registra un único pago por el valor total de una factura.
- Una factura inicia pendiente y pasa a pagada al guardar el pago; se registran fecha, método y referencia.
- Cuentas por pagar suma el monto de las facturas pendientes. No se admiten abonos parciales ni pagos duplicados.

### REQ-S3-10 — Visitas técnicas

- El Técnico Agrónomo registra visitas realizadas asociadas a un lote y, opcionalmente, a una cosecha.
- Se guardan fecha, hallazgos y recomendaciones. No se requiere agenda, aprobación ni un estado de solicitud.
- Si se indica una cosecha, debe existir y pertenecer al lote seleccionado.

### REQ-S3-11 — Desactivaciones sujetas a aprobación

- Las solicitudes cubren empleados, insumos, proveedores y lotes. La desactivación no ocurre hasta ser aprobada.
- Puede aprobar o rechazar un Administrador distinto de quien solicitó la desactivación.
- Se conserva la autoría, fechas, motivo y decisión de la solicitud.
- La aprobación conserva las validaciones de negocio existentes, incluidas las restricciones de empleados y lotes. Los proveedores pasan a estado inactivo en vez de eliminarse físicamente.

### REQ-S3-12 — Costos consolidados por lote y periodo

- El reporte combina costo de insumos por cosecha y costo de mano de obra de jornadas aprobadas para un rango inclusivo de fechas.
- El costo de insumos se atribuye al lote de la cosecha y usa el costo unitario guardado al registrar el consumo.
- El costo laboral se atribuye a un lote únicamente si la jornada está asociada a una cosecha existente del lote; se usa la tarifa vigente.
- Jornadas aprobadas sin cosecha asociada se muestran separadamente y no se distribuyen arbitrariamente entre lotes.
- Se conserva el reporte actual de costos laborales por empleado/periodo y la advertencia de que usa tarifas vigentes, no históricas.

### REQ-S3-13 — Panel y cuentas por pagar

- El panel conserva los indicadores existentes y añade el saldo pendiente de cuentas por pagar.
- El Contador puede consultar el detalle de facturas pendientes y su total.

### REQ-S3-14 — Verificación de roles y regresión

- Las pruebas verifican las acciones sensibles de este delta y los accesos existentes relacionados usando los diez roles definidos: `ADMINISTRADOR`, `GERENTE`, `SUPERVISOR`, `BODEGA`, `OPERARIO`, `ANALISTA_COMPRAS`, `RESPONSABLE_TALENTO_HUMANO`, `INSPECTOR_CALIDAD`, `CONTADOR` y `TECNICO_AGRONOMO`.
- Se ejecutan las pruebas y compilaciones de los cuatro módulos afectados sin alterar los permisos funcionales ajenos al delta.

### REQ-S3-15 — UAT y decisión de release

- Se entrega una lista de escenarios de UAT por rol con pasos y resultados esperados.
- Se ejecutan las comprobaciones automatizables de regresión, permisos y vistas. La aceptación UAT de negocio queda pendiente hasta que el usuario valide los escenarios.
- Se registra una recomendación técnica de release basada en la evidencia disponible; no se declara aprobación de negocio ni un Go automático.

## Criterios de aceptación ampliados

10. Solo Contador registra una vez el pago total de una factura; el saldo de CxP coincide con la suma de facturas pendientes.
11. Solo Técnico Agrónomo registra visitas realizadas; una cosecha opcional debe pertenecer al lote.
12. Las solicitudes de desactivación no cambian el estado de la entidad antes de la aprobación; el solicitante no puede aprobar su propia solicitud.
13. El reporte consolidado atribuye costos únicamente con relaciones verificables, usa fechas inclusivas y separa mano de obra sin cosecha.
14. La matriz de permisos cubre los diez roles sin abrir rutas no autorizadas.
15. La evidencia distingue pruebas automatizadas de UAT de negocio; la recomendación de release refleja UAT pendiente.
