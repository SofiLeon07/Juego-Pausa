# CLAUDE.md

Guía de contexto operativo para **Claude Code** al trabajar en **Pausa** (aplicación Android de enfoque y respiración guiada en español).
*Operational context guide for **Claude Code** when working on **Pausa** (a Spanish-language Android focus and guided breathing app).*

---

## 1. Resumen del proyecto / Project Overview

- **Nombre / Name**: `Pausa`
- **Package / Namespace**: `com.example` (`applicationId = "com.aistudio.pausacalma.vxrmpt"`)
- **Idioma de la interfaz / App UI language**: Español (`app/src/main/res/values/strings.xml`)
- **SDK**: `minSdk = 24`, `targetSdk = 37`, `compileSdk = 37`, Java 11
- **Stack**: Kotlin, AndroidX AppCompat + Fragments, Material Components (`BottomNavigationView` / `NavigationRailView`), Jetpack Compose (Material 3) inside `ComposeView`, DataStore Preferences, Coil 2, Coroutines/StateFlow, Robolectric 4.16.1.

---

## 2. Comandos esenciales / Essential Commands

```bash
# Compilar APK debug / Build debug APK
./gradlew :app:assembleDebug

# Ejecutar pruebas unitarias y Robolectric en JVM / Run local JVM & Robolectric tests
./gradlew :app:testDebugUnitTest

# Ejecutar solo las pruebas del ViewModel / Run ViewModel tests only
./gradlew :app:testDebugUnitTest --tests "com.example.PausaViewModelTest"

# Revisar lint de Android / Run Android Lint
./gradlew :app:lintDebug
```

> **Nota / Note**: No crear ni editar `local.properties`. No ejecutar `adb` ni pruebas instrumentadas en emulador dentro de entornos sin emulador; usar Robolectric con `@Config(sdk = [36])`.
> *Do not create or edit `local.properties`. Avoid emulator/adb instrumented tests in headless environments; use Robolectric pinned to `@Config(sdk = [36])`.*

---

## 3. Arquitectura principal / Core Architecture

Consulta el diagrama y flujo detallado en [`docs/ARCHITECTURE_FRAGMENTS.md`](docs/ARCHITECTURE_FRAGMENTS.md).
*See the detailed diagram and flow in [`docs/ARCHITECTURE_FRAGMENTS.md`](docs/ARCHITECTURE_FRAGMENTS.md).*

1. **Shell nativo con Fragments / Native Fragment shell**:
   - `MainActivity` extiende `AppCompatActivity`, activa `enableEdgeToEdge()` e infla:
     - `res/layout/activity_main.xml` → `FragmentContainerView` + `BottomNavigationView` (`< 700dp`).
     - `res/layout-w700dp/activity_main.xml` → `NavigationRailView` + `FragmentContainerView` (`≥ 700dp`).
   - Las pestañas usan `res/menu/bottom_nav_menu.xml` con etiquetas en español: **Inicio**, **Enfoque**, **Respirar**, **Ajustes**.
   - Las transacciones usan `add()` + `show()`/`hide()` (con fade suave) para conservar estado de scroll y mantener activos los temporizadores.
2. **Fragments con ComposeView / Fragments hosting ComposeView**:
   - `BasePausaFragment` encapsula `ComposeView` con `ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed`, resuelve `PausaViewModel` mediante `activityViewModels()`, envuelve el contenido en `PausaTheme` y dibuja el fondo degradado cálido.
   - Subclases: `HomeFragment`, `FocusFragment`, `BreatheFragment`, `SettingsFragment`.
3. **Estado único compartido / Single shared state**:
   - `PausaViewModel` (`AndroidViewModel`) expone `StateFlow<PausaUiState>` con:
     - `currentDestination` (sincronizado bidireccionalmente con `MainActivity` y `OnBackPressedCallback`).
     - `focus` (temporizador Pomodoro sin deriva usando `SystemClock.elapsedRealtime()`).
     - `breathing` (máquina de fases para patrones `4-4-4-4`, `4-7-8`, `5-5`, `4-2-4`).
     - `preferences` (persistidas vía `PreferencesRepository` con DataStore Preferences).
     - `quoteIndex` (reflexiones curadas en español).
4. **Retroalimentación / Feedback**:
   - `FeedbackHelper` gestiona pulsos hápticos (`VIBRATE`) y tono breve (`ToneGenerator`), respetando los interruptores de Ajustes.

---

## 4. Sistema de diseño y UI / Design System & UI Rules

Revisa todos los tokens hexadecimales, tipografía y reglas visuales en [`docs/DESIGN_SYSTEM.md`](docs/DESIGN_SYSTEM.md).
*Review all hex tokens, typography, and visual rules in [`docs/DESIGN_SYSTEM.md`](docs/DESIGN_SYSTEM.md).*

- **Paleta / Palette**: Lino cálido (`#F8F4EC`) / Ciprés nocturno (`#121714`), Eucalipto primario (`#2F5D50` / `#8EC5B2`), Terracota secundaria (`#C46A4A` / `#E6987B`), Oliva terciario (`#7B8E5C` / `#B6C694`).
- **Tipografías locales / Local fonts** (`app/src/main/res/font/`): `Fraunces` (títulos editoriales), `Plus Jakarta Sans` (UI y lectura), `JetBrains Mono` (números tabulares del reloj). **No** usar `ui-text-google-fonts`.
- **Sincronización de tema / Theme sync**: Al cambiar `ThemeMode` (`SYSTEM`, `LIGHT`, `DARK`) se actualiza tanto `AppCompatDelegate.setDefaultNightMode(...)` (barra inferior/rail y `colors.xml` / `values-night/colors.xml`) como `PausaTheme` en Compose.
- **No codificar colores en Composables / No hardcoded hex colors**: Usar siempre `MaterialTheme.colorScheme`.

---

## 5. Convenciones y reglas clave / Conventions & Guardrails

- **Strings**: Todo texto visible en `app/src/main/res/values/strings.xml` (español).
- **Accesibilidad / Accessibility**:
  - Área táctil mínima de `48.dp × 48.dp` en todos los controles interactivos.
  - `contentDescription` significativa en `Icon`, `IconButton` e `Image` relevantes.
  - `Modifier.testTag("snake_case")` en botones, tarjetas, chips y campos interactivos principales.
- **Edge-to-Edge**: Mantener `WindowInsets` en `MainActivity` sin doble padding en `BottomNavigationView` ni `NavigationRailView`.
- **Imágenes / Images**: Cargar drawables raster (`img_hero_sanctuary`, `img_breath_calm`) con `coil.compose.AsyncImage` y `LocalInspectionMode` para `@Preview`.
- **Build & Signing**: No modificar `signingConfigs`, `debug.keystore`, ni `majorCapabilities` en `metadata.json`.
- **Sincronía de nombre / App name sync**: Si cambia `app_name` en `strings.xml`, actualizar también `name` en `metadata.json`.
- **Pruebas Robolectric / Robolectric tests**: Mantener `@Config(sdk = [36])` (Robolectric 4.16.1 no soporta API 37).

---

## 6. Lista rápida antes de confirmar cambios / Pre-Commit Checklist

- [ ] Los textos nuevos de UI están en `res/values/strings.xml` en español.
- [ ] Los colores funcionan correctamente en modo claro (`values/`) y oscuro (`values-night/` + `Color.kt`).
- [ ] El cambio respeta la navegación por Fragments y mantiene sincronizado `currentDestination`.
- [ ] `./gradlew :app:testDebugUnitTest` y `./gradlew :app:assembleDebug` finalizan sin errores.
- [ ] Si se añadió un permiso o dependencia nueva, se justificó y no rompe políticas de Google Play.
