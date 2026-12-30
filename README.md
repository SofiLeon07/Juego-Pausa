# Pausa — Enfoque, Respiración y Calma

**Pausa** es una aplicación Android en español construida con **Fragments**, **Bottom Navigation** (y `NavigationRail` adaptable en pantallas anchas), **Jetpack Compose (Material 3)** y **DataStore Preferences**. Ofrece un espacio tranquilo y sin distracciones para organizar bloques de enfoque profundo y practicar ejercicios de respiración guiada.

---

## Características principales

- **Inicio**: Saludo dinámico según la hora del día, fecha en español, tarjeta editorial principal, progreso hacia tu meta diaria con anillo circular animado, atajos rápidos y reflexiones renovables.
- **Enfoque (Temporizador Pomodoro)**:
  - Modos *Enfoque*, *Descanso corto* y *Descanso largo*.
  - Reloj circular animado con `Canvas` y dígitos tabulares (`JetBrains Mono`) sin deriva de tiempo (`SystemClock.elapsedRealtime()`).
  - Preajustes rápidos (`15`, `25`, `45`, `60 min`), campo de intención de la sesión y registro visual de bloques completados hoy.
- **Respirar (Guía visual)**:
  - Patrones *Cuadrada (4-4-4-4)*, *Relajante (4-7-8)*, *Coherente (5-5)* y *Claridad (4-2-4)*.
  - Flor orgánica animada en `Canvas` sincronizada con cada fase (*Inhala*, *Mantén*, *Exhala*, *Pausa*).
  - Selector de ciclos (`3`, `5`, `8`, `12`).
- **Ajustes (Persistidos en DataStore)**:
  - Tema visual: *Sistema*, *Claro* y *Oscuro* sincronizado entre vistas nativas y Compose.
  - Duraciones personalizadas y meta diaria de sesiones.
  - Interruptores de vibración háptica, sonido al finalizar y auto-inicio de descanso.
  - Opción para reiniciar el progreso de hoy.

---

## Navegación y arquitectura

La app utiliza una estructura híbrida limpia basada en **Android Fragments** + **Jetpack Compose**:

- `MainActivity` (`AppCompatActivity`) gestiona:
  - `FragmentContainerView` con transacciones `add` / `show` / `hide` para preservar estado entre pestañas.
  - `BottomNavigationView` en teléfonos (`< 700dp`) y `NavigationRailView` en tablets o pantallas horizontales anchas (`≥ 700dp`).
  - Manejo de *edge-to-edge* y botón atrás del sistema (`OnBackPressedCallback`) que regresa siempre a **Inicio**.
  - Sincronización de tema con `AppCompatDelegate.setDefaultNightMode(...)`.
- Cuatro Fragments independientes (`HomeFragment`, `FocusFragment`, `BreatheFragment`, `SettingsFragment`) que heredan de `BasePausaFragment` y comparten una única instancia de `PausaViewModel` (`activityViewModels()`).

---

## Estructura del repositorio

```text
.
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/com/example/
│       │   │   ├── data/                # PreferencesRepository (DataStore)
│       │   │   ├── model/               # Modelos, patrones y PausaUiState
│       │   │   ├── ui/
│       │   │   │   ├── fragments/       # Base, Home, Focus, Breathe, Settings
│       │   │   │   ├── screens/         # Pantallas en Jetpack Compose
│       │   │   │   ├── theme/           # Paleta, tipografía y PausaTheme
│       │   │   │   └── PausaViewModel.kt
│       │   │   ├── util/                # FeedbackHelper (háptica y tono)
│       │   │   └── MainActivity.kt
│       │   └── res/
│       │       ├── color/               # Selectores de color de navegación
│       │       ├── drawable/            # Iconos vectoriales y arte generado
│       │       ├── font/                # Fraunces, Plus Jakarta Sans, JetBrains Mono
│       │       ├── layout/              # activity_main.xml (BottomNavigationView)
│       │       ├── layout-w700dp/       # activity_main.xml (NavigationRailView)
│       │       ├── menu/                # bottom_nav_menu.xml (en español)
│       │       ├── values/              # Strings, colores y tema claro
│       │       └── values-night/        # Colores para tema oscuro
│       └── test/java/com/example/       # Pruebas unitarias y Robolectric
├── docs/
│   ├── ARCHITECTURE_FRAGMENTS.md        # Arquitectura y flujo de Fragments (ES/EN)
│   └── DESIGN_SYSTEM.md                 # Paleta, tipografía y accesibilidad (ES/EN)
├── CLAUDE.md                            # Guía bilingüe para Claude Code
└── README.md
```

---

## Requisitos y comandos

- **Android Studio** reciente con **JDK 11+** (o superior compatible con Gradle del proyecto).
- `minSdk`: **24** · `targetSdk` / `compileSdk`: **37**

```bash
# Compilar en modo debug
./gradlew :app:assembleDebug

# Ejecutar pruebas unitarias y Robolectric en JVM (sin emulador)
./gradlew :app:testDebugUnitTest
```

---

## Documentación adicional

- [`CLAUDE.md`](CLAUDE.md): Contexto técnico y reglas del repositorio para trabajar con **Claude Code**.
- [`docs/ARCHITECTURE_FRAGMENTS.md`](docs/ARCHITECTURE_FRAGMENTS.md): Flujo detallado de Fragments, `BottomNavigationView`, `NavigationRailView` y `PausaViewModel`.
- [`docs/DESIGN_SYSTEM.md`](docs/DESIGN_SYSTEM.md): Tokens de color claro/oscuro, tipografía, espaciado y accesibilidad.

---

## Uso con Claude Code

Al clonar este repositorio de GitHub y abrir la carpeta raíz en tu terminal, ejecuta:

```bash
claude
```

Claude Code detectará y cargará automáticamente el archivo `CLAUDE.md` con la arquitectura, convenciones y comandos de compilación/pruebas del proyecto.
