# 🎮 Tres en Raya (Tic-Tac-Toe) - Android

Aplicación nativa de **Tres en Raya** desarrollada en **Kotlin** y **Jetpack Compose** con interfaz estilo **Dark Arcade**. Diseñada con arquitectura reactiva, animaciones fluidas e inteligencia artificial.

---

## ✨ Características principales

* **👥 Modos de juego:** Juega contra otra persona en el mismo dispositivo (**2 Jugadores**) o desafía a la máquina (**Contra IA**).
* **🤖 Inteligencia Artificial con Algoritmo Minimax:** Tres niveles de dificultad seleccionables:
  * **Fácil:** Movimientos aleatorios.
  * **Medio:** Combina jugadas estratégicas con movimientos al azar.
  * **Difícil:** Implementación completa de **Minimax** (invencible).
* **⚡ Modo Relámpago:** Temporizador opcional de **5 segundos** por turno con barra de progreso animada; si el tiempo se agota, el turno pasa automáticamente al rival.
* **🔥 Marcador acumulativo y Rachas:** Lleva el conteo de victorias de cada jugador y muestra una insignia de fuego (`🔥`) al lograr 2 o más victorias consecutivas.
* **🎉 Animaciones nativas:** Efecto de rebote elástico (`spring`) al colocar cada ficha y lluvia de confeti dibujada directamente con `Canvas` al ganar una ronda.
* **🛡️ Confirmación de seguridad:** Ventanas de advertencia (`AlertDialog`) antes de reiniciar una partida en curso o borrar los puntajes acumulados (`🗑️ 0-0`).

---

## 🛠️ Tecnologías utilizadas

* **Lenguaje:** Kotlin
* **Interfaz de usuario:** Jetpack Compose & Material Design 3
* **Asincronía:** Kotlin Coroutines (`LaunchedEffect`, `delay`)
* **Gráficos:** Compose `Canvas` API & Animations API

---

## 📂 Estructura del proyecto

```text
TresEnRaya/
└── app/src/main/java/com/example/tresenraya/
    └── MainActivity.kt   # Estados reactivos, interfaz Dark Arcade, animaciones e IA Minimax
```

---

## 🚀 Cómo ejecutar el proyecto

1. Clona este repositorio en tu computadora:
   ```bash
   git clone [https://github.com/TU-USUARIO/TresEnRaya.git](https://github.com/TU-USUARIO/TresEnRaya.git)
   ```
2. Abre la carpeta del proyecto en **Android Studio**.
3. Espera a que **Gradle** sincronice las dependencias.
4. Ejecuta la aplicación en un emulador o dispositivo Android (`Shift + F10`).
