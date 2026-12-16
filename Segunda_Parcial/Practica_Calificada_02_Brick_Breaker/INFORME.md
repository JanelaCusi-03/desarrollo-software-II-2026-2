# Informe técnico: Brick Breaker

## 1. Resumen

Brick Breaker es un prototipo de videojuego móvil inspirado en *Breakout*. El jugador controla una paleta con el dedo, mantiene una pelota en juego y destruye una formación de ladrillos. Está implementado como una aplicación Android nativa en Java y representa los objetos mediante OpenGL ES 2.0.

## 2. Objetivos y alcance

El proyecto implementa el ciclo principal de juego: elegir un nivel, mover la paleta, lanzar y rebotar la pelota, golpear ladrillos, acumular puntos, perder vidas y avanzar. Incluye cinco niveles de dificultad creciente, con formaciones de cinco a nueve filas. El progreso de desbloqueo se guarda en el dispositivo.

La versión incluye un selector inicial de cinco niveles, tres corazones rojos como indicador de vidas y música arcade en bucle. El puntaje se calcula, pero aún no se muestra en pantalla. También quedan pendientes el guardado del récord, efectos de sonido y power-ups.

## 3. Arquitectura

Se separan la entrada, el renderizado y las reglas del juego, con entidades pequeñas para modelar los objetos:

| Componente | Responsabilidad |
| --- | --- |
| `GameActivity` | Punto de entrada Android. Crea `GameSurfaceView`, reenvía pausa y reanudación, y administra la música con `MediaPlayer`. |
| `GameSurfaceView` | Configura OpenGL ES 2.0, ejecuta renderizado continuo y transforma toques en objetivos horizontales o solicitudes de lanzamiento. |
| `GameRenderer` | Implementa `GLSurfaceView.Renderer`, actualiza el mundo, configura proyección y viewport, y dibuja ladrillos, paleta, pelota y corazones con OpenGL ES. |
| `GameWorld` | Mantiene estado y reglas: movimiento, física, colisiones, niveles, puntaje y vidas. No depende de OpenGL. |
| `Ball`, `Paddle`, `Brick` | Modelan posición, dimensiones, velocidad, color y resistencia de las entidades. |

El flujo es: evento táctil → `GameSurfaceView` → comandos a `GameWorld` → actualización por `GameRenderer` → dibujo de los objetos. La coordenada del juego usa un mundo virtual de 9 × 16 unidades. El renderer conserva su proporción y centra el viewport; la conversión de pantalla a mundo permite que el control horizontal coincida con la posición tocada.

## 4. Funcionalidades implementadas

- **Control táctil:** tocar fija el objetivo horizontal de la paleta y solicita el lanzamiento; mover el dedo actualiza el objetivo.
- **Lanzamiento:** la pelota inicia adherida a la paleta y sale con velocidad constante y una ligera inclinación.
- **Movimiento y colisiones:** rebote contra paredes laterales y techo; no hay pared inferior. La paleta devuelve la pelota con un ángulo que depende del punto de impacto.
- **Niveles:** el selector presenta cinco niveles. El primero está disponible inicialmente; cada nivel completado desbloquea el siguiente. El avance queda guardado en el dispositivo.
- **Ladrillos:** las formaciones tienen de cinco a nueve filas. Las primeras una a cinco filas requieren dos impactos según el nivel; cada impacto válido suma 10 puntos.
- **Vidas y reinicio:** hay tres vidas. Perder la pelota la devuelve a la paleta; al agotarlas se reinician vidas, puntaje y nivel.
- **Indicador de vidas:** tres corazones rojos muestran las vidas restantes y desaparecen al perder una vida.
- **Música:** una melodía arcade original en formato WAV se reproduce en bucle; se pausa al pausar la actividad y se libera al cerrarla.
- **Progresión:** al eliminar todos los ladrillos se desbloquea el siguiente nivel y se vuelve al selector. Cada nivel añade filas resistentes y aumenta la velocidad de la pelota.
- **Renderizado:** fondo oscuro, paleta, pelota circular, bloques y corazones dibujados mediante OpenGL ES 2.0.
- **Ciclo de vida:** la actividad pausa y reanuda la superficie GL junto con Android.

## 5. Tecnologías y configuración

- Java con compatibilidad de lenguaje Java 8.
- Android Gradle Plugin (versión definida en `build.gradle`).
- `compileSdk` y `targetSdk`: 34; `minSdk`: 21.
- OpenGL ES 2.0, requerido por el manifiesto.
- `MediaPlayer` de Android para música de fondo incluida en `app/src/main/res/raw/arcade_loop.wav`.
- Orientación vertical y ventana de pantalla completa.
- Sin bibliotecas externas de juego.

## 6. Decisiones técnicas

- La lógica independiente de OpenGL facilita entender y ampliar las reglas sin modificar el renderer.
- El movimiento de la paleta se aproxima gradualmente al objetivo táctil, con un límite de velocidad.
- La pelota avanza en subpasos pequeños para reducir el riesgo de atravesar objetos entre fotogramas.
- Las variables compartidas entre el hilo de interfaz y el hilo GL que llevan el objetivo y la solicitud de lanzamiento son `volatile`.
- Un único programa de shaders representa quads; el fragment shader recorta el quad de la pelota para producir una forma circular.

## 7. Estructura del repositorio

```text
BrickBreaker-Base/
├── app/src/main/java/com/example/brickbreaker/
│   ├── GameActivity.java
│   ├── GameSurfaceView.java
│   ├── GameRenderer.java
│   ├── GameWorld.java
│   ├── Ball.java
│   ├── Paddle.java
│   └── Brick.java
├── app/src/main/AndroidManifest.xml
├── app/build.gradle
├── README.md
├── INFORME.md
└── PRESENTACION.md
```

## 8. Mejoras futuras

Como siguientes pasos, se recomienda mostrar el puntaje en un HUD, añadir pantalla de inicio y fin, persistir el récord, agregar efectos de sonido y power-ups, y crear niveles con formaciones distintas. También conviene agregar pruebas de unidad para las reglas de `GameWorld`.

## 9. Repositorio y ejecución

El código y la documentación se entregan en este repositorio Android/Gradle. Para abrirlo, importa la carpeta en Android Studio, sincroniza Gradle y ejecuta `app` en un dispositivo o emulador Android compatible. Los archivos generados (`build/`, `.gradle/`) y las rutas locales (`local.properties`) están excluidos mediante `.gitignore`.
