# Tomatoes

Tomatoes es una plataforma web para apoyar la gestión de una operación agrícola: inventario y compras, lotes y cosechas, jornadas del personal, inspección de calidad, visitas técnicas y costos. La aplicación organiza las funciones mediante diez roles y se compone de una interfaz web y microservicios REST.

<img width="1920" height="1080" alt="image" src="https://github.com/user-attachments/assets/f256f96d-301b-4af8-beb8-ca541bdc1fae" />



## Funcionalidades

- **Inventario:** catálogo de insumos, proveedores, alertas de stock bajo, entradas, salidas e historial de movimientos.
- **Compras:** solicitudes para insumos con stock bajo, emisión y seguimiento de órdenes y recepción de compras con actualización del inventario.
- **Lotes y cosechas:** administración de lotes, ciclos de cosecha, producción registrada, equipo asignado y consumo de insumos.
- **Jornadas:** registro de horas por los operarios y aprobación o rechazo por Talento Humano.
- **Calidad:** clasificación e inspección de cosechas; una cosecha requiere aprobación de calidad para finalizarse.
- **Asistencia técnica:** registro de visitas realizadas, hallazgos y recomendaciones asociados a un lote y, opcionalmente, a una cosecha.
- **Contabilidad:** tarifas vigentes por hora, facturas asociadas a órdenes recibidas, pagos completos y cuentas por pagar.
- **Reportes:** producción, costos de insumos por cosecha, mano de obra aprobada y costos operativos por lote y periodo.
- **Desactivaciones con aprobación:** empleados, insumos, proveedores y lotes se desactivan mediante una solicitud revisada por un Administrador diferente del solicitante.

<img width="1920" height="1080" alt="image" src="https://github.com/user-attachments/assets/c2139baa-6d98-454a-9173-d83b45b12bea" />


## Roles

| Rol | Funciones principales |
|---|---|
| **Administrador** | Gestionar empleados y roles, consultar el panel y resolver solicitudes de desactivación de otros usuarios. |
| **Gerente** | Consultar indicadores y reportes de producción, jornadas, cuentas por pagar y costos. |
| **Supervisor** | Gestionar lotes y cosechas, asignar personal, registrar producción y consumo de insumos, y solicitar la desactivación de lotes. |
| **Bodega** | Mantener insumos y proveedores, registrar movimientos, recibir órdenes emitidas y solicitar desactivaciones de insumos o proveedores. |
| **Operario** | Consultar labores asignadas y registrar sus propias jornadas de trabajo. |
| **Analista de Compras** | Crear solicitudes para insumos con stock bajo y emitir o cancelar órdenes de compra. |
| **Responsable de Talento Humano** | Aprobar o rechazar jornadas pendientes y consultar información de personal y horas. |
| **Inspector de Calidad** | Consultar cosechas y registrar su clasificación, observación y decisión de inspección. |
| **Contador** | Definir tarifas por hora, registrar facturas y pagos completos, y consultar cuentas por pagar y reportes de costos. |
| **Técnico Agrónomo** | Consultar información de campo e inventario y registrar visitas técnicas realizadas. |

Las operaciones están protegidas por rol. Por ejemplo, Compras emite una orden y Bodega la recibe; el Operario registra su jornada y Talento Humano la revisa; el Inspector aprueba la inspección antes de que el Supervisor finalice la cosecha.

<img width="1920" height="1080" alt="image" src="https://github.com/user-attachments/assets/3e7ad0ae-14eb-4fbc-b324-763603de2113" />


## Arquitectura y tecnologías

- **Interfaz:** Java 17+, Spring Boot 3.3.5, Thymeleaf y Bootstrap.
- **Microservicios:** Spring Boot y APIs REST para empleados, insumos y cosechas.
- **Persistencia:** MongoDB, con almacenamiento separado por dominio de servicio.
- **Autenticación:** JWT compartido entre los servicios.
- **Documentación de API:** OpenAPI/Swagger UI en los microservicios.

Estructura del repositorio:


web-agrogestion/   Aplicación web Thymeleaf
ms-empleados/      Usuarios, roles, autenticación, jornadas y tarifas
ms-insumos/        Inventario, proveedores, movimientos, compras y facturas
ms-cosechas/       Lotes, cosechas, calidad, visitas y reportes de producción


## Requisitos

- JDK 17 o superior.
- Maven 3.9 o compatible.
- Una instancia accesible de MongoDB.

## Configuración

Los servicios leen variables de entorno y, opcionalmente, un archivo `.env` en la raíz del repositorio. Configura como mínimo:

properties
MONGODB_URI=mongodb+srv://<usuario>:<contraseña>@<cluster>/<base>
MONGODB_DATABASE=<base_de_datos>
JWT_SECRET=<secreto_compartido_por_los_servicios>


Configura también las direcciones de los servicios si no se ejecutan localmente:

```properties
MS_EMPLEADOS_URL=http://localhost:8081
MS_INSUMOS_URL=http://localhost:8082
MS_COSECHAS_URL=http://localhost:8083
MOSTRAR_DEMO=true
```

## Ejecución local

Inicia cada aplicación desde su propio directorio, en una terminal independiente y con MongoDB configurado:

```bash
cd ms-empleados
mvn spring-boot:run
```

```bash
cd ms-insumos
mvn spring-boot:run
```

```bash
cd ms-cosechas
mvn spring-boot:run
```

```bash
cd web-agrogestion
mvn spring-boot:run
```

Abre `http://localhost:8080`. La interfaz utiliza las URLs locales anteriores por defecto. Las cuentas de demostración y su disponibilidad dependen de la configuración de semillas del entorno; no se incluyen credenciales en este README.

Las interfaces Swagger UI se configuran en `/swagger-ui.html` en cada microservicio, por ejemplo `http://localhost:8082/swagger-ui.html`.

## Pruebas

Ejecuta la suite de cada módulo desde su directorio:

```bash
mvn test
```

Las pruebas unitarias y web cubren servicios, vistas y permisos. La validación automatizada no reemplaza la UAT de negocio ni la prueba de integración en un entorno desplegado con MongoDB y los microservicios conectados.

La plataforma esta diseñada por: Juan Camilo Guerrero Diaz, Joel David León Escobar, Miguel Ángel Mendoza Mantilla

