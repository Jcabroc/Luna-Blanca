# Luna Blanca

**Solo las llamadas que importan.**

Luna Blanca es una aplicación Android chilena, privada y sin publicidad, que bloquea o silencia las llamadas telefónicas provenientes de números que no están guardados en la agenda. Está pensada para evitar que el spam interrumpa la música, los videos, el descanso o las alertas realmente importantes.

## Qué hace la primera versión

- Deja entrar normalmente las llamadas de contactos.
- Bloquea completamente las llamadas de números ajenos a la agenda.
- Ofrece un modo alternativo que deja entrar la llamada sin tono.
- Evita la notificación de llamada perdida en el modo de bloqueo.
- Funciona localmente, sin Internet, cuentas, analítica ni servidores.
- Permite pausar la protección desde la pantalla principal.

## Requisitos

- Android 10 (API 29) o superior.
- Un teléfono que permita seleccionar una aplicación de identificación y filtrado de llamadas.
- Autorizar a Luna Blanca como aplicación de filtrado cuando Android lo solicite.

## Cómo funciona

La aplicación implementa la API oficial `CallScreeningService`. Sin permiso para leer los contactos, Android solo entrega al servicio las llamadas de números que no pertenecen a la agenda. Luna Blanca responde antes de que el teléfono comience a sonar.

Las llamadas de WhatsApp, Telegram y otras aplicaciones no son llamadas telefónicas de la SIM y quedan fuera de esta primera versión. Android tampoco entrega ciertos números privados, restringidos o no disponibles a servicios de filtrado de terceros.

## Desarrollo

1. Instala Android Studio con JDK 17 y Android SDK 35.
2. Abre la carpeta del proyecto.
3. Ejecuta `./gradlew test assembleDebug` (en Windows, `gradlew.bat test assembleDebug`).
4. La APK de desarrollo queda en `app/build/outputs/apk/debug/app-debug.apk`.

## Estado

MVP experimental. Antes de depender de Luna Blanca para llamadas críticas, prueba el comportamiento en el modelo de teléfono y versión de Android que utilizarás.

## Privacidad

Consulta [PRIVACY.md](PRIVACY.md). El proyecto no solicita acceso a Internet ni acceso completo a contactos.

## Licencia

Código distribuido bajo la licencia MIT. Consulta [LICENSE](LICENSE).
