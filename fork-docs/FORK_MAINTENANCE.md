# Guía de mantenimiento del fork

## 1. Objetivo

Este documento describe las modificaciones propias introducidas en este fork de Olauncher respecto al repositorio original.

Su objetivo es garantizar que:

- Las funcionalidades añadidas se conserven al incorporar actualizaciones del repositorio original.
- Los cambios realizados puedan entenderse sin depender de conversaciones anteriores con una IA.
- Las modificaciones puedan reproducirse o adaptarse cuando sea necesario.
- El fork permanezca lo más próximo posible al proyecto original.
- El mantenimiento y la sincronización puedan realizarse de forma incremental.

Este documento es una referencia técnica viva y debe actualizarse siempre que se añada, modifique o elimine una funcionalidad propia.

## 2. Principios fundamentales de mantenimiento

1. **Cambios mínimos:** modificar el menor número posible de archivos.
2. **Compatibilidad con upstream:** conservar la arquitectura y el comportamiento originales siempre que sea posible.
3. **Sin refactorizaciones innecesarias:** no reorganizar el código existente salvo que sea estrictamente necesario.
4. **Separación de funcionalidades:** mantener las funcionalidades propias diferenciadas de las originales siempre que resulte práctico.
5. **Reproducibilidad:** documentar suficientemente cada modificación importante para poder comprenderla y reproducirla.
6. **Prevención de regresiones:** garantizar que las funcionalidades originales sigan funcionando.
7. **Implementación incremental:** preferir cambios pequeños que puedan verificarse de forma independiente.
8. **Documentación sincronizada:** la documentación debe reflejar siempre el estado real del código.

## 3. Información del repositorio

Datos comprobados en Git y en la configuración real del proyecto a 2026-12-08.

| Propiedad | Valor |
|---|---|
| Proyecto original | Olauncher |
| Repositorio original (upstream) | `https://github.com/tanujnotes/Olauncher.git` |
| Repositorio del fork | `https://github.com/ryosoftware/Olauncher.git` |
| Ruta local | `/home/roberto/Android/Projects/Olauncher` |
| Rama principal de desarrollo | `master` |
| Rama de upstream | No configurada; el remoto `origin` apunta al fork |
| Commit original de referencia | `2606973` (v6.11.5) |
| Último commit de upstream integrado | `480d897` (merge `fbad0fd`, 2026-11-20; incluye `51bd5b2` y PR #791) |
| Commit actual del fork | `6192b69` (tag `v6.11.5-6`) |
| Lenguaje principal | Kotlin |
| Sistema de construcción | Gradle 8.9.1, Android Gradle Plugin 8.9.1 |
| SDK | compileSdk 36, minSdk 24, targetSdk 36 |
| Versión actual en el árbol de trabajo | versionCode 117, versionName `v6.11.5-8` |

El fork está por delante de `2606973` (última referencia documentada: 29 commits hasta `c828508`). Ya se ha integrado un merge de upstream (`fbad0fd`). `origin` apunta al repositorio del fork; no hay remoto `upstream` configurado y habrá que añadirlo antes de la próxima sincronización. Hay cambios propios sin commit (MOD-018).

## 4. Resumen de funcionalidades propias

| Funcionalidad | Estado | Documentación |
|---|---|---|
| Gestión avanzada de carpetas | Implementada; validación manual en curso | `../FOLDER_FEATURE.md` |
| Backup/restore manual de ajustes | Implementada; validación manual pendiente | Este documento |
| Vibración al abrir el App Drawer | Implementada; validación manual pendiente | Este documento |

Estados posibles: Planificada, En desarrollo, Implementada, Probada, Necesita adaptación, Obsoleta.

## 5. Registro de modificaciones propias

| ID | Modificación | Estado | Archivos principales | Commits |
|---|---|---|---|---|
| MOD-001 | Núcleo de datos y persistencia de carpetas | Implementada / probada | `folders/FolderStore.kt`, `FolderRepository.kt`, `FolderItem.kt`, `FolderContent.kt`, tests | `7a7eb43` |
| MOD-002 | Visualización, ordenación y navegación en el App Drawer | Implementada / probada | `FolderDrawerController.kt`, `AppDrawerAdapter.kt`, `AppDrawerFragment.kt`, layouts, `nav_graph.xml` | `163128b` |
| MOD-003 | Creación, selector, renombrado y retirada de carpetas | Implementada / probada | `FolderPickerFragment.kt`, `FolderPickerAdapter.kt`, `FolderDialogs.kt`, `FolderArgs.kt`, recursos | `095ba5c`, `2b6c64f` |
| MOD-004 | Carpetas en escritorio y acciones de swipe | Implementada / probada | `HomeFragment.kt`, `FolderRepository.kt` | `452cd3d` |
| MOD-005 | Correcciones de refresco, transición y scroll | Implementada / probada | `AppDrawerFragment.kt`, `AppDrawerAdapter.kt`, `adapter_app_drawer.xml` | `c55f5a9` |
| MOD-006 | `showFoldersFirst` por defecto `false` | Decisión de producto | `FolderRepository.kt` | `dac1090` |
| MOD-007 | Optimización del renderizado de contenido de carpetas | Probada por compilación; validación manual pendiente | `AppDrawerFragment.kt`, `FolderDrawerController.kt` | `6fc1019` |
| MOD-008 | Ocultar el header del buscador dentro de carpetas | Obsoleta; revertida por MOD-011 | `AppDrawerFragment.kt`, `fragment_app_drawer.xml`, `layout-land/fragment_app_drawer.xml` | `0dc1c57` |
| MOD-009 | Mover una carpeta anidada a la raíz desde el selector | Implementada / probada | `FolderStore.kt`, `FolderRepository.kt`, `FolderPickerFragment.kt`, `FolderPickerAdapter.kt`, `strings_folders.xml` | `c1ea348` |
| MOD-010 | Preferencia interna de teclado automático dentro de carpetas | Implementada; validación manual pendiente | `FolderRepository.kt`, `FolderDrawerController.kt`, `AppDrawerFragment.kt` | `3836b32` |
| MOD-011 | Búsqueda recursiva en carpetas y subcarpetas | Implementada; validación manual pendiente | `FolderStore.kt`, `FolderDrawerController.kt`, `AppDrawerAdapter.kt`, `AppDrawerFragment.kt`, tests | `3836b32` |
| MOD-012 | Eliminar warning de `RecyclerView.scrollTo` en las transiciones del App Drawer | Implementada; validación manual pendiente | `res/layout/fragment_app_drawer.xml`, `res/layout-land/fragment_app_drawer.xml`, `app/build.gradle` | `5719143` |
| MOD-013 | Backup/restore manual de ajustes en JSON | Implementada; validación manual pendiente | `backup/PrefsBackup.kt`, `backup/BackupRestoreController.kt`, `SettingsFragment.kt`, layouts, strings, tests | `107ee5b` |
| MOD-014 | Evitar que el App Drawer quede vacío al volver del selector de carpetas | Implementada; validación manual pendiente | `AppDrawerAdapter.kt` | `8994e2f` |
| MOD-015 | Escalar el indicador de carpeta con el tamaño de texto | Implementada; validación manual pendiente | `AppDrawerAdapter.kt`, `app/build.gradle` | `6192b69` |
| MOD-016 | Rechazar entrada de búsqueda sin coincidencias en el App Drawer | Implementada; validada manualmente por el usuario | `AppDrawerFragment.kt`, `AndroidManifest.xml` | `d8061a3` |
| MOD-017 | Vibración háptica al abrir el App Drawer con swipe up | Implementada; validación manual pendiente | `helper/Extensions.kt`, `ui/HomeFragment.kt`, `ui/AppDrawerFragment.kt` | `c828508` |
| MOD-018 | Vibración háptica sutil al tocar elementos de lista/escritorio | Implementada; validación manual pendiente | `ui/AppDrawerAdapter.kt`, `ui/HomeFragment.kt`, `folders/FolderPickerAdapter.kt` | pendiente (sin commit) |

### Detalles relevantes

- **MOD-001:** jerarquía de un solo padre; contador de referencias derivado de padre/raíz, escritorio y swipe; serialización `folders-v1`; autocorrección de ciclos, huérfanas y referencias colgantes.
- **MOD-002:** las carpetas se representan como `AppModel.App` con marcador `folder:<id>` para no modificar `AppModel` ni `DiffUtil`; pila de navegación en `FolderDrawerController`; el título muestra solo el nombre de la carpeta actual.
- **MOD-003:** selector a pantalla completa con rutas completas y «New folder» al final; creación en raíz; reutilización de nombres duplicados por nivel; etiqueta dinámica Quitar/Borrar; el pinned-shortcut solo se desancla desde la raíz.
- **MOD-004:** referencias de escritorio/swipe derivadas de los slots reales; apertura directa de la carpeta desde el App Drawer.
- **MOD-005:** se refresca el contenido al cambiar nombres; se enlazan filas con la lista comprometida del adapter; el scroll se aplica tras el commit de la lista.
- **MOD-006:** el fork usa por defecto orden mixto (`false`), mientras la especificación proponía `true`.
- **MOD-007:** se elimina el escaneo completo de apps al abrir carpeta; se reutilizan `currentAppList` y `viewModel.hiddenApps`; se evita el filtro redundante y se cachea el `Collator`.
- **MOD-008:** quedó obsoleta con MOD-011. Ocultaba la fila del buscador dentro de carpetas para ganar altura; ahora la barra vuelve a mostrarse para permitir la búsqueda recursiva. El nombre de la carpeta sigue como título superior.
- **MOD-009:** el selector muestra «Mover a la raíz» como primera fila solo cuando el elemento es una carpeta anidada. Reutiliza `moveFolder(id, null)`, que traspasa la pertenencia jerárquica de forma atómica. Si ya existe una carpeta homónima en la raíz, devuelve `NAME_CONFLICT` y no modifica nada. «New folder» sigue al final.
- **MOD-010:** clave `FOLDERS_SHOW_KEYBOARD_IN_FOLDERS` en el mismo `SharedPreferences`, expuesta por `FolderRepository.showKeyboardInFolders` y `FolderDrawerController.showKeyboardInFolders`. Valor por defecto `false`. Solo tiene efecto combinada con `autoShowKeyboard`: el teclado automático dentro de una carpeta requiere ambas. Sin interfaz de usuario.
- **MOD-011:** la búsqueda incluye el contenido de las carpetas del nivel actual y de todas sus subcarpetas, además de las filas de carpeta de esos subniveles. `FolderStore.subtreeFolderIds/subtreeItemIds` recorren el subárbol; `FolderDrawerController.searchItems` construye el corpus deduplicado por identidad. `AppDrawerAdapter` filtra sobre ese corpus y mantiene la lista visible cuando la consulta está vacía. La barra de búsqueda vuelve a mostrarse dentro de carpetas (revierte MOD-008).
- **MOD-012:** la raíz del App Drawer conserva `animateLayoutChanges="true"`. Al ser el `RecyclerView` hijo directo, cada `LayoutTransition` (abrir/cerrar carpeta, cambio de visibilidad de `folderPath`, refresco de lista) llamaba a `View.scrollTo()` sobre él y `RecyclerView` registraba `RecyclerView does not support scrolling to an absolute position`. Se intercala un `FrameLayout` envolvente que recibe la animación; el RecyclerView queda como nieto y deja de recibir `scrollTo`. No cambia el comportamiento ni las animaciones. El mismo commit incluye el bump de versión a `v6.11.5-3`.
- **MOD-013:** backup/restore manual de **todas** las preferencias de `app.olauncher` en un JSON legible versionado. `PrefsBackup` conserva el tipo de cada valor (`Boolean`, `Int`, `Long`, `Float`, `String`, `Set<String>`), valida formato/versión y restaura con `clear()` + escritura + `commit()` en una sola operación. `BackupRestoreController` encapsula el selector SAF, la E/S, el diálogo de confirmación y el refresco; `SettingsFragment` solo lo instancia y delega. Tras restaurar se reprograma o cancela el worker de wallpaper y se recrea la actividad. No se hace copia automática previa ni se modifica la versión de la app. Para que el selector SAF no destruya el fragmento que espera el resultado, `MainActivity` expone `setKeepScreenOnStop`; con el flag activo, `onStop` y `onUserLeaveHint` no vuelven a Home. El flag se limpia en `onStart` y al recibir el resultado.
- **MOD-014:** al volver de `FolderPickerFragment`, la restauración de la vista del `SearchView` dispara un filtro con query vacía antes de que `onStart` popule el adapter. Ese filtro se ejecuta sobre una lista vacía y su resultado podía publicarse después de `setAppList`, dejando el App Drawer en blanco hasta cerrarlo y reabrirlo. `AppDrawerAdapter` mantiene una versión de lista (`AtomicInteger`) y descarta los resultados de filtros lanzados antes de la última actualización; además ignora un resultado vacío con query vacía si la lista actual ya tiene elementos. No cambia el comportamiento de búsqueda normal.
- **MOD-015:** el chevron de carpeta se dibuja como drawable `ic_chevron_right` con límites proporcionales al `textSize` de la etiqueta (`textSize * 0.7`, máximo 24 dp) y se limpia en las filas que no son carpeta. Evita que el indicador quede desproporcionado cuando el usuario cambia el tamaño de texto. El mismo commit sube la versión a `v6.11.5-6`.
- **MOD-016:** al escribir en la búsqueda del App Drawer, si el nuevo texto no produce coincidencias se rechaza el carácter añadido, se restaura la última consulta aceptada y se emite una vibración corta. La comprobación es síncrona y local a `AppDrawerFragment`, reutilizando `appLabelMatches` sobre `adapter.searchCorpus ?: adapter.appsList` (misma fuente que el filtro, con corpus recursivo de MOD-011). No se bloquean borrados, composición IME/CJK ni consultas que empiezan por `!`. Se añade `android.permission.VIBRATE`. El cambio es deliberadamente pequeño para minimizar conflictos con upstream.
- **MOD-017:** extensión `Context.vibrateTap(durationMs: Long = 15L, useTick: Boolean = true)` en `helper/Extensions.kt` que centraliza la vibración (compatibilidad: `VibratorManager` desde API 31, `VibrationEffect` desde API 26, fallback anterior, sin vibrar si `hasVibrator()` es falso y excepciones silenciadas). Por defecto usa `VibrationEffect.EFFECT_TICK` en API 29+ y, si no está disponible o falla, cae a `createOneShot(durationMs, DEFAULT_AMPLITUDE)` (fallback 15 ms); en <26 usa `vibrator.vibrate(durationMs)`. `HomeFragment.showAppList()` invoca `vibrateTap()` al inicio solo cuando `flag == FLAG_LAUNCH_APP`, por lo que vibra el swipe up hacia el App Drawer y no vibran los pickers de selección de app, la navegación desde Ajustes ni la apertura de carpetas. No añade preferencia ni interfaz; reutiliza el permiso `VIBRATE` de MOD-016.
- **MOD-018:** feedback háptico sutil (tick por defecto, fallback 15 ms) al tocar elementos lanzables o ejecutar gestos de acción. En el App Drawer (`AppDrawerAdapter`) vibra solo en el tap real de una fila (`appTitle.setOnClickListener`), no en el auto-launch por búsqueda (que invoca `appClickListener` directo). En la pantalla de inicio (`HomeFragment`) vibra al tocar un slot de app (`homeAppClicked`) y al tocar reloj, fecha o tiempo de pantalla; también vibra al deslizar izquierda/derecha solo cuando el gesto está habilitado (incluidos fallbacks de cámara/teléfono) y al doble toque solo cuando `lockModeOn` está activado, justo antes de bloquear. No vibra en gestos deshabilitados, long-press ni en `Set default launcher`. En el selector de carpetas (`FolderPickerAdapter`) vibra al tocar una carpeta, «Mover a la raíz» o «Nueva carpeta». La búsqueda sin coincidencias conserva un one-shot explícito de 40 ms (`vibrateTap(durationMs = 40L, useTick = false)`) para distinguir el rechazo. Reutiliza `vibrateTap()` y el permiso `VIBRATE`; no añade preferencia ni interfaz.

## 6. Arquitectura y decisiones de implementación

- **Separación por paquete:** toda la lógica nueva vive en `app/src/main/java/app/olauncher/folders/`.
- **Un solo padre:** el padre se deriva de la lista de hijos. No se almacena un contador de referencias; se calcula a partir de padre existente y referencias externas. Es equivalente al contador persistente de la especificación y evita desincronización.
- **Persistencia sin tocar `Prefs`:** `FolderRepository` usa el mismo `SharedPreferences` (`app.olauncher`) con claves propias: `FOLDERS_DATA`, `FOLDERS_ALLOW_DUPLICATE_ITEMS`, `FOLDERS_SHOW_FOLDERS_FIRST`, `FOLDERS_SHOW_KEYBOARD_IN_FOLDERS`.
- **Referencias externas:** se reconstruyen en cada carga desde los slots reales de escritorio y swipe; las claves legacy no se usan.
- **Representación de fila de carpeta:** `AppModel.App` con `appPackage = folder:<id>`. Se evita modificar `AppModel`, `DiffUtil`, `MainViewModel`, `Prefs` y otras clases originales.
- **Navegación:** pila interna en el fragmento, con `OnBackPressedCallback`; al volver del selector se restaura la ruta mediante `savedStateHandle`.
- **Contenido de carpeta:** se resuelve con `currentAppList + viewModel.hiddenApps`; no se vuelve a ejecutar `getAppsList` al abrir carpetas.
- **Selector:** `FolderPickerFragment` reutiliza el layout visual del App Drawer; las rutas se muestran completas y se excluyen destinos que crearían ciclos.
- **Búsqueda:** en raíz, selector y dentro de carpetas. Desde cualquier nivel busca en los elementos de ese nivel y en el contenido de sus carpetas y subcarpetas; el corpus se resuelve con `apps + hiddenApps` y se deduplica por identidad.
- **Teclado en carpetas:** `autoShowKeyboard` sigue siendo la preferencia global; `FOLDERS_SHOW_KEYBOARD_IN_FOLDERS` decide si el teclado se muestra automáticamente dentro de carpetas. Por defecto no.
- **Backup/restore:** `backup/PrefsBackup.kt` es el núcleo sin UI; `backup/BackupRestoreController.kt` concentra selector SAF, diálogos y E/S. Se copia el `SharedPreferences` completo, incluidas las claves dinámicas de renombrado, `FOLDERS_DATA` y los slots de escritorio/swipe. El restore sustituye todas las claves; las referencias de carpetas se reconcilian al volver a cargar.
- **Pinned-shortcuts:** Android solo muestra al launcher los shortcuts fijados por él mismo. Los fijados por otro launcher requieren volver a fijarse desde la app de origen.

## 7. Inventario de archivos modificados

Comprobado con `git diff 2606973..HEAD` y el árbol de trabajo.

| Archivo | Funcionalidad | Motivo | Riesgo de conflicto |
|---|---|---|---|
| `app/src/main/java/app/olauncher/folders/` (10 archivos) | Carpetas | Lógica nueva aislada | Bajo |
| `app/src/test/java/app/olauncher/folders/` (2 archivos) | Carpetas | Pruebas del modelo | Bajo |
| `app/src/main/java/app/olauncher/backup/` (2 archivos) | Backup/restore | Núcleo JSON y controlador de UI aislados | Bajo |
| `app/src/test/java/app/olauncher/backup/PrefsBackupTest.kt` | Backup/restore | Pruebas de serialización | Bajo |
| `app/src/main/java/app/olauncher/helper/Extensions.kt` | Vibración | Helper compartido por la búsqueda sin coincidencias y la apertura del drawer (MOD-017) | Bajo |
| `ui/SettingsFragment.kt` | Carpetas y backup/restore | Navegación, selector, teclado, refresco y enlace del backup | Alto |
| `MainActivity.kt` | Backup/restore | Evitar volver a Home mientras el selector SAF está abierto | Medio |
| `ui/AppDrawerAdapter.kt` | Carpetas / haptics | Indicador, acciones, etiquetas, enlace de filas, corpus de búsqueda, filtro versionado (MOD-014), escalado del chevron (MOD-015) y vibración sutil al tocar fila (MOD-018) | Alto |
| `ui/AppDrawerFragment.kt` | Carpetas / búsqueda | Navegación, selector, teclado, refresco, rechazo de búsqueda sin coincidencias y delegación de la vibración (MOD-017) | Alto |
| `ui/HomeFragment.kt` | Carpetas / vibración | Carpetas en escritorio y swipe; vibración al abrir el drawer (MOD-017) y vibración sutil al tocar elementos del escritorio (MOD-018) | Medio |
| `folders/FolderPickerAdapter.kt` | Carpetas / haptics | Selector de carpetas; vibración sutil al tocar destino/acciones (MOD-018) | Bajo |
| `app/src/main/AndroidManifest.xml` | Búsqueda/App Drawer | Permiso `VIBRATE` para feedback al rechazar búsqueda sin coincidencias y a la apertura del drawer (MOD-017) | Bajo |
| `res/layout/adapter_app_drawer.xml` | Carpetas | Celda «Carpeta» | Medio |
| `res/layout/fragment_app_drawer.xml` y `layout-land/...` | Carpetas | Título de carpeta, `searchRow` y wrapper del RecyclerView (MOD-012) | Medio |
| `res/layout/fragment_settings.xml` y `layout-land/...` | Backup/restore | Un `<include>` del bloque de backup | Medio |
| `res/layout/settings_backup_section.xml` | Backup/restore | Bloque visual aislado | Bajo |
| `res/navigation/nav_graph.xml` | Carpetas | Destino del selector | Medio |
| `res/values/strings_folders.xml` y traducciones es | Carpetas | Cadenas nuevas | Bajo |
| `res/values/strings_backup.xml` y traducciones es | Backup/restore | Cadenas nuevas | Bajo |
| `res/drawable/ic_folder.xml`, `ic_chevron_right.xml` | Carpetas | Iconos | Bajo |
| `res/layout/adapter_folder_picker_row.xml`, `dialog_folder_name.xml` | Carpetas | Selector y alta | Bajo |
| `gradle/libs.versions.toml`, `app/build.gradle` | Backup/restore | `org.json` solo para pruebas JVM | Bajo |

MOD-010 (preferencia de teclado en carpetas) y MOD-011 (búsqueda recursiva) están confirmadas en `3836b32`; MOD-012 está confirmada en `5719143`. MOD-009 ya está confirmada en `c1ea348`. MOD-013 está en `107ee5b`; MOD-014 en `8994e2f`; MOD-015 en `6192b69`. MOD-016 está confirmada en `d8061a3`; MOD-017 está confirmada en `c828508`. MOD-018 está implementada y pendiente de validación manual y de commit.

## 8. Pruebas y prevención de regresiones

Comandos ejecutados:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
./gradlew assembleRelease
./gradlew lintDebug
```

Resultados reales (2026-11-13, tras MOD-010 y MOD-011):

- `testDebugUnitTest`: **46 tests, BUILD SUCCESSFUL**. Incluyen jerarquía, ciclos, rutas, referencias, cascada, serialización, ordenación, política de duplicados, conflicto de nombre al mover a la raíz y recorrido de subárboles para la búsqueda.
- `assembleDebug`: **BUILD SUCCESSFUL**.
- `assembleRelease`: BUILD SUCCESSFUL en la validación anterior (2026-11-11); no se ha vuelto a ejecutar tras MOD-010/MOD-011.
- `lintDebug`: **22 errores y 106 avisos preexistentes** (`NewApi`, `MissingTranslation` originales, `UnsafeImplicitIntentLaunch`). No hay hallazgos en el paquete de carpetas, `AppDrawerAdapter.kt`, `AppDrawerFragment.kt` ni en los layouts del App Drawer.

Resultados reales (2026-11-14, tras MOD-012):

- `testDebugUnitTest`: **BUILD SUCCESSFUL**.
- `assembleDebug`: **BUILD SUCCESSFUL**.
- `lintDebug`: mismos **22 errores y 106 avisos** preexistentes; sin hallazgos en `fragment_app_drawer.xml` ni `layout-land/fragment_app_drawer.xml`.

Resultados reales (2026-11-22, tras MOD-013):

- `testDebugUnitTest`: **54 tests, BUILD SUCCESSFUL** (8 nuevos de `PrefsBackupTest`).
- `assembleDebug`: **BUILD SUCCESSFUL**.
- `lintDebug`: **22 errores y 107 avisos preexistentes**. Sin hallazgos en `backup/`, `settings_backup_section.xml` ni `strings_backup.xml`; el aviso adicional respecto a la cifra anterior es ajeno a MOD-013.
- `assembleRelease`: no ejecutado tras MOD-013.
- Corrección posterior del ciclo SAF/`onStop`: `testDebugUnitTest` y `assembleDebug` correctos; `lintDebug` mantiene 22 errores y 107 avisos, sin hallazgos en `MainActivity.kt` ni en `backup/`.

Resultados reales (2026-11-22, tras MOD-014):

- `testDebugUnitTest`: **54 tests, BUILD SUCCESSFUL**.
- `assembleDebug`: **BUILD SUCCESSFUL**.
- `lintDebug`: mismos **22 errores y 107 avisos** preexistentes; sin hallazgos en `AppDrawerAdapter.kt`.
- Pendiente de validación manual: volver del selector de carpetas desde la raíz y desde una carpeta, con y sin búsqueda, comprobando que la lista sigue visible.

Resultados reales (2026-12-01, tras MOD-015):

- No se registraron ejecuciones nuevas de pruebas para este commit; el cambio solo ajusta el tamaño y la limpieza del drawable del chevron.

Resultados reales (2026-12-18, tras MOD-016):

- `testDebugUnitTest` + `compileDebugKotlin`: **54 tests, BUILD SUCCESSFUL**.
- Validación manual del usuario: la búsqueda no acepta caracteres que dejan la consulta sin coincidencias y el dispositivo vibra como feedback.

Resultados reales (2026-12-18, tras MOD-017):

- `./gradlew testDebugUnitTest assembleDebug lintDebug --console=plain`: `testDebugUnitTest` y `assembleDebug` **BUILD SUCCESSFUL**; **54 tests, 0 fallos, 0 errores**.
- `compileDebugKotlin`: correcto; los avisos de deprecación son preexistentes.
- `lintDebug`: **22 errores y 107 avisos preexistentes** (`NewApi`, `MissingTranslation`, etc.). La tarea termina en fallo por esos errores conocidos, sin hallazgos nuevos en `Extensions.kt`, `HomeFragment.kt` ni `AppDrawerFragment.kt`.
- No hay unit tests de la vibración (requeriría Robolectric o instrumentación); queda pendiente la validación manual: swipe up desde Home vibra una vez y no vibran los taps en huecos de home, reloj/calendario/tiempo de pantalla, la apertura de carpetas ni la navegación desde Ajustes.

Resultados reales (2026-12-21, tras MOD-018):

- `./gradlew testDebugUnitTest assembleDebug --console=plain`: **BUILD SUCCESSFUL** (`testDebugUnitTest` + `assembleDebug`).
- `compileDebugKotlin`: correcto; los avisos de deprecación son preexistentes.
- `lintDebug`: no ejecutado en esta pasada.
- Pendiente de validación manual: tap en fila del App Drawer vibra sutilmente; tap en app/clock/date/screen-time del escritorio vibra sutilmente; tap en filas del selector de carpetas vibra sutilmente; swipe izquierda/derecha vibra solo si el gesto está habilitado; doble toque vibra solo si `lockModeOn` está activado; no vibra en auto-launch por búsqueda ni en long-press/gestos deshabilitados; no hay doble vibración perceptible al abrir el drawer por swipe up.

Pruebas manuales realizadas durante el desarrollo:

- Crear, abrir, anidar, renombrar y quitar carpetas.
- Selector a pantalla completa con rutas y «New folder» al final.
- Añadir apps y pinned-shortcuts; políticas de duplicados.
- Carpetas en escritorio y swipe.
- Etiquetas Quitar/Borrar y menú de shortcuts.
- Persistencia y navegación Atrás.
- Barra de búsqueda visible dentro de carpetas y búsqueda de apps/shortcuts y filas de carpeta en subcarpetas.
- Teclado automático dentro de carpetas con la nueva preferencia activada y desactivada.
- Limitación observada: pinned-shortcuts fijados por otro launcher no son visibles para Olauncher.

Pendiente de validación manual de MOD-013:

- Guardar un backup desde Ajustes y comprobar que el archivo JSON es legible.
- Restaurar en la misma instalación: carpetas, referencias de escritorio/swipe, apps ocultas, renombrados, tema, tamaño de texto y wallpaper diario.
- Restaurar sobre una instalación distinta o tras desinstalar/reinstalar.
- Cancelar los diálogos de selección y confirmación sin modificar datos.
- Abrir un archivo inválido y comprobar que no se altera nada.

Pendiente de validación manual: comportamiento final de MOD-010 y MOD-011 (teclado y búsqueda recursiva en dispositivos reales), comprobar en dispositivo que desaparece el warning `RecyclerView does not support scrolling...` con MOD-012, comprobar que el chevron de carpeta escala con el tamaño de texto (MOD-015) y una pasada completa de aceptación.

No existen pruebas instrumentadas en el proyecto.

## 9. Instrucciones para agentes de IA

Cualquier agente que trabaje en este repositorio debe:

1. Leer este documento antes de modificar funcionalidades propias.
2. Consultar `../FOLDER_FEATURE.md`.
3. Inspeccionar la implementación real antes de hacer suposiciones.
4. Comparar la implementación con el comportamiento documentado.
5. Actualizar este documento después de cambios significativos.
6. No asumir que propuestas anteriores coinciden con el código actual.
7. No descartar modificaciones propias porque upstream haya implementado algo similar.
8. Investigar si una implementación original puede sustituir o simplificar el código propio sin alterar el comportamiento requerido.
9. No crear commits; los realiza exclusivamente el usuario.

## 10. Historial de mantenimiento

| Fecha | Modificación | Funcionalidad | Commit |
|---|---|---|---|
| 2026-11-10 | Núcleo de datos y pruebas | Carpetas | `7a7eb43` |
| 2026-11-10 | Visualización y navegación | Carpetas | `163128b` |
| 2026-11-10 | Creación, selector y acciones | Carpetas | `095ba5c` |
| 2026-11-10 | Escritorio y swipe | Carpetas | `452cd3d` |
| 2026-11-10 | Ajustes de retirada y shortcuts | Carpetas | `2b6c64f` |
| 2026-11-10 | Correcciones de transición y refresco | Carpetas | `c55f5a9` |
| 2026-11-10 | `showFoldersFirst=false` por defecto | Carpetas | `dac1090` |
| 2026-11-10 | Optimización de renderizado de carpetas | Carpetas | `6fc1019` |
| 2026-11-10 | Ocultar header del buscador en carpetas | Carpetas | `0dc1c57` |
| 2026-11-10 | Documentación de estado actual | Infraestructura | `b89b930` |
| 2026-11-11 | Mover carpeta anidada a la raíz desde el selector | Carpetas | `c1ea348` |
| 2026-11-13 | Preferencia de teclado automático dentro de carpetas | Carpetas | `3836b32` |
| 2026-11-13 | Búsqueda recursiva en carpetas y subcarpetas | Carpetas | `3836b32` |
| 2026-11-14 | Eliminar warning de `RecyclerView.scrollTo` con wrapper | Carpetas | `5719143` |
| 2026-11-20 | Merge de upstream (PR #791, fastlane) | Infraestructura | `fbad0fd` |
| 2026-11-22 | Backup/restore manual de ajustes en JSON | Backup/restore | `107ee5b` |
| 2026-11-22 | Evitar App Drawer vacío al volver del selector de carpetas | Carpetas | `8994e2f` |
| 2026-11-22 | Bump de versión a `v6.11.5-5` | Infraestructura | `ecf3a14` |
| 2026-12-01 | Escalado del indicador de carpeta con el tamaño de texto | Carpetas | `6192b69` |
| 2026-12-18 | Rechazar entrada de búsqueda sin coincidencias en el App Drawer | Búsqueda/App Drawer | `d8061a3` |
| 2026-12-18 | Vibración háptica al abrir el App Drawer con swipe up | App Drawer / haptics | `c828508` |
| 2026-12-21 | Vibración háptica sutil al tocar elementos de lista/escritorio | App Drawer / haptics | pendiente (sin commit) |

## 11. Problemas conocidos y deuda técnica

- Lint mantiene 22 errores y 107 avisos preexistentes ajenos a las carpetas y al backup.
- La búsqueda rechaza la entrada cuando no hay coincidencias (MOD-016); esto evita consultas sin resultados pero también impide teclear prefijos transitorios sin match. Las búsquedas `!` no se bloquean.
- Las vibraciones usan `Vibrator` directo (no `performHapticFeedback`), por lo que no respetan el ajuste de “vibración al tocar” del sistema, a cambio de ser consistentes entre búsqueda, drawer y taps. El feedback sutil usa `EFFECT_TICK` (API 29+) con fallback one-shot de 15 ms; la búsqueda sin coincidencias usa one-shot explícito de 40 ms (`useTick = false`) para diferenciar el rechazo. No tienen preferencia propia, por decisión de producto.
- `allowDuplicateItems`, `showFoldersFirst` y `showKeyboardInFolders` no tienen interfaz de usuario, por especificación.
- `showFoldersFirst` usa `false` por defecto en el fork; la especificación proponía `true`.
- La búsqueda recursiva no muestra la ruta de la carpeta de origen de cada resultado; los resultados de subcarpetas aparecen como filas planas.
- Al abrir una carpeta desde un resultado de búsqueda, Atrás vuelve al nivel donde se estaba buscando, no a la carpeta padre real del resultado.
- La pila de navegación de carpetas es interna al fragmento y no se conserva ante recreación por configuración.
- Los pinned-shortcuts fijados por otro launcher no son visibles para Olauncher; hay que volver a fijarlos desde la app de origen.
- La identidad de app dentro de carpetas es `package|user`, sin actividad; varias actividades del mismo paquete se colapsan.
- Las referencias a apps desinstaladas o shortcuts desanclados se toleran y se ignoran hasta que vuelvan a existir.
- Las cadenas nuevas de carpetas y de backup solo están traducidas a inglés y español; el resto usa inglés.
- El backup/restore es manual y no cifrado; el JSON contiene ajustes, apps ocultas, carpetas y referencias. No se hace copia automática previa al restore.
- El backup restaura también flags internos y transitorios (`FIRST_OPEN`, `USER_STATE`, timestamps, avisos mostrados), por lo que el estado de onboarding del backup se traslada al destino.
- No se copian los pinned-shortcuts reales, la imagen del wallpaper ni el estado de WorkManager; el wallpaper diario se reprograma si el backup lo activa.
- No hay benchmark formal del renderizado de carpetas; la mejora se basa en eliminar el escaneo completo y las entregas duplicadas.

## 12. Regla final de mantenimiento

Este documento debe describir el estado real del repositorio, no una implementación prevista o hipotética.

Cuando exista una discrepancia entre la documentación y el código, investigar su origen y actualizar la documentación únicamente después de determinar cuál es el comportamiento correcto.

### Restricción sobre commits de Git

La IA tiene prohibido crear commits, modificar commits existentes, hacer amend, rebase que reescriba commits o ejecutar cualquier operación que genere nuevos commits.

- Todos los commits del repositorio los realiza exclusivamente el usuario humano.
- La IA puede modificar archivos, ejecutar pruebas, revisar diferencias y preparar los cambios para que puedan ser confirmados.
- Cuando considere que los cambios están listos para un commit, debe indicárselo expresamente al usuario.
- Debe explicar brevemente qué cambios incluye ese posible commit y, si resulta útil, proponer un mensaje de commit.
- La IA debe esperar a que el usuario realice el commit. No debe intentar hacerlo por su cuenta, aunque el usuario haya pedido implementar una funcionalidad completa.
- Si necesita que el usuario haga un commit para poder continuar con seguridad, debe detenerse en ese punto, explicar el motivo y solicitarlo expresamente.

Esta restricción prevalece sobre cualquier instrucción genérica que sugiera realizar commits automáticamente.
