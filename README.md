# Pizarra Vila

Pizarra de balonmano para tablet con aplicación Android instalable, campo completo y medio campo horizontal. Funciona sin conexión desde el primer inicio de la app Android.

## Instalar en Android

[Descargar Pizarra-Vila.apk](https://github.com/vilakovich-stack/ESCRITURA-PIZARRA/releases/latest/download/Pizarra-Vila.apk)

Descarga el archivo en la tablet y ábrelo para instalarlo. Android puede pedir permiso para instalar desde el navegador utilizado para descargarlo. Una vez instalada, se abre desde el icono **Pizarra Vila**, sin barra del navegador. Compatible con Android 8 o posterior y un Android System WebView actualizado.

La descarga se genera en GitHub Actions al actualizar `main`. El APK personal está firmado con la clave de depuración conservada en la caché de Actions; no es una publicación de Google Play. Antes de actualizar, exporta una copia de tus equipos. Si la caché de firma desaparece, Android puede exigir desinstalar la versión anterior.

## Uso

- **Equipos y jugadores**: plantillas guardadas con dorsal y posición, importación y exportación JSON.
- **Importar PDF / CSV**: selecciona un archivo desde Equipos o desde una plantilla, ajusta las columnas del CSV y revisa nombres, dorsales y posiciones antes de añadirlos. Admite encabezados en español e italiano. Omite nombres duplicados. Los PDF deben contener texto seleccionable; no incluye OCR de fotos o escaneos. El lector está incluido en el APK y funciona sin conexión.
- **Cambios**: toca el jugador que sale y el suplente que entra. Se conserva el sitio en ambas vistas y el número de jugadores en pista.
- **Añadir jugador extra**: registra un jugador directamente en la plantilla y en el banquillo.
- **Selección rápida**: entrada o salida libre de jugadores, filtro por posición, uno por posición o todos en pista.
- **Entreno**: formatos 1×1 a 6×6, ataque sin oposición y partido completo.
- **Por posiciones**, **6:0**, **5:1** e **Invertir lados**: reorganización rápida. Las defensas se aplican al último equipo seleccionado en los menús; un aviso indica cuál.
- **Deshacer** recupera los cambios o disposiciones anteriores.

Los equipos quedan guardados en el dispositivo. Para llevarlos desde la web a la app Android, usa **Exportar copia** y luego **Importar equipos** en la aplicación. La app y el navegador tienen almacenes separados.

## Desarrollo

Los archivos web están en la raíz y se pueden servir con cualquier servidor estático. `android/` contiene la aplicación Android, que incorpora estos recursos al compilar y los sirve internamente con WebViewAssetLoader; no requiere servidor externo. La app no solicita acceso a Internet ni al almacenamiento general: importar y exportar usa el selector de documentos de Android.

```sh
npm ci
node --test tests/*.test.cjs
# Con JDK 17, Android SDK 35 y Gradle 8.11.1:
gradle -p android :app:assembleDebug
```

El lector local utiliza PDF.js 4.10.38 (Mozilla, Apache-2.0). `npm ci` copia la biblioteca y su licencia a `vendor/`; estos archivos se incluyen en el APK. No se descargan dependencias durante el uso de la app.
