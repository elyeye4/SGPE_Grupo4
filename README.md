# SGPE — Sistema de Gestión de Préstamos de Equipos

**Universidad Fidélitas · SC-403 Desarrollo de Aplicaciones Web y Patrones**  
**Grupo 4 · Entrega final · Semana 15**

## Objetivo

Centralizar la gestión de préstamos de equipos, desde la consulta de disponibilidad y el registro de la solicitud hasta la devolución y la consulta del historial.

## Integrantes

- Hugo Josué Boza Castillo
- Juan José Castro Zúñiga
- Elías León Montero
- Andrés Fernando Sánchez Morales

## Estado final

El equipo completó e integró las **20 historias de usuario** en la rama principal (`main`) y realizó pruebas funcionales manuales desde la interfaz web.

## Tecnologías utilizadas

- Java 21, Spring Boot y Spring MVC.
- Thymeleaf y Bootstrap para las vistas.
- Spring Security para autenticación y autorización, con BCrypt para las contraseñas.
- Hibernate, Spring Data JPA y MySQL para la persistencia.
- Maven para la gestión de dependencias.
- Git y GitHub para el control de versiones y la colaboración.

## Módulos del sistema

| Módulo | Funciones |
|---|---|
| Autenticación y seguridad | Inicio y cierre de sesión, con acceso según el rol asignado. |
| Gestión del perfil | Consulta y actualización de datos personales con validación de correos duplicados. |
| Internacionalización | Selección de español o inglés y almacenamiento de la preferencia del usuario. |
| Gestión y consulta de equipos | Registro, edición, búsqueda, filtrado por categoría, consulta de detalles y disponibilidad. |
| Gestión de solicitudes e historial | Registro de solicitudes, validación de fechas, seguimiento, cancelación de solicitudes pendientes y consulta del historial. |
| Administración de préstamos y devoluciones | Aprobación o rechazo de solicitudes y registro de devoluciones por el administrador. |

## Historias de usuario implementadas

| ID | Historia de usuario |
|---|---|
| HU01 | Iniciar sesión. |
| HU02 | Cerrar sesión. |
| HU03 | Consultar el perfil. |
| HU04 | Actualizar los datos del perfil. |
| HU05 | Cambiar el idioma entre español e inglés. |
| HU06 | Consultar equipos. |
| HU07 | Buscar equipos. |
| HU08 | Filtrar equipos por categoría. |
| HU09 | Consultar el detalle de un equipo. |
| HU10 | Consultar la disponibilidad de un equipo. |
| HU11 | Solicitar el préstamo de un equipo. |
| HU12 | Seleccionar y validar las fechas del préstamo. |
| HU13 | Consultar mis solicitudes. |
| HU14 | Cancelar una solicitud pendiente. |
| HU15 | Consultar el historial de préstamos. |
| HU16 | Registrar un equipo. |
| HU17 | Editar un equipo. |
| HU18 | Aprobar un préstamo. |
| HU19 | Rechazar un préstamo. |
| HU20 | Registrar la devolución de un equipo. |

## Instalación y ejecución local

### Requisitos

- JDK 21 y Apache NetBeans con soporte para proyectos Maven.
- MySQL en ejecución y un cliente SQL, como MySQL Workbench.
- Para la instalación inicial, una cuenta de MySQL con permisos para crear y eliminar bases de datos y usuarios, y otorgar privilegios.

### 1. Obtener el proyecto

Descomprimir el ZIP de la entrega o clonar el repositorio con Git.

```bash
git clone https://github.com/elyeye4/SGPE_Grupo4.git
cd SGPE_Grupo4
```

El directorio raíz contiene el script SQL y la carpeta `SGPE/` con el proyecto Maven.

### 2. Preparar la base de datos

La base `sgpe` contiene ocho tablas. La tabla transaccional principal, `FIDE_PRESTAMO_TB`, relaciona al solicitante, al administrador, al equipo y al estado. Las tablas `FIDE_DEVOLUCION_TB` y `FIDE_MOVIMIENTO_TB` registran las devoluciones y los movimientos asociados.

**Elegir una sola opción según el estado de la base de datos.**

#### Opción A. Instalación desde cero

> **Advertencia:** el script principal elimina y vuelve a crear la base `sgpe` y las cuentas técnicas `sgpe_app` y `sgpe_consulta`. Usar una instancia de pruebas. Si se deben conservar datos existentes, seguir la opción B.

Ejecutar [SGPE_script_BD.sql](SGPE_script_BD.sql) en MySQL. El script crea las tablas, configura las cuentas técnicas y carga los datos iniciales. Ya incluye la columna `IDIOMA` y la restricción para los valores `es` y `en`. Omitir el script de actualización de idioma.

#### Opción B. Actualizar una instalación anterior de SGPE

Para comprobar si la tabla de usuarios ya tiene la columna de idioma, ejecutar esta consulta en MySQL.

```sql
SHOW COLUMNS FROM sgpe.FIDE_USUARIO_TB LIKE 'IDIOMA';
```

- Si devuelve una fila, continuar con el paso 3.
- Si la consulta se ejecuta correctamente y devuelve cero filas, aplicar una sola vez [HU05_agregar_idioma.sql](SGPE/HU05_agregar_idioma.sql).

### 3. Configurar la conexión

Revisar [application.properties](SGPE/src/main/resources/application.properties) y comprobar que los valores correspondan al entorno local.

| Propiedad | Configuración |
|---|---|
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/sgpe` |
| `spring.datasource.username` | Cuenta técnica de MySQL con permisos de lectura y escritura. |
| `spring.datasource.password` | Contraseña de la cuenta técnica de MySQL. |
| `server.port` | `8080` |

Las credenciales de la siguiente sección sirven para iniciar sesión en la aplicación web. La conexión a MySQL utiliza una cuenta técnica distinta.

### 4. Iniciar la aplicación

1. En Apache NetBeans, seleccionar **Archivo → Abrir proyecto** y elegir la carpeta `SGPE/` que contiene `pom.xml`.
2. Verificar que el proyecto utilice JDK 21 y esperar a que Maven descargue las dependencias.
3. Seleccionar **Ejecutar proyecto** y esperar a que Spring Boot complete el inicio.
4. Abrir [http://localhost:8080](http://localhost:8080). Si se modificó el puerto, ajustar la dirección.
5. Iniciar sesión con una cuenta de prueba.

## Usuarios de prueba

Cuentas de demostración para el entorno local. El punto final forma parte de cada contraseña.

| Rol | Usuario | Contraseña |
|---|---|---|
| Administrador | `admin` | `Admin123.` |
| Usuario solicitante | `andres` | `Usuario123.` |
| Usuario solicitante | `maria` | `Usuario123.` |

### Recorrido de prueba

1. Ingresar como solicitante, buscar un equipo disponible, seleccionar fechas válidas y enviar la solicitud.
2. Consultar el estado en **Mis solicitudes** y cerrar sesión.
3. Ingresar como administrador, revisar la solicitud pendiente y aprobarla.
4. En **Devoluciones**, localizar el préstamo activo y registrar la devolución.
5. Volver a ingresar como solicitante y consultar el historial de préstamos.

## Trabajo colaborativo

El equipo registró las historias de usuario como [Issues](https://github.com/elyeye4/SGPE_Grupo4/issues) y distribuyó las tareas entre los integrantes. Cada integrante trabajó con su propia cuenta y una rama individual, actualizada con los cambios de `main`.

Los integrantes registraron sus cambios mediante commits descriptivos y abrieron pull requests hacia `main`. Otro integrante revisó los cambios antes de integrarlos. El historial permite consultar las contribuciones y revisiones del equipo.

- [Historial de commits de main](https://github.com/elyeye4/SGPE_Grupo4/commits/main/)
- [Pull requests integrados](https://github.com/elyeye4/SGPE_Grupo4/pulls?q=is%3Apr+is%3Amerged)

## Material complementario

- [Prototipo navegable en Figma](https://www.figma.com/proto/4JINLBWM0u1wLHN6QnQHp5/Proyecto-SFPE?node-id=11-2&starting-point-node-id=11%3A2)
- [Archivo de diseño en Figma](https://www.figma.com/design/4JINLBWM0u1wLHN6QnQHp5/Proyecto-SFPE?node-id=0-1&t=jDYCaR7mjbCCgike-1)
- [Repositorio del proyecto en GitHub](https://github.com/elyeye4/SGPE_Grupo4)
