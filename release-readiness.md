# Recomendación técnica de release — Sprint 3

**Fecha:** 29 de noviembre de 2026  
**Decisión:** **HOLD — no liberar a producción todavía.**

## Evidencia favorable

- Pasaron 79 pruebas automatizadas: `ms-empleados` (14), `ms-insumos` (27), `ms-cosechas` (22) y `web-agrogestion` (16).
- La prueba web verifica los permisos de los diez roles para las nuevas rutas y acciones; las pruebas también cubren pagos, visitas, costos y solicitudes de desactivación.
- Las vistas de Sprint 3 y los formularios de compra/insumos se renderizan en pruebas. Los proveedores inactivos no aparecen como opción en esos formularios.
- Las tarjetas de inicio por rol llevan a rutas autorizadas; se corrigieron permisos de lectura para Inspector de Calidad, Técnico Agrónomo y Contador.
- Una prueba de vista confirma que Bodega ve **Recibir** en órdenes `EMITIDA` y que las solicitudes aún no emitidas explican el paso pendiente.
- `spec.md`, `ADR-003-sprint3.md` y `tasks.md` reflejan el delta aprobado y sus criterios.

## Pendientes antes de liberar

1. Ejecutar y aceptar el checklist de negocio de `uat-checklist.md` con usuarios de los diez roles.
2. Validar persistencia e integración en un entorno desplegado con MongoDB y los tres microservicios conectados; las pruebas automatizadas ejecutadas no cubren esa configuración real.
3. Repetir pruebas de regresión y permisos en el entorno de aceptación, revisar los resultados y registrar la aprobación del responsable de negocio.

La recomendación es únicamente técnica y se basa en las pruebas automatizadas disponibles. No representa aceptación UAT ni una autorización automática de release. Cambiar a **GO** solo después de cerrar y documentar los pendientes anteriores.
