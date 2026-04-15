# 🐍 Snake Game — Android

> Juego clásico Snake desarrollado en Android Studio con Java puro, usando `SurfaceView` y un game loop personalizado.

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Language-Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![MinSDK](https://img.shields.io/badge/Min%20SDK-23-blue?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-lightgrey?style=flat-square)

---

## 📱 Vista previa

```
┌─────────────────────────┐
│   Score: 50             │
│  · · · · · · · · · · ·  │
│  · · · · · · · · · · ·  │
│  · · ■ ■ ■ · · · · · ·  │
│  · · · · ■ · · · · · ·  │
│  · · · · ■ · ● · · · ·  │
│  · · · · · · · · · · ·  │
└─────────────────────────┘
  ■ = Serpiente   ● = Comida
```

---

## 🚀 Características

- ✅ Movimiento fluido con game loop de 60 FPS
- ✅ Controles por **gestos** (deslizar en cualquier dirección)
- ✅ Detección de colisiones con paredes y cuerpo propio
- ✅ Generación aleatoria de comida (nunca aparece sobre la serpiente)
- ✅ Puntuación en tiempo real (+10 por cada comida)
- ✅ Pantalla de **Game Over** con reinicio por toque
- ✅ Diseño oscuro con grid visual
- ✅ Thread-safe con `synchronized` para evitar crashes

---

## 🛠️ Tecnologías

| Tecnología | Uso |
|---|---|
| Java | Lenguaje principal |
| SurfaceView | Renderizado del juego |
| Runnable / Thread | Game loop independiente |
| SurfaceHolder.Callback | Ciclo de vida del surface |
| Canvas / Paint | Dibujo de gráficos |
| MotionEvent | Detección de gestos táctiles |

---

## ⚙️ Requisitos

- Android Studio **Hedgehog** o superior
- SDK mínimo: **API 23** (Android 6.0)
- SDK objetivo: **API 34** (Android 14)
- Java 8+

---

## 📦 Instalación

### 1. Clonar el repositorio

```bash
git clone https://github.com/tu-usuario/SnakeGame.git
cd SnakeGame
```

### 2. Abrir en Android Studio

```
File → Open → selecciona la carpeta del proyecto
```

### 3. Sincronizar Gradle

Android Studio lo hará automáticamente. Si no:

```
File → Sync Project with Gradle Files
```

### 4. Ejecutar

Conecta un dispositivo Android o inicia un emulador y presiona ▶️ **Run** (`Shift + F10`).

---

## 📁 Estructura del proyecto

```
SnakeGame/
├── app/
│   └── src/
│       └── main/
│           ├── java/com/example/snakegame/
│           │   ├── MainActivity.java       # Actividad principal, ciclo de vida
│           │   └── SnakeView.java          # Lógica del juego completa
│           ├── res/
│           │   └── layout/
│           │       └── activity_main.xml   # Layout con SurfaceView
│           └── AndroidManifest.xml
└── build.gradle
```

---

## 🎮 Cómo jugar

| Acción | Control |
|---|---|
| ⬆️ Mover arriba | Desliza hacia arriba |
| ⬇️ Mover abajo | Desliza hacia abajo |
| ⬅️ Mover izquierda | Desliza hacia la izquierda |
| ➡️ Mover derecha | Desliza hacia la derecha |
| 🔄 Reiniciar | Toca la pantalla tras Game Over |

> ⚠️ La serpiente no puede girar 180° (sin vuelta atrás directa).

---

## 🏗️ Arquitectura

```
MainActivity
    └── SnakeView (SurfaceView + Runnable)
            ├── surfaceChanged()  →  initGame() + resume()
            ├── run()             →  loop: update() + draw()
            ├── update()          →  mueve serpiente, detecta colisiones
            ├── draw()            →  renderiza en Canvas
            └── onTouchEvent()    →  cambia dirección / reinicia
```

### Flujo del game loop

```
surfaceChanged
      │
      ▼
   initGame()  ←─────────────────┐
      │                          │
      ▼                          │
   resume() → Thread.start()     │
      │                          │
      ▼                          │
   run() loop:                   │
      ├── isInitialized? ──No──► sleep(50ms)
      ├── update() → mover, colisiones
      ├── draw()   → renderizar canvas
      └── isGameOver + touch ────┘
```

---

## 🐛 Problemas conocidos y soluciones

### App se cierra al abrir
**Causa:** `update()` se ejecutaba antes de inicializar la lista `snake`.  
**Solución:** Bandera `isInitialized` que bloquea el game loop hasta que `initGame()` termine correctamente.

### Error de compilación `minSdkVersion`
**Causa:** La librería `androidx.activity:activity:1.13.0` requiere mínimo API 23.  
**Solución:** Cambiar `minSdk 21` → `minSdk 23` en `build.gradle (Module :app)`.

### Race condition entre hilos
**Causa:** El thread de dibujo y el de lógica accedían a `snake` simultáneamente.  
**Solución:** Métodos `update()` y sección de dibujo de serpiente con `synchronized`.

---

## 🔮 Mejoras futuras

- [ ] Menú de inicio con animación
- [ ] Niveles de dificultad (velocidad progresiva)
- [ ] Récord guardado con `SharedPreferences`
- [ ] Efectos de sonido
- [ ] Vibración al comer / morir
- [ ] Modo oscuro / claro
- [ ] Tabla de puntuaciones

---

## 📄 Licencia

Este proyecto está bajo la licencia **MIT**. Consulta el archivo [LICENSE](LICENSE) para más detalles.

---

<p align="center">Hecho con Android Studio</p>
