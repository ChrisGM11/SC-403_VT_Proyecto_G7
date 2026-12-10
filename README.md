# SC-403_VT_Proyecto_G7

Repositorio compartido del Grupo 7 del curso Desarrollo Web y Patrones de la Universidad Fidélitas.

El proyecto cuenta con ramas individuales y una rama principal, con el fin de mantener un registro de la participación de cada integrante durante el desarrollo del sistema.

## Tecnologías utilizadas

- Java 21
- Spring Boot
- Spring Data JPA
- Thymeleaf
- Bootstrap
- MySQL
- Firebase Storage
- Maven
- Git y GitHub

## Configuración del proyecto

1. Clonar el repositorio.
2. Abrir el proyecto en NetBeans.
3. Configurar la conexión con MySQL en `application.properties`.
4. Ejecutar el script `constructoraDB.sql` ubicado en `src/main/resources`.
5. Configurar las credenciales de Firebase Storage.
6. Ejecutar la aplicación.

Las contraseñas y los archivos privados de credenciales no deben subirse al repositorio.

## Aportes de Milton Rojas

Rama: `Rama-Milton`

### HU-10. Asignación de personal a obras

- Asignación de ingenieros y bodegueros a las obras.
- Consulta del personal asignado.
- Eliminación de asignaciones.
- Validación de asignaciones duplicadas.
- Restricción de acceso de los ingenieros a sus obras asignadas.

### HU-18. Registro de avances de obra

- Registro de descripción y porcentaje de avance.
- Registro automático de fecha y usuario responsable.
- Validación de porcentajes entre 0 y 100.
- Validación para evitar porcentajes inferiores al avance anterior.
- Carga de fotografías mediante Firebase Storage.
- Consulta del historial de avances.

### HU-19. Consulta de avances por parte del cliente

- Consulta de las obras asociadas al cliente.
- Visualización del estado de las obras.
- Consulta de avances y fotografías.
- Ordenamiento de avances del más reciente al más antiguo.
- Restricción de acceso a obras de otros clientes.
- Interfaz de solo lectura, sin acceso a presupuestos ni materiales.

## Cambios en la base de datos

Se incorporaron las siguientes tablas:

| Tabla | Función |
|---|---|
| obra_personal | Almacena las asignaciones de usuarios a obras. |
| avance_obra | Almacena los avances registrados por los ingenieros. |

También se agregó la columna `id_usuario` a la tabla `clientes` para relacionar los clientes con sus cuentas de acceso al sistema.

Estos cambios se encuentran en el archivo `constructoraDB.sql`.

Si se utiliza una base de datos existente, se deben aplicar únicamente las modificaciones pendientes para evitar errores por objetos duplicados.

## Vinculación de clientes con usuarios

Actualmente, la vinculación entre un cliente y su cuenta de usuario se realiza directamente desde MySQL.

Primero se debe crear una cuenta activa con el rol CLIENTE desde el módulo de usuarios. Posteriormente, se debe actualizar la columna `id_usuario` del cliente correspondiente, utilizando el ID de la cuenta creada.

La relación permite que cada cliente consulte únicamente sus propias obras.

## Correcciones adicionales

- Corrección de la ruta del módulo de gestión de clientes.
- Corrección de errores en las vistas de gestión de usuarios.
- Actualización de los enlaces del menú según el rol del usuario.
- Conservación de la vinculación con la cuenta de usuario al editar un cliente.

## Pruebas realizadas

- Asignación y eliminación de personal en obras.
- Restricción de obras visibles para ingenieros.
- Registro de avances.
- Rechazo de porcentajes inferiores al avance anterior.
- Carga y visualización de fotografías.
- Consulta de obras y avances por parte del cliente.
- Restricción de acceso a obras ajenas.
- Restricción de acceso del cliente al formulario de registro de avances.

Las pruebas se realizaron en un entorno local utilizando MySQL y Firebase Storage.