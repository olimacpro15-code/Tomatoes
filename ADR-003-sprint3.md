# ADR-003 — Flujos del Sprint 3

- **Estado:** Aceptado
- **Fecha:** 2026-11-20
- **Aprobación:** alcance y reglas confirmados por el usuario para Sprint 3.

## Contexto

Tomatoes usa Spring Boot, MongoDB por microservicio, JWT compartido y una aplicación web Thymeleaf que consume APIs REST. Sprint 2 ya registra solicitudes de compra y tarifas vigentes, y las cosechas ya solicitan consumos al servicio de insumos.

## Decisiones

1. **Evolucionar la solicitud existente como orden trazable.** Se conserva su registro y datos de origen y se agregan estados de seguimiento. La recepción la registra Bodega, actualiza stock y deja movimiento de entrada; debe ser idempotente para no duplicar existencias.
2. **Guardar facturas en el microservicio de insumos.** Proveedor y orden residen allí. El Contador solo registra facturas de órdenes recibidas; no se modelan pagos ni se altera el costo unitario del catálogo.
3. **Mantener la aprobación de jornadas en empleados.** La revisión pertenece al mismo servicio que persiste jornadas y la realiza Talento Humano. Los costos filtran jornadas aprobadas.
4. **Separar inspección de la categoría de calidad.** Se conserva la clasificación existente y se agrega estado/autoría de inspección. El servicio de cosechas impide finalizar sin aprobación.
5. **Mantener integración REST con propagación del JWT.** Cosechas no accede a la base de insumos; pruebas verifican los resultados y fallos del contrato HTTP existente.
6. **Calcular costos con datos disponibles.** El costo por cosecha usa el costo unitario guardado con cada insumo consumido. El costo laboral por periodo usa la tarifa vigente y se identifica explícitamente como no histórico.
7. **Conservar UX.** Se reutilizan el layout, navegación, componentes, mensajes y protección por roles existentes.

## Consecuencias

- Persisten referencias entre microservicios como identificadores, no como relaciones MongoDB.
- La tarifa vigente puede diferir de la que existía en el periodo consultado; el reporte debe comunicar esa limitación.
- Las operaciones remotas REST no son transacciones distribuidas; ante errores del servicio remoto no debe guardarse localmente el consumo.
- Las nuevas reglas se cubren con pruebas de servicios/contratos y validación de compilación.

## Alternativas descartadas

- Crear una segunda entidad desconectada de las solicitudes actuales: duplicaría el flujo de compra ya entregado.
- Implementar pagos o historial tarifario: no forman parte del delta aprobado.
- Permitir que el Supervisor apruebe su propia inspección: contradice la separación de rol acordada.
