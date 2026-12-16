# Brick Breaker

Videojuego móvil tipo *Breakout* desarrollado en Java para Android. La escena se dibuja con OpenGL ES 2.0 y la lógica de juego se mantiene separada del renderizado.

## Requisitos

- Android Studio con soporte para proyectos Gradle.
- Android SDK 34 instalado.
- Emulador o dispositivo Android compatible con OpenGL ES 2.0 (API 21 o superior).

## Abrir y ejecutar

1. Abre esta carpeta desde Android Studio.
2. Espera a que Gradle sincronice el proyecto.
3. Ejecuta la configuración `app` en un emulador o dispositivo.

El manifiesto fuerza orientación vertical y pantalla completa. `local.properties` se genera localmente y no se incluye en el repositorio.

## Cómo jugar

- Antes de jugar, elige un nivel. El primero está disponible inicialmente; completa cada nivel para desbloquear el siguiente. El progreso se guarda en el dispositivo.
- Nivel 1: cinco filas, una fila de ladrillos resistentes.
- Nivel 2: seis filas, dos filas resistentes y pelota más rápida.
- Nivel 3: siete filas, tres filas resistentes y pelota más rápida.
- Nivel 4: ocho filas y cuatro filas resistentes.
- Nivel 5: nueve filas, cinco filas resistentes y pelota a velocidad máxima.
- Toca la pantalla para lanzar la pelota.
- Desliza o mantén el dedo en una posición horizontal para mover la paleta hacia esa posición.
- Rebota la pelota contra los ladrillos. Las filas resistentes requieren dos impactos.
- Si la pelota cae, pierdes una vida. Al terminar las tres vidas, el juego reinicia el puntaje y el nivel.
- Tres corazones en la parte superior indican las vidas restantes.
- La música arcade suena en bucle durante la partida y se pausa al salir de la aplicación.
- Al destruir todos los ladrillos, se desbloquea el siguiente nivel y la app vuelve al selector.

## Arquitectura

La aplicación usa una arquitectura sencilla por responsabilidades:

- `GameActivity`: muestra el selector de niveles, guarda el progreso y comunica el ciclo de vida Android.
- `GameSurfaceView`: configura `GLSurfaceView` y traduce los eventos táctiles a objetivos del mundo.
- `GameRenderer`: ejecuta el ciclo de dibujo OpenGL ES 2.0, compila shaders y representa ladrillos, paleta, pelota y corazones.
- `GameWorld`: actualiza física, colisiones, vidas, puntaje y la formación de cada nivel sin depender de OpenGL.
- `Ball`, `Paddle`, `Brick`: datos y estado de las entidades del juego.

El mundo virtual tiene proporción 9:16; el renderer ajusta el viewport y convierte la coordenada horizontal táctil al espacio del juego. Consulta [INFORME.md](INFORME.md) para el detalle y [PRESENTACION.md](PRESENTACION.md) para el guion de cinco minutos.

## Alcance actual

Incluye selector de cinco niveles, desbloqueo secuencial persistente, formaciones y dificultad crecientes, control táctil, rebotes, ladrillos resistentes, puntaje, vidas, corazones y música arcade en bucle. Todavía no incluye contador de puntaje en pantalla, persistencia del récord, efectos de sonido ni power-ups.
