# Proyecto QA: flujo de venta automatizado con Java y Selenium

**Trabajo final preliminar - Calidad de Software (IDAT)**

## Objetivo
Automatizar registro, login, selección de productos, carrito y checkout en una tienda de práctica local; comprobar errores de usuario y ejecutar el mismo conjunto con Google Chrome y Microsoft Edge.

## Requisitos
- Apache NetBeans con Maven, JDK 17 o 21.
- Chrome y Edge instalados; Internet al instalar dependencias y obtener drivers la primera vez.
- No se requiere GlassFish, Tomcat ni base de datos: se incluye un servidor HTTP local Java.

## Abrir en NetBeans
1. Archivo > Abrir proyecto.
2. Seleccionar `Proyecto_QA_Selenium/` (contiene `pom.xml`).
3. Esperar la resolución de dependencias.
4. Clic derecho > **Test** para Chrome. Para Edge: `Run Maven > Goals...` con `test -Dbrowser=edge`.
5. Capturas reales: `target/evidencias/chrome/` y `target/evidencias/edge/`. Reporte JUnit: `target/surefire-reports/`.

## Ejecución por Maven
```
mvn clean test -Dbrowser=chrome
mvn clean test -Dbrowser=edge
mvn test -Dbrowser=chrome -Dheadless=true
```

Para abrir manualmente la tienda: en NetBeans **Run**, luego `http://127.0.0.1:8765/`; detener el proceso al terminar. Las pruebas arrancan su propio servidor en un puerto libre.

## Diseño del proyecto
- `src/main/java/.../DemoServer.java`: servidor local de la tienda.
- `src/main/resources/web/`: HTML, CSS y JavaScript.
- `src/test/java/.../pages/`: Page Object Model (POM): páginas y acciones.
- `src/test/java/.../BrowserFactory.java`: selección Chrome/Edge con Selenium Manager.
- `src/test/java/.../FlujoVentaTest.java`: 14 pruebas JUnit con aserciones.
- `ejecucion/MATRIZ_CASOS.md`: trazabilidad de casos.
- `documentacion/Guia_Instalacion_NetBeans_Selenium.pdf`: guía del docente.

## Evidencias
Después de ejecutar cada navegador y verificar `BUILD SUCCESS`, guardar una captura **real de NetBeans** y una imagen de cada carpeta de evidencias. Estas capturas deben proceder de la ejecución local, no se incluyen resultados inventados.

## Alcance y limitaciones
Tienda académica simulada: los usuarios y carritos están en memoria del navegador. Los pagos y correos son ficticios; el correo es una vista previa en pantalla. No usar datos reales, no existen cargos ni emails enviados.

La compilación del servidor local y la revisión estática son comprobaciones parciales: el equipo debe verificar los scripts en Chrome y Edge desde NetBeans antes de entregar.

## Corrección de CP-14: StaleElementReferenceException
Si en `cp14_cantidadInvalida` aparece un error por elemento obsoleto en `CartPage.quantity`,
se debe a que la página reemplaza el contenido del carrito cuando cambia un campo de cantidad.

La versión corregida usa `Actions` para seleccionar el valor del input con **Ctrl + A**,
escribir la nueva cantidad y salir con **Tab**. Luego espera a que el input antiguo sea
reemplazado y consulta el elemento nuevo para verificar el resultado. No usa `clear()`
porque en este aplicativo provoca el repintado durante la edición.

**Cómo comprobar la corrección desde NetBeans (Windows):**
1. Cerrar la ejecución anterior y abrir este proyecto actualizado.
2. Clic derecho en el proyecto > **Clean and Build**.
3. Clic derecho > **Test** para Chrome. Confirmar el resultado real en la pestaña de pruebas.
4. Para Edge, usar **Run Maven > Goals...** con `clean test -Dbrowser=edge`.
5. Si las 14 pruebas pasan, guardar la captura real de ambos navegadores.

No se incluyen resultados supuestos: el puntaje 14/14 debe verificarse en el equipo del alumno.
