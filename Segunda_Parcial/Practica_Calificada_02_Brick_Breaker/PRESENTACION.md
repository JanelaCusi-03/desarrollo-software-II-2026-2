# Presentación en clase: Brick Breaker (5 minutos)

## Guion sugerido

### 0:00–0:40 | Introducción

“Nuestro proyecto es Brick Breaker, un juego móvil inspirado en Breakout. El objetivo es mantener la pelota en juego y destruir los ladrillos usando una paleta que se controla con el dedo. Lo construimos como aplicación Android nativa en Java.”

**Mostrar:** pantalla inicial del juego o una partida lista para comenzar.

### 0:40–1:30 | Demostración de juego

“Antes de iniciar aparece el selector con cinco niveles; el primero está disponible y los otros se desbloquean en orden. Completar uno abre el siguiente y el progreso queda guardado. Cada nivel agrega filas y aumenta la dificultad. Durante la partida toco la pantalla para lanzar y muevo el dedo para controlar la paleta. Los ladrillos resistentes requieren varios golpes y cada impacto suma diez puntos.”

**Mostrar:** lanzar, mover la paleta, golpear ladrillos y, si es posible, dejar caer una pelota para mostrar la vida.

### 1:30–2:50 | Arquitectura

“`GameActivity` muestra el selector, guarda el progreso de desbloqueo y gestiona la música y el ciclo de vida. `GameSurfaceView` recibe los toques y configura OpenGL. `GameRenderer` dibuja cada fotograma, incluidos los corazones de vida. `GameWorld` contiene la física, las colisiones, el puntaje y las formaciones de cada nivel.”

**Mostrar:** diagrama o árbol de archivos; señalar `GameWorld.java` y `GameRenderer.java`.

### 2:50–3:50 | Tecnología y decisiones

“Usamos Java y OpenGL ES 2.0, con un mundo virtual de proporción 9 por 16. El renderizador ajusta el área visible para distintas pantallas y convierte el toque a coordenadas del juego. La pelota avanza en pasos pequeños para que las colisiones sean más confiables. Un shader dibuja tanto los bloques rectangulares como la pelota circular.”

**Mostrar:** código de la conversión de coordenadas o del método de actualización/dibujo.

### 3:50–4:35 | Estado del producto

“Ya tenemos cinco niveles, desbloqueo secuencial, control, lanzamiento, rebotes, destrucción de bloques, corazones para las vidas y música arcade en bucle. El puntaje todavía no se muestra en pantalla. Quedan como mejoras el récord persistente, efectos de sonido y power-ups.”

### 4:35–5:00 | Cierre

“La decisión más importante fue separar la lógica del dibujo, lo que facilita ampliar el juego. El proyecto está en un repositorio Gradle que se puede abrir desde Android Studio. Como siguiente etapa agregaríamos un contador de puntaje y nuevas mecánicas. Gracias.”

## Preparación antes de exponer

- Abrir la app en un emulador o teléfono y dejar el juego listo.
- Tener Android Studio abierto en `GameWorld.java` y `GameRenderer.java` para la explicación técnica.
- Ensayar una vez con cronómetro. Si falla la demostración en vivo, usar el guion y mostrar la estructura del código.
