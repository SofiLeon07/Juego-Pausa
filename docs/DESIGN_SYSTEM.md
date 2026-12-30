# Guía del Sistema de Diseño y Colores / Design System & Color Guide

Referencia visual bilingüe (ES/EN) para **Pausa**: estética editorial mediterránea cálida, serena y táctil.
*Bilingual (ES/EN) visual reference for **Pausa**: warm, serene, tactile Mediterranean editorial aesthetic.*

---

## 1. Dirección estética / Aesthetic Direction

- **ES**: Inspirada en lino cálido, cerámica de terracota y ramas de olivo/eucalipto. Prioriza aire visual, bordes redondeados suaves, tipografía editorial expresiva y micro-animaciones tranquilas.
- **EN**: Inspired by warm linen, terracotta ceramics, and olive/eucalyptus foliage. Prioritizes generous breathing room, soft rounded shapes, expressive editorial typography, and calm micro-animations.

---

## 2. Paleta de colores / Color Palette

Todos los tokens viven sincronizados entre Compose (`app/src/main/java/com/example/ui/theme/Color.kt`) y vistas nativas XML (`res/values/colors.xml` / `res/values-night/colors.xml`).
*All tokens are kept in sync between Compose (`Color.kt`) and native XML views (`values/colors.xml` / `values-night/colors.xml`).*

| Token / Rol | Modo Claro / Light | Modo Oscuro / Dark | Uso / Usage |
|---|---|---|---|
| `background` | `#F8F4EC` (Lino / Linen) | `#121714` (Ciprés / Cypress) | Fondo principal / App background |
| `surface` | `#FFFDF9` (Crema / Cream) | `#1A211D` (Superficie oscura) | Tarjetas, BottomNav y Rail |
| `surfaceVariant` | `#EDE6D9` (Travertino) | `#252E28` | Pistas de progreso y fondos suaves |
| `primary` | `#2F5D50` (Eucalipto) | `#8EC5B2` (Eucalipto claro) | Acción principal, reloj enfoque, ítem activo |
| `primaryContainer` | `#D5E6DF` | `#204238` | Píldora activa de navegación y citas |
| `onPrimaryContainer` | `#0E2C23` | `#CBE8DD` | Icono/texto sobre contenedor primario |
| `secondary` | `#C46A4A` (Terracota) | `#E6987B` | Acento cálido, descanso corto, progreso cumplido |
| `secondaryContainer` | `#F6DFD5` | `#5C2B19` | Tarjeta de descanso breve y chips seleccionados |
| `tertiary` | `#7B8E5C` (Oliva) | `#B6C694` | Descanso largo y pétalos de respiración |
| `onBackground` / `onSurface` | `#1E2420` | `#ECEFE9` | Texto principal / Primary ink |
| `onSurfaceVariant` | `#566058` | `#ABB5AC` | Subtítulos, iconos inactivos |
| `outlineVariant` | `#E6DEC9` | `#2D3730` | Divisores sutiles |

### Icono adaptativo / Adaptive Icon
- Fondo sólido muestreado exactamente de la esquina de la ilustración: `#2F574C`.
- Símbolo central seguro dentro de `66dp` sobre lienzo de `108dp`.

---

## 3. Tipografía / Typography

Fuentes empaquetadas localmente en `app/src/main/res/font/` (sin *Downloadable Fonts*).
*Locally bundled fonts inside `app/src/main/res/font/` (no Downloadable Fonts).*

| Familia / Family | Uso / Role | Estilos clave / Key Styles |
|---|---|---|
| **Fraunces** | Títulos editoriales, saludos y encabezados | `displayMedium` (36sp), `headlineLarge` (30sp), `headlineMedium` (24sp), `headlineSmall` (20sp) |
| **Plus Jakarta Sans** | Lectura, botones, tarjetas y navegación | `titleLarge` (18sp), `titleMedium` (15sp), `bodyLarge` (16sp), `bodyMedium` (14sp), `labelMedium` (12sp) |
| **JetBrains Mono** | Reloj Pomodoro y dígitos numéricos | `displayLarge` (54sp tabular, sin saltos de ancho) |

---

## 4. Formas y espaciado / Shapes & Spacing

- **Rejilla / Grid**: Múltiplos de `8dp` (`20dp` margen lateral de pantalla, `20dp` entre secciones, `12dp` entre tarjetas de acción).
- **Radios / Corner radii (`PausaShapes`)**:
  - `extraSmall`: `8dp`
  - `small`: `12dp`
  - `medium`: `20dp` (tarjetas de atajo, campos de texto, patrones)
  - `large`: `28dp` (tarjetas hero, progreso, dial, secciones de ajustes)
  - `extraLarge`: `36dp` (botones pill y cápsulas: `RoundedCornerShape(50)`)

---

## 5. Visualizaciones y movimiento / Visuals & Motion

- **Hero (`img_hero_sanctuary`)**: Fotografía editorial mediterránea con degradado vertical oscuro para garantizar contraste legible del texto blanco.
- **Dial de Enfoque (`FocusTimerDial`)**: Anillo dibujado en `Canvas` con `StrokeCap.Round`, color dinámico según modo y halo suave pulsante mientras `status == RUNNING`.
- **Flor de Respiración (`BreathingLotusOrb`)**: 6 pétalos translúcidos en `Canvas` que giran y escalan suavemente (`FastOutSlowInEasing`) según `INHALE`, `HOLD`, `EXHALE` y `REST`.
- **Transiciones / Transitions**: `Crossfade` suave (`fade_in`/`fade_out`) entre Fragments, `AnimatedContent` para citas y consejos de respiración, y `spring()` en progreso diario.

---

## 6. Accesibilidad y pruebas / Accessibility & Test Tags

- **Área táctil mínima / Minimum touch target**: `48.dp × 48.dp` en botones, chips, `IconButton`, `SegmentedButton` y elementos clicables.
- **Descripciones / Content descriptions**: Todas las imágenes e iconos con significado usan cadenas en `strings.xml`.
- **Etiquetas de prueba / Compose `testTag`s**:
  - Inicio: `hero_start_focus_button`, `quick_focus_card`, `quick_breathe_card`, `quick_break_card`, `next_quote_button`.
  - Enfoque: `focus_mode_*`, `focus_timer_display`, `focus_toggle_button`, `focus_reset_button`, `focus_skip_button`, `focus_preset_*`, `focus_intention_input`, `clear_intention_button`.
  - Respirar: `breathe_toggle_button`, `breathing_phase_label`, `breathe_cycle_*`, `breathing_pattern_*`.
  - Ajustes: `theme_mode_*`, `work_minutes_*`, `short_break_*`, `long_break_*`, `daily_goal_*`, `toggle_haptics`, `toggle_sound`, `toggle_autobreak`, `reset_today_stats_button`.
