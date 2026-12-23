# Battleship – Sistema Java de Gestión del Juego

Aplicación de consola Java desarrollada como proyecto académico en equipo para **Fundamentos de Ingeniería del Software** de la Universidad Politécnica de Madrid (UPM), ETSISI.

El proyecto implementa la capa de aplicación alrededor de la biblioteca Battleship proporcionada por ETSISI: autenticación LDAP, registro de jugadores, menús según rol, gestión de puntuaciones, persistencia local y gestión de cuentas.

> **Alcance:** el motor del juego Battleship y la ventana LDAP proceden de bibliotecas docentes. Este repositorio contiene la aplicación que las integra: modelo, controladores, interfaz de consola y persistencia en archivos. No afirma implementar el motor del juego ni una base de datos.

## Funcionalidades

- Inicio de sesión mediante el diálogo LDAP proporcionado en las bibliotecas de la asignatura.
- Registro de un nombre de jugador tras autenticarse correctamente.
- Validación de nombres (3–10 caracteres alfanuméricos), comprobación de lista negra y prevención de duplicados.
- Diferenciación entre jugadores y administradores.
- Inicio de partidas mediante la biblioteca Battleship de ETSISI.
- Registro y consulta de puntuaciones; los administradores pueden consultar las puntuaciones de los jugadores.
- Persistencia local de jugadores y puntuaciones en archivos de texto.
- Confirmación antes de eliminar una cuenta y su historial de puntuaciones.
- Uso de un único lector de entrada para el menú, la sesión y las llamadas del juego.

## Arquitectura

El código original separa responsabilidades en cuatro áreas:

- **Modelo:** `Jugador`, `JugadorHumano`, `Admin`, `Puntuacion` y `Movimientos`.
- **Controlador:** `SesionControlador` coordina la sesión; `CJugador` gestiona jugadores y validación de nombres.
- **Vista / Command:** `MenuVista` muestra la consola y las implementaciones de `Command` representan acciones del menú.
- **Persistencia:** `IJugadorPersistencia` abstrae el almacenamiento y `JugadorPersistencia` gestiona los archivos locales.

La interfaz `Command` representa una aplicación sencilla del patrón **Command**. Los diagramas del proyecto se encuentran en [`docs/images`](docs/images/).

![Diagrama de clases](docs/images/class-diagram.jpg)

![Diagrama de componentes](docs/images/component-diagram.jpg)

![Diagrama de despliegue](docs/images/deployment-diagram.jpg)

## Tecnologías

- Java 17+
- Maven
- JUnit 5
- Bibliotecas docentes UPM/ETSISI: Battleship 1.11 y Externals 5.1
- Operaciones de archivos con Java NIO

## Requisitos y bibliotecas locales

Las dos bibliotecas ETSISI no están publicadas en Maven Central. Se distribuyeron con el material de la asignatura y son necesarias para compilar y ejecutar la aplicación completa.

Coloca los JAR proporcionados por la asignatura en:

```text
libs/
├── Battleship-1.11.jar
└── externals-5.1.jar
```

El ZIP de revisión contiene los JAR que venían en el archivo original para facilitar las pruebas locales en IntelliJ. Están incluidos en `.gitignore` y no se añadirán con `git add .`. No los publiques ni redistribuyas sin comprobar los permisos del titular. Consulta [`libs/README.md`](libs/README.md).

## Abrir y ejecutar en IntelliJ IDEA

1. Descomprime el ZIP y abre la carpeta raíz que contiene `pom.xml`.
2. Selecciona JDK 17 o superior en **File → Project Structure → Project SDK**.
3. Espera a que IntelliJ importe el proyecto Maven.
4. Comprueba que los dos JAR docentes están en `libs/` y aparecen como dependencias del proyecto.
5. Ejecuta `CITIM21_09.App` desde `src/main/java`.

La aplicación abre la ventana LDAP proporcionada por la asignatura. Es necesario autenticarse correctamente para crear o recuperar una cuenta. La autenticación LDAP no se puede verificar completamente sin acceso al servicio de la UPM.

## Configuración de administradores

Las cuentas nuevas son jugadores normales por defecto. Para conceder permisos de administrador, configura el identificador derivado de LDAP mediante la variable de entorno `BATTLESHIP_ADMIN_IDS` (separada por comas si hay varios) o la propiedad JVM `battleship.adminIds`.

La biblioteca docente genera el identificador con `utilidades.Cifrado.cifrar`. Puedes calcular el mismo identificador localmente con JShell (no publiques el resultado):

```text
jshell --class-path libs/externals-5.1.jar
import utilidades.Cifrado;
System.out.println(Cifrado.cifrar("TU_USUARIO_UPM"));
```

Ejemplo en PowerShell para la terminal actual:

```powershell
$env:BATTLESHIP_ADMIN_IDS = "<tu-identificador-ofuscado-local>"
```

Mantén esta configuración en local. No publiques identificadores LDAP, contraseñas ni datos de ejecución. Un rol de administrador leído del archivo local solo se acepta si su identificador también está en la lista autorizada.

## Almacenamiento de datos

Los datos de ejecución se guardan en `data/`, fuera de los recursos del programa:

```text
data/
├── players.txt
└── scores/
    └── <nickname>.txt
```

La ubicación se puede cambiar con `-Dbattleship.dataDir=/ruta/a/data`. Git ignora todo el directorio `data/` porque puede contener identificadores LDAP y puntuaciones.

La persistencia es mediante **archivos de texto**, no mediante SQL, Hibernate ni H2. La opción RSS se conserva por compatibilidad con el menú del trabajo, pero no está implementada y se muestra claramente como no disponible.

## Compilación y pruebas

Desde la carpeta raíz, después de colocar los dos JAR docentes en `libs/`:

```bash
mvn clean test
```

Las pruebas cubren la validación del menú, las reglas de nombres, el registro de jugadores, la persistencia, la lista autorizada de administradores y la eliminación de archivos de puntuaciones. Se ejecutan en directorios temporales y no modifican datos reales.

## Higiene del repositorio y privacidad

- Se ignoran `data/`, metadatos del IDE, clases compiladas y logs.
- No se han copiado los registros de usuario ni las puntuaciones de ejemplo que contenían datos personales o identificadores de cuenta.
- No se incluyen los PDF originales con nombres y atribuciones individuales. Solo se incluyen diagramas del proyecto sin identificadores personales. Añade atribuciones y documentos del equipo únicamente tras comprobar el consentimiento y las normas de publicación.
- Comprueba los permisos de redistribución de los JAR ETSISI antes de publicarlos.

## Limitaciones conocidas

- LDAP requiere el servicio UPM/ETSISI y la biblioteca docente; no se puede completar el inicio de sesión sin conexión.
- RSS no está implementado.
- La persistencia se realiza con archivos locales, no con una base de datos.
- La lógica del juego procede de la biblioteca docente Battleship.

## Contexto académico

Proyecto académico en equipo — UPM ETSISI. Añade los nombres y contribuciones del equipo únicamente si todas las personas han aceptado publicarlos.
