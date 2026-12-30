# Arquitectura y Flujo de Fragments / Fragment Architecture & Flow

Documento técnico bilingüe (ES/EN) que explica la estructura de navegación de **Pausa**.
*Bilingual (ES/EN) technical document explaining **Pausa**'s navigation architecture.*

---

## 1. Diagrama de arquitectura / Architecture Diagram

```text
┌────────────────────────────────────────────────────────────────────┐
│                   MainActivity (AppCompatActivity)                 │
│  enableEdgeToEdge · WindowInsets · OnBackPressed · NightMode Sync  │
└───────────────┬───────────────────────────────────┬────────────────┘
                │                                   │
      ┌─────────▼──────────┐              ┌─────────▼──────────┐
      │ BottomNavigation   │              │  NavigationRail    │
      │ (< 700dp width)    │              │  (≥ 700dp width)   │
      └─────────┬──────────┘              └─────────┬──────────┘
                └──────────────────┬────────────────┘
                                   │ menu/bottom_nav_menu.xml
                                   ▼
                 ┌──────────────────────────────────┐
                 │     FragmentContainerView        │
                 │  add() + show()/hide() + fade    │
                 │  ┌───────────┬────────────────┐  │
                 │  │ Home      │ Focus          │  │
                 │  │ Fragment  │ Fragment       │  │
                 │  ├───────────┼────────────────┤  │
                 │  │ Breathe   │ Settings       │  │
                 │  │ Fragment  │ Fragment       │  │
                 │  └───────────┴────────────────┘  │
                 └─────────────────┬────────────────┘
                                   │ BasePausaFragment
                                   │ (ComposeView + activityViewModels())
                                   ▼
                 ┌──────────────────────────────────┐
                 │          PausaViewModel          │
                 │    StateFlow<PausaUiState>       │
                 │  Focus Timer · Breathing Engine  │
                 └────────┬────────────────┬────────┘
                          ▼                ▼
             ┌────────────────────┐ ┌────────────────────┐
             │ PreferencesRepo    │ │ FeedbackHelper     │
             │ (DataStore Prefs)  │ │ (Haptics & Tone)   │
             └────────────────────┘ └────────────────────┘
```

---

## 2. Ciclo de vida y navegación / Lifecycle & Navigation Flow

### Español
1. **Inicio**: `MainActivity` infla `activity_main.xml` (o `layout-w700dp/activity_main.xml` en pantallas anchas). Si `savedInstanceState == null`, agrega `HomeFragment` al `FragmentContainerView`.
2. **Selección desde barra inferior o rail**: Al tocar un ítem del menú (`nav_home`, `nav_focus`, `nav_breathe`, `nav_settings`), `MainActivity` llama a `viewModel.navigateTo(destination)`.
3. **Navegación iniciada desde un Fragment**: Por ejemplo, en `HomeFragment`, los atajos rápidos (`launchQuickFocus`, `launchQuickBreak`, `launchQuickBreathing`) actualizan `currentDestination` en `PausaViewModel`.
4. **Reacción centralizada**: `MainActivity` observa `uiState.currentDestination` mediante `repeatOnLifecycle(Lifecycle.State.STARTED)`:
   - Ejecuta `showDestinationFragment(destination)` usando `hide()` sobre los demás Fragments y `add()`/`show()` sobre el destino (con `setReorderingAllowed(true)` y fade).
   - Actualiza `selectedItemId` usando la bandera `isUpdatingSelection` para evitar bucles de eventos.
   - Activa `backPressedCallback` cuando el destino es distinto de `HOME`, de modo que el botón atrás regresa siempre a **Inicio**.
5. **Persistencia entre pestañas**: Al usar `show`/`hide` junto con un `PausaViewModel` de alcance de `Activity`, el temporizador de **Enfoque**, los ciclos de **Respirar** y la posición de scroll se conservan al cambiar de sección.

### English
1. **Launch**: `MainActivity` inflates `activity_main.xml` (or `layout-w700dp/activity_main.xml` on wide screens). When `savedInstanceState == null`, it adds `HomeFragment` into `FragmentContainerView`.
2. **Selection from bottom bar or rail**: Tapping a menu item (`nav_home`, `nav_focus`, `nav_breathe`, `nav_settings`) calls `viewModel.navigateTo(destination)`.
3. **In-Fragment navigation**: Quick-action cards inside `HomeFragment` (`launchQuickFocus`, `launchQuickBreak`, `launchQuickBreathing`) mutate `currentDestination` in `PausaViewModel`.
4. **Single source of truth**: `MainActivity` collects `uiState.currentDestination` inside `repeatOnLifecycle(Lifecycle.State.STARTED)`:
   - Runs `showDestinationFragment(destination)` using `hide()` on other Fragments and `add()`/`show()` on the target (with `setReorderingAllowed(true)` and fade animations).
   - Updates `selectedItemId` guarded by `isUpdatingSelection` to prevent feedback loops.
   - Enables `backPressedCallback` on non-home tabs so the system Back button always returns to **Inicio**.
5. **State retention across tabs**: Combining `show`/`hide` with an Activity-scoped `PausaViewModel` keeps the **Focus** countdown, **Breathing** session, and scroll state intact when switching tabs.

---

## 3. Destinos / Destinations

| Enum `AppDestination` | Menu ID | Fragment | Etiqueta / Label | Función / Purpose |
|---|---|---|---|---|
| `HOME` | `R.id.nav_home` | `HomeFragment` | Inicio | Resumen diario, progreso, atajos y citas |
| `FOCUS` | `R.id.nav_focus` | `FocusFragment` | Enfoque | Temporizador Pomodoro y bloques de hoy |
| `BREATHE` | `R.id.nav_breathe` | `BreatheFragment` | Respirar | Guía visual de respiración y patrones |
| `SETTINGS` | `R.id.nav_settings` | `SettingsFragment` | Ajustes | Tema, tiempos, meta diaria, háptica y sonido |

---

## 4. Edge-to-Edge y sincronización de tema / Edge-to-Edge & Theme Sync

- **ES**: `MainActivity` aplica `WindowInsetsCompat.Type.systemBars() or displayCutout()` al `FragmentContainerView`, reservando `navigationBars()` únicamente en `BottomNavigationView` (móvil) y márgenes izquierdo/verticales en `NavigationRailView` (tablet). Cuando cambia `preferences.themeMode`, se llama a `AppCompatDelegate.setDefaultNightMode(...)` y `BasePausaFragment` refleja el mismo estado en `PausaTheme`.
- **EN**: `MainActivity` applies `WindowInsetsCompat.Type.systemBars() or displayCutout()` to `FragmentContainerView`, reserving `navigationBars()` only on `BottomNavigationView` (compact) and side/vertical insets on `NavigationRailView` (wide). When `preferences.themeMode` changes, `AppCompatDelegate.setDefaultNightMode(...)` updates native chrome while `BasePausaFragment` mirrors the same value in `PausaTheme`.
