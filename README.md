# Batería Gigante para Android

Widget cuadrado redimensionable para mostrar el porcentaje de batería con números grandes.
Cambia a rojo con 15% o menos, amarillo hasta 40% y verde por encima. Muestra si está cargando.

## Compilar el APK en la nube (sin Android Studio)

1. Crea una cuenta gratuita en GitHub si todavía no tienes una.
2. Crea un repositorio nuevo y privado o público llamado `BateriaGigante`.
3. Sube el contenido de este proyecto al repositorio, conservando las carpetas.
4. Abre la pestaña **Actions** del repositorio.
5. Si GitHub pide habilitar Actions, acepta.
6. Ejecuta **Compilar APK Android** con **Run workflow**, o espera a que termine la compilación automática.
7. En la ejecución completada, baja a **Artifacts** y descarga `BateriaGigante-APK`.
8. Descomprime el archivo descargado. Dentro estará `app-debug.apk`.

## Instalar y añadir el widget

1. Abre `app-debug.apk` en tu Samsung y autoriza la instalación desde esa fuente si Android lo solicita.
2. Mantén presionada un área vacía de la pantalla de inicio.
3. Entra en **Widgets**, busca **Batería Gigante** y arrastra el widget a la pantalla.
4. Ajusta el tamaño con los controles de la pantalla de inicio.

## Actualización

Android puede limitar las actualizaciones en segundo plano. El widget se actualiza al colocarlo, al conectar o desconectar el cargador y mediante una actualización periódica (el sistema puede retrasarla para ahorrar batería).
