# Checklist UAT — Sprint 3

**Estado:** preparado; pendiente de ejecución y aceptación de negocio por el usuario.  
**Instrucción:** ejecutar cada escenario con un usuario del rol indicado y registrar resultado, fecha y evidencia antes de aceptar el release.

| Rol | Escenario y pasos | Resultado esperado | Estado |
|---|---|---|---|
| Administrador | Revisar una solicitud de desactivación creada por otro usuario; aprobar una y rechazar otra. Intentar resolver una solicitud propia. | Las decisiones quedan auditadas; el estado del elemento cambia solo al aprobar; el solicitante no puede aprobar su propia solicitud. | Pendiente |
| Gerente | Abrir el panel, cuentas por pagar y reporte de costos; intentar registrar un pago y una visita técnica. | Puede consultar los reportes autorizados; no puede efectuar pagos ni registrar visitas. | Pendiente |
| Supervisor | Solicitar la desactivación de un lote activo y revisar el estado del lote antes de la decisión administrativa. | La solicitud queda pendiente y el lote sigue activo; el Supervisor no puede resolverla. | Pendiente |
| Bodega | Recibir una orden emitida; consultar stock e historial; solicitar desactivación de un insumo. Si la orden sigue solicitada, pedir al Analista de Compras que la emita antes de recibirla. | El botón **Recibir** aparece cuando la orden está `EMITIDA`; una solicitud `SOLICITADA` indica que falta emisión. La recepción incrementa stock una sola vez y genera movimiento; la solicitud no desactiva el insumo antes de aprobación. | Pendiente |
| Operario | Registrar una jornada y consultar su estado; intentar aprobarla. | La jornada queda pendiente; el Operario no puede aprobar o rechazar jornadas. | Pendiente |
| Analista de Compras | Crear una solicitud con un insumo de stock bajo, emitirla y revisar el seguimiento; intentar elegir un proveedor inactivo. | El proveedor inactivo no aparece como opción; los estados y acciones de compra respetan permisos. | Pendiente |
| Responsable de Talento Humano | Aprobar y rechazar jornadas pendientes; volver a intentar revisar una jornada ya resuelta. | Solo jornadas pendientes se resuelven; las aprobadas son las únicas incluidas en costos laborales. | Pendiente |
| Inspector de Calidad | Inspeccionar una cosecha, registrar observación y aprobarla o rechazarla; intentar finalizar una cosecha no aprobada. | La decisión queda consultable; una cosecha no aprobada no se finaliza. | Pendiente |
| Contador | Consultar facturas pendientes y costos; registrar pago total con fecha, método y referencia; intentar pagar de nuevo. | CxP refleja solo pendientes; el pago completo queda registrado una vez y la factura pasa a pagada. | Pendiente |
| Técnico Agrónomo | Registrar una visita con lote, fecha, hallazgos y recomendaciones; asociar opcionalmente una cosecha de ese lote y probar una cosecha de otro lote. | La visita se guarda; se permite la cosecha del mismo lote y se rechaza una cosecha de otro lote. | Pendiente |

La suite automatizada cubre pruebas de servicios, permisos web y renderizado de vistas, pero no sustituye la validación de los flujos con usuarios reales, datos persistidos y servicios desplegados.
