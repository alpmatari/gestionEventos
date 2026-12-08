# Portal de Gestión de Eventos

Aplicación web para la gestión de eventos privados que permite a los organizadores crear eventos, administrar listas de invitados, enviar invitaciones por correo electrónico y consultar las respuestas de asistencia de los participantes.

## Información académica

Este proyecto ha sido desarrollado como parte del **Trabajo de Fin de Estudios (TFE)** del **Grado en Ingeniería Informática de la Universidad Internacional de La Rioja (UNIR)**.

Su finalidad es diseñar e implementar una aplicación web que facilite la organización y gestión de eventos privados mediante una plataforma centralizada, sencilla e intuitiva.

## Descripción del proyecto

El Portal de Gestión de Eventos permite a los organizadores administrar sus eventos y gestionar la participación de los invitados sin necesidad de utilizar herramientas externas para controlar las confirmaciones de asistencia.

La aplicación incorpora las siguientes funcionalidades:

- **Identificación del organizador:** acceso mediante dirección de correo electrónico y verificación mediante un código enviado por email.
- **Gestión de eventos:** creación, consulta, modificación y eliminación de eventos.
- **Gestión de invitados:** incorporación manual de invitados y carga masiva mediante archivos CSV.
- **Envío de invitaciones:** envío de invitaciones por correo electrónico a todos los invitados o a participantes seleccionados.
- **Respuesta a invitaciones:** los invitados pueden confirmar o rechazar su asistencia mediante los enlaces incluidos en el correo electrónico recibido.
- **Seguimiento de asistencia:** consulta del estado de las invitaciones y de las respuestas de los participantes.

## Tecnologías utilizadas

El proyecto se ha desarrollado utilizando las siguientes tecnologías:

| Tecnología | Descripción |
|---|---|
| Java | Lenguaje de programación principal |
| Spring Boot | Framework para el desarrollo de la aplicación |
| Spring MVC | Gestión de peticiones y controladores web |
| Spring Data JPA | Persistencia y acceso a datos |
| Spring Mail | Envío de correos electrónicos |
| Thymeleaf | Motor de plantillas para las vistas HTML |
| Bootstrap | Diseño y estilos de la interfaz |
| HTML5 / CSS3 | Estructura y presentación de las páginas web |
| Gradle | Gestión de dependencias y construcción del proyecto |
| CSV | Importación masiva de invitados |

## Requisitos previos

Para ejecutar la aplicación en un entorno local es necesario disponer de:

- Java JDK 17 o superior.
- Git.
- Un entorno de desarrollo compatible con Java (IntelliJ IDEA, Eclipse o similar).
- Un servidor de base de datos compatible con la configuración del proyecto.
- Un servidor SMTP para el envío de correos electrónicos.

## Instalación y ejecución

### 1. Clonar el repositorio

```bash
git clone URL_DEL_REPOSITORIO
```

### 2. Acceder al directorio del proyecto

```bash
cd gestionEventos
```

### 3. Configurar la aplicación

Modificar el archivo `application.properties` para establecer los parámetros de conexión a la base de datos y el servidor de correo electrónico.

Las credenciales y los datos sensibles deben configurarse mediante variables de entorno y no deben publicarse en el repositorio.

### 4. Ejecutar la aplicación

En Windows:

```bash
gradlew.bat bootRun
```

En Linux o macOS:

```bash
./gradlew bootRun
```

### 5. Acceder al portal

Una vez iniciada la aplicación, acceder desde el navegador a:

```text
http://localhost:8080
```

## Configuración del correo electrónico

La aplicación utiliza Spring Mail para realizar el envío de los códigos de verificación y de las invitaciones a los participantes.

Es necesario configurar un servidor SMTP válido y proporcionar las credenciales correspondientes.

También debe establecerse la URL base de la aplicación para que los enlaces incluidos en los correos electrónicos dirijan correctamente a las páginas de respuesta de las invitaciones.

## Estructura general del proyecto

La aplicación sigue una arquitectura organizada en diferentes capas:

- **Controller:** gestión de las peticiones HTTP y navegación entre páginas.
- **Service:** implementación de la lógica de negocio.
- **Repository:** acceso y persistencia de los datos.
- **Model:** definición de las entidades del dominio.
- **Templates:** plantillas HTML procesadas mediante Thymeleaf.
- **Static:** recursos estáticos, como hojas de estilos, imágenes y archivos JavaScript.

## Finalidad académica

Este repositorio contiene el código fuente de la solución desarrollada para el Trabajo de Fin de Estudios del Grado en Ingeniería Informática de UNIR.

El proyecto tiene carácter académico y constituye la implementación práctica de los conocimientos adquiridos durante el desarrollo de los estudios.

## Licencia

Este proyecto se distribuye bajo los términos de la **Licencia MIT**.

La licencia permite utilizar, copiar, modificar y distribuir el código fuente, siempre que se conserve el aviso de copyright y el texto de la licencia original.

Consulta el archivo [LICENSE](LICENSE) para conocer los términos completos de esta licencia.

---

**Trabajo de Fin de Estudios (TFE)**  
**Grado en Ingeniería Informática**  
**Universidad Internacional de La Rioja (UNIR)**