# Pizarra Vila

Pizarra de balonmano para tablet con aplicación Android instalable, campo completo y medio campo horizontal. Funciona sin conexión desde el primer inicio de la app Android.

## Instalar en Android

[Descargar Pizarra-Vila.apk](https://github.com/vilakovich-stack/ESCRITURA-PIZARRA/releases/latest/download/Pizarra-Vila.apk)

Descarga el archivo en la tablet y ábrelo para instalarlo. Android puede pedir permiso para instalar desde el navegador utilizado para descargarlo. Una vez instalada, se abre desde el icono **Pizarra Vila**, sin barra del navegador. Compatible con Android 8 o posterior y un Android System WebView actualizado.

La descarga se genera en GitHub Actions al actualizar `main`. El APK personal está firmado con la clave de depuración conservada en la caché de Actions; no es una publicación de Google Play. Antes de actualizar, exporta una copia de tus equipos. Si la caché de firma desaparece, Android puede exigir desinstalar la versión anterior.

## Actualizaciones automáticas

Esta versión Android comprueba mejoras al abrirse con Internet. Descarga los recursos de la pizarra en segundo plano desde las publicaciones de este repositorio y verifica el tamaño y SHA-256 antes de guardarlos. Los archivos actuales no cambian durante una sesión: la mejora se activa en el siguiente inicio o desde **Actualizaciones → Aplicar y volver a abrir**. Se mantiene la misma dirección interna y el almacenamiento de equipos.

Si el nuevo contenido no confirma un arranque correcto, se vuelve a la versión anterior. Si cambia la parte Android, puede ser necesario instalar un nuevo APK. El apartado **Actualizaciones** muestra la versión, el estado y permite buscar mejoras manualmente.

GitHub Actions publica primero el APK y el paquete de recursos con nombre por versión; solo después publica `web-update.json`, que habilita la actualización para los dispositivos. Una actualización interrumpida no sustituye la copia que ya funciona. No hace falta mantener la tablet conectada para usar la pizarra.

## Uso

- **Equipos y jugadores**: plantillas guardadas con dorsal y posición, importación y exportación JSON.
- **Importar PDF / CSV**: selecciona un archivo desde Equipos o desde una plantilla, ajusta las columnas del CSV y revisa nombres, dorsales y posiciones antes de añadirlos. Admite encabezados en español e italiano. Omite nombres duplicados. Los PDF deben contener texto seleccionable; no incluye OCR de fotos o escaneos. El lector está incluido en el APK y funciona sin conexión.
- **Campo y banquillo**: todas las líneas y esquinas son utilizables. Arrastra un jugador desde el campo a la franja de banquillo para sacarlo, o desde el banquillo hasta cualquier punto de pista para que entre. Los suplentes permanecen visibles fuera del terreno; «Más» permite recorrer un banquillo largo. Los nombres se ajustan junto a los bordes. «Deshacer» recupera el movimiento o la entrada/salida anterior.
- **Guardar inicio / Restablecer inicio**: guarda una formación para campo completo y otra para medio campo. Recupera las posiciones, el balón y los jugadores que estaban en pista o en el banquillo. No sobrescribe nombres o dorsales corregidos; los jugadores añadidos después permanecen registrados en el banquillo.
- **Botón del lápiz**: una pulsación activa la escritura; doble pulsación vuelve siempre al modo mover; mantener pulsado medio segundo activa el borrador temporal y soltar recupera la herramienta anterior. Los botones de pantalla ofrecen las mismas herramientas. El menú **Lápiz** muestra la recepción de gestos y permite probar las acciones.
- **Cambios**: toca el jugador que sale y el suplente que entra. Se conserva el sitio en ambas vistas y el número de jugadores en pista.
- **Añadir jugador extra**: registra un jugador directamente en la plantilla y en el banquillo.
- **Selección rápida**: entrada o salida libre de jugadores, filtro por posición, uno por posición o todos en pista.
- **Entreno**: formatos 1×1 a 6×6, ataque sin oposición y partido completo.
- **Por posiciones**, **6:0**, **5:1** e **Invertir lados**: reorganización rápida. Las defensas se aplican al último equipo seleccionado en los menús; un aviso indica cuál.
- **Deshacer** recupera los cambios o disposiciones anteriores.

Los equipos quedan guardados en el dispositivo. Para llevarlos desde la web a la app Android, usa **Exportar copia** y luego **Importar equipos** en la aplicación. La app y el navegador tienen almacenes separados.

## Desarrollo

Los archivos web están en la raíz y se pueden servir con cualquier servidor estático. `android/` contiene la aplicación Android, que incorpora estos recursos al compilar y los sirve internamente con WebViewAssetLoader; no requiere servidor externo. La app usa Internet para comprobar y descargar mejoras; no envía equipos ni jugadores. No solicita acceso al almacenamiento general: importar y exportar usa el selector de documentos de Android.

```sh
npm ci
node --test tests/*.test.cjs
# Con JDK 17, Android SDK 35 y Gradle 8.11.1:
node scripts/build-update.cjs
gradle -p android :app:testDebugUnitTest :app:assembleDebug
```

El lector local utiliza PDF.js 4.10.38 (Mozilla, Apache-2.0). `npm ci` copia la biblioteca y su licencia a `vendor/`; estos archivos se incluyen en el APK. No se descargan dependencias durante el uso de la app.

## Lápiz en Android

La versión Android con API de actualización 2 recibe los botones estándar de lápiz durante contacto y proximidad, y registra acciones de S Pen remoto compatibles (pulsación simple → escribir, doble → mover). En modelos con Air Actions puede ser necesario activar Pizarra Vila en los ajustes de S Pen. La compatibilidad real depende del modelo y de que Android entregue esos eventos a la app; no todos los lápices tienen control remoto. No se ha verificado el botón en una tablet física.

Esta función añade código Android y requiere instalar una vez el APK nuevo. Las mejoras posteriores de la pizarra continúan usando las actualizaciones internas. Para probar sin hardware, en **Lápiz** están los botones de prueba. El borrador elimina únicamente los trazos alcanzados en la vista actual y admite **Deshacer**.

El borrador temporal necesita la versión Android con API de actualización 3 para recibir pulsación y liberación del botón. Se usa con el lápiz en contacto o en proximidad; las Acciones aéreas a distancia continúan ofreciendo pulsación simple y doble, pero no garantizan la recepción de una pulsación mantenida. Si la app pierde el foco, se cancela el borrador temporal para evitar que quede activado.
