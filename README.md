# Himnario de la Iglesia

Aplicación Android nativa (Kotlin + Jetpack Compose) para guardar los himnos de la iglesia. Funciona sin internet y sin servicios de Google Play, por lo que trabaja bien en Huawei P30 Lite (Android 9 / EMUI 9) y en cualquier Android 8.0 o superior.

## Funciones

- Varias iglesias, cada una con su propio himnario. Se puede cambiar de iglesia activa en cualquier momento.
- Himnos con: nombre, letra, acordes, categoría, autor, ubicación y versículo(s) bíblicos.
- Acordes escritos entre corchetes dentro de la letra (`[G]Santo, [C]santo`). Se dibujan encima de la sílaba.
- Transporte de acordes: subir o bajar semitonos y volver al tono original.
- Insertar acordes con un selector de nota y cualidad (mayor, m, 7, m7, maj7, sus4, add9, dim).
- Buscar por nombre, letra, autor, categoría o versículo, sin importar acentos ni mayúsculas. Filtrar por categoría.
- Agregar, editar y eliminar himnos con confirmación.
- Compartir un himno como texto legible (selector de compartir de Android).
- Exportar una iglesia completa a JSON y compartirla; importar un JSON recibido (si la iglesia ya existe, suma los himnos y omite los repetidos).
- Tema claro y oscuro con estética propia (pergamino, vino y oro; títulos con serif).

### Cultos

- Cada iglesia puede crear cultos con **nombre y fecha/hora** (sugiere el próximo domingo a las 10:00).
- El culto guarda una **lista ordenada de himnos** elegidos del himnario de la iglesia.
- **Reordenar de forma interactiva**: mantén pulsado el asa ≡ de una tarjeta y arrástrala; también puedes usar el menú ⋮ (mover arriba, mover abajo, quitar). Las tarjetas se acomodan con animación.
- Lista de cultos separada en **Próximos** y **Anteriores**, con tarjeta de fecha, hora, etiqueta relativa (Hoy, Mañana, En N días…) y cantidad de himnos. El encabezado del himnario muestra el próximo culto.
- **Compartir el orden del culto** como texto por WhatsApp, correo, etc.
- **Modo culto**: presenta los himnos en orden a pantalla completa, con letra grande, acordes, transporte, botones Anterior/Siguiente, barra de progreso y pantalla siempre encendida. Al terminar muestra el resumen de lo cantado.
- Eliminar cultos con confirmación y aviso si hay cambios sin guardar.
- Migración de base de datos Room 1 → 2: los himnos existentes no se pierden.

### Panel de cantos

- **Dashboard por mes** al que se entra desde el encabezado del himnario ("Panel de cantos").
- Muestra los **himnos más repetidos** y las **categorías más repetidas** de los cultos, ordenados de mayor a menor, con número de veces, porcentaje y barra comparativa. Los empates se ordenan por nombre.
- El **periodo se elige en calendario**: botones Desde y Hasta con un calendario, flechas para mes anterior/siguiente y acceso directo al mes actual. Por defecto muestra el mes en curso.
- Solo cuentan los cultos de la iglesia activa cuya fecha de inicio cae dentro del periodo elegido.
- Las estadísticas se actualizan solas al crear, editar o borrar cultos e himnos (Flow reactivo de Room).
- El panel no necesita cambios en la base de datos: usa las tablas de cultos ya existentes.

## Arquitectura

```
app/src/main/java/com/himnario/iglesia/
├── HimnarioApp.kt            Application + contenedor de dependencias
├── MainActivity.kt
├── di/AppContainer.kt        Inyección manual (repositorios únicos)
├── domain/
│   ├── model/                Church, Hymn, WorshipService, ServiceStats
│   ├── repository/           Interfaces de repositorio
│   ├── chords/               ChordTransposer, ChordParser (algoritmos de acordes)
│   └── usecase/              ServiceTime, ServicePlanner, ServiceShareUseCase, ServiceStatsCalculator, StatsPeriod
├── data/
│   ├── local/                Room: entidades, DAOs, base de datos, mappers
│   ├── repository/           Implementaciones de los repositorios
│   ├── prefs/                Iglesia activa (SharedPreferences)
│   └── export/               JSON de exportación/importación (kotlinx.serialization)
└── ui/
    ├── theme/                Paleta, tipografía y formas
    ├── navigation/           Rutas y NavHost
    ├── components/           ChordLyrics (letra con acordes encima)
    ├── hymns/                Lista, detalle y editor (Pantalla + ViewModel)
    ├── churches/             Iglesias: agregar, editar, eliminar, exportar, importar
    ├── services/             Cultos: lista, planificador con arrastre y Modo culto
    ├── stats/                Panel de cantos: periodo en calendario, himnos y categorías más repetidos
    └── util/                 Compartir, portapapeles, búsqueda sin acentos, fechas
```

Patrones usados: MVVM con `StateFlow` y estado inmutable, repositorio, inyección de dependencias manual, `Flow` + `combine`/`flatMapLatest` para datos reactivos. Room con clave foránea en cascada (al borrar una iglesia se borran sus himnos).

## Compilar

Requisitos: JDK 17 y Android SDK con `platforms;android-34` y `build-tools;34.0.0`.

```bash
# local.properties con sdk.dir=/ruta/al/sdk  (no se sube al repositorio)
# Si no hay wrapper, generalo una vez:  gradle wrapper --gradle-version 8.9
./gradlew :app:assembleDebug          # APK de depuración
./gradlew :app:testDebugUnitTest      # pruebas de acordes
```

También se puede abrir la carpeta directamente en Android Studio (Ladybug o posterior).

La APK queda en `app/build/outputs/apk/debug/app-debug.apk`. En la carpeta `dist/` del repositorio hay una copia de la APK compilada.

## Instalar en el Huawei P30 Lite

1. Copia `himnario-iglesia-debug.apk` al teléfono (cable USB, Bluetooth o transferencia de archivos).
2. Abre el archivo con el Administrador de archivos del teléfono.
3. Acepta "Permitir instalar aplicaciones desconocidas" cuando lo pida EMUI.
4. Instala y abre **Himnario**.

La aplicación no pide permisos de internet ni de ubicación.

## Formato de los acordes

- `[G]`, `[C]`, `[Am7]`, `[F#sus4]`, `[D/F#]` se dibujan encima de la sílaba siguiente.
- El transporte cambia solo lo que está entre corchetes y es un acorde; `[Coro]` o `[N.C.]` no se tocan.
- Si un himno no tiene acordes, el botón de acordes no aparece.

## Formato de respaldo (JSON)

```json
{
  "format": "himnario-iglesia",
  "version": 1,
  "church": { "name": "Mi Iglesia", "location": "", "notes": "" },
  "hymns": [
    { "title": "Sublime gracia", "category": "Adoración", "author": "John Newton",
      "location": "Himno de ejemplo", "verses": "Efesios 2:8", "lyrics": "[G]Sublime gracia..." }
  ]
}
```
