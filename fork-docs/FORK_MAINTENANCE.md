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

Datos comprobados en Git y en la configuración real del proyecto a 2027-01-01.

| Propiedad | Valor |
|---|---|
| Proyecto original | Olauncher |
| Repositorio original (upstream) | `https://github.com/tanujnotes/Olauncher` |
| Repositorio del fork | `https://github.com/ryosoftware/Olauncher.git` |
| Ruta local | `/home/roberto/Android/Projects/Olauncher` |
| Rama principal de desarrollo | `master` |
| Rama de upstream | `upstream/master` (remoto `upstream` ya configurado, además de `origin`) |
| Commit original de referencia | `2606973` (v6.11.5) |
| Último commit de upstream integrado | `800ddb0` (v7.1.1, 2027-01-01; merge pendiente de commit por el usuario). Antes: `abef86a` (merge `4620c6d`), `0cc0a38` (`71e3f25`) y `480d897` (`fbad0fd`). |
| Merge de la última sincronización | Pendiente de commit (primer padre `f533a2e`, segundo `800ddb0`) |
| Lenguaje principal | Kotlin |
| Sistema de construcción | Gradle 8.11.1, Android Gradle Plugin 8.9.1 |
| SDK | compileSdk 36, minSdk 24, targetSdk 36 |
| Versión actual en el árbol de trabajo | versionCode 118, versionName `v7.1.1-1` |

`origin` apunta al repositorio del fork (`ryosoftware/Olauncher`) y `upstream` al original (`tanujnotes/Olauncher`). Durante la sincronización de `abef86a` se retiró **MOD-016** por decisión de producto (incompatibilidad funcional con la calculadora #816, el desbloqueo de Private Space por búsqueda #790, el `appsList` privado de #794 y `DrawerSearch` #802); el ID se conserva reservado en el registro. Todos los demás MODs se mantienen. Los commits de esta sincronización los realiza el usuario.

## 4. Resumen de funcionalidades propias

| Funcionalidad | Estado | Documentación |
|---|---|---|
| Gestión avanzada de carpetas | Implementada; validada por el usuario | `../FOLDER_FEATURE.md` |
| Backup/restore manual de ajustes | Implementada; validada por el usuario | Este documento |
| Vibración al abrir el App Drawer | Implementada; validada por el usuario | Este documento |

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
| MOD-007 | Optimización del renderizado de contenido de carpetas | Implementada; validada por el usuario | `AppDrawerFragment.kt`, `FolderDrawerController.kt` | `6fc1019` |
| MOD-008 | Ocultar el header del buscador dentro de carpetas | Obsoleta; revertida por MOD-011 | `AppDrawerFragment.kt`, `fragment_app_drawer.xml`, `layout-land/fragment_app_drawer.xml` | `0dc1c57` |
| MOD-009 | Mover una carpeta anidada a la raíz desde el selector | Implementada / probada | `FolderStore.kt`, `FolderRepository.kt`, `FolderPickerFragment.kt`, `FolderPickerAdapter.kt`, `strings_folders.xml` | `c1ea348` |
| MOD-010 | Preferencia interna de teclado automático dentro de carpetas | Implementada; validada por el usuario | `FolderRepository.kt`, `FolderDrawerController.kt`, `AppDrawerFragment.kt` | `3836b32` |
| MOD-011 | Búsqueda recursiva en carpetas y subcarpetas | Implementada; validada por el usuario | `FolderStore.kt`, `FolderDrawerController.kt`, `AppDrawerAdapter.kt`, `AppDrawerFragment.kt`, tests | `3836b32` |
| MOD-012 | Eliminar warning de `RecyclerView.scrollTo` en las transiciones del App Drawer | Implementada; validada por el usuario | `res/layout/fragment_app_drawer.xml`, `res/layout-land/fragment_app_drawer.xml` | `5719143` |
| MOD-013 | Backup/restore manual de ajustes en JSON | Implementada; validada por el usuario | `backup/PrefsBackup.kt`, `backup/BackupRestoreController.kt`, `SettingsFragment.kt`, layouts, strings, tests | `107ee5b` |
| MOD-014 | Evitar que el App Drawer quede vacío al volver del selector de carpetas | Implementada; validada por el usuario | `AppDrawerAdapter.kt` | `8994e2f` (adaptada en la sync con `abef86a`) |
| MOD-015 | Escalar el indicador de carpeta con el tamaño de texto | Implementada; validada por el usuario | `AppDrawerAdapter.kt` | `6192b69` |
| MOD-016 | Rechazar entrada de búsqueda sin coincidencias en el App Drawer | **Retirada** por decisión de producto en la sync con `abef86a` (incompatible con #816, #790, #794 y #802). ID reservado. El permiso `VIBRATE` se conserva para MOD-017/018 | `AppDrawerFragment.kt` (se conserva `VIBRATE` en `AndroidManifest.xml` para otros MODs) | `d8061a3` (retirada en `4620c6d`) |
| MOD-017 | Vibración háptica al abrir el App Drawer con swipe up | Implementada; validada por el usuario | `helper/Extensions.kt`, `ui/HomeFragment.kt`, `AndroidManifest.xml` | `c828508` |
| MOD-018 | Vibración háptica sutil al tocar elementos de lista/escritorio | Implementada; validada por el usuario | `ui/AppDrawerAdapter.kt`, `ui/HomeFragment.kt`, `folders/FolderPickerAdapter.kt` | `0eda2f0`, `f7fe53c` (`EFFECT_TICK`), `0fa8b1b` (fila completa en Home) |
| MOD-019 | Raíz del cajón según carpetas alcanzables y conservación de carpetas en huecos ocultos o gestos desactivados | Implementada; validada por el usuario | `folders/FolderDrawerController.kt`, `folders/FolderRepository.kt`, tests | `a0e150c` |
| MOD-020 | Apps y pinned-shortcuts en un número ilimitado de carpetas | Implementada; validada por el usuario | `folders/FolderRepository.kt`, `folders/FolderStore.kt`, tests | `a0e150c` |
| MOD-021 | Casilla «Conservar también en esta carpeta» en el selector (mover o copiar) | Implementada; validada por el usuario | `folders/FolderPickerFragment.kt`, `folders/FolderRepository.kt`, `res/layout/folder_picker_keep.xml`, `strings_folders.xml`, tests | `79c48e4` |
| MOD-022 | Cerrar el diálogo «Nueva carpeta» al destruirse el selector | Implementada; validada por el usuario | `folders/FolderPickerFragment.kt`, `folders/FolderDialogs.kt` | `3bf218f` |
| MOD-023 | Datos de carpetas ilegibles: no vaciar huecos ni gestos y conservar una copia | Implementada; validada por el usuario | `folders/FolderRepository.kt`, `ui/HomeFragment.kt`, tests | `3e759fc` |
| MOD-024 | Búsqueda: recuperar las apps del espacio privado y todas las entradas de un paquete | Implementada; validada por el usuario | `folders/FolderDrawerController.kt`, tests | `02d83bb` |
| MOD-025 | Resultados de carpetas: orden alfabético, «Quitar» en subcarpetas y todas las entradas de un paquete al abrir la carpeta | Implementada; validada por el usuario | `folders/FolderDrawerController.kt`, `ui/AppDrawerAdapter.kt`, tests | `96416e0` |
| MOD-026 | Reglas de carpetas: no ofrecerlas en reloj, calendario y tiempo de uso, y nombres únicos al moverlas | Implementada; validada por el usuario | `folders/FolderDrawerController.kt`, `folders/FolderStore.kt`, `folders/FolderPickerFragment.kt`, tests | `9d983a2` |
| MOD-027 | Carpetas en Inicio: Atrás tras el selector y renombrar un hueco | Implementada; validada por el usuario | `folders/FolderDrawerController.kt`, `ui/AppDrawerFragment.kt`, tests | `70c7f4a` |
| MOD-028 | No enviar carpetas a Pro Launcher en su configuración inicial | Implementada; envío a Pro sin comprobar | `data/SetupProvider.kt` | `366de5b` |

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
- **MOD-012:** la raíz del App Drawer conserva `animateLayoutChanges="true"`. Originalmente se intercaló un `FrameLayout` entre la raíz y `recyclerView` para que `RecyclerView` fuera nieto de la raíz y no recibiera `View.scrollTo()` de los `LayoutTransition` (que provocaban el warning `RecyclerView does not support scrolling to an absolute position`). En la sincronización con `abef86a` (#816, calculadora en el drawer) el contenedor intermedio es ahora el `LinearLayout` vertical de upstream (`layout_width="match_parent"`, `layout_height="0dp"`, `layout_weight="1"`, márgenes de upstream según portrait/land) que envuelve juntos `calculationResult` y `recyclerView`, sustituyendo al antiguo `FrameLayout` (que habría superpuesto el resultado del cálculo sobre la lista). `recyclerView` sigue siendo nieto del root con `animateLayoutChanges="true"`, por lo que la protección de MOD-012 sigue vigente. También se conserva el contenedor `LinearLayout` interno de `searchRow` con `animateLayoutChanges="true"`.
- **MOD-013:** backup/restore manual de **todas** las preferencias de `app.olauncher` en un JSON legible versionado. `PrefsBackup` conserva el tipo de cada valor (`Boolean`, `Int`, `Long`, `Float`, `String`, `Set<String>`), valida formato/versión y restaura con `clear()` + escritura + `commit()` en una sola operación. `BackupRestoreController` encapsula el selector SAF, la E/S, el diálogo de confirmación y el refresco; `SettingsFragment` solo lo instancia y delega. Desde la sync con `800ddb0`, `onStop` es `if (!keepScreenOnStop && !isChangingConfigurations) backToHomeScreen()`, el mensaje de confirmación se pasa como texto (`createDialog` ya no admite un recurso) y la sección usa los estilos `Settings*` de upstream y se registra como quinto panel en `setGlassSections`. Tras restaurar se reprograma o cancela el worker de wallpaper y se recrea la actividad. No se hace copia automática previa ni se modifica la versión de la app. Para que el selector SAF no destruya el fragmento que espera el resultado, `MainActivity` expone `setKeepScreenOnStop`; con el flag activo, `onStop` y `onUserLeaveHint` no vuelven a Home. El flag se limpia en `onStart` (`keepScreenOnStop = false`) y al recibir el resultado, coexistiendo con el chequeo upstream de `launcherRestartTimestamp` en `onStart` y con `onStop` = `if (!keepScreenOnStop) backToHomeScreen()`. El método privado `setPlainWallpaper()` que quedó huérfano se eliminó al adoptar upstream `setPlainWallpaperByTheme`.
- **MOD-014:** al volver de `FolderPickerFragment`, la restauración de la vista del `SearchView` dispara un filtro con query vacía antes de que `onStart` popule el adapter; un resultado de ese filtro viejo podía publicarse después y dejar el App Drawer en blanco. Tras la adaptación a la estructura de upstream (`abef86a`), `setAppList` ya no muta listas en sitio: crea una lista inmutable nueva (`apps + AppModel.App(...)` dummy de padding al final), actualiza `appsList` (volátil) y llama a `appFilter.filter(search.query)`. Cada `performFiltering` encapsula en `Matches` la referencia `source` de `appsList`, el `corpus` (`searchCorpus`) y el resultado calculado `rows`. `publishResults` descarta el resultado salvo que `matches.source === appsList`, `matches.corpus === searchCorpus` y `constraint.toString() == search.query` (esta última guarda es de upstream #802). Solo un resultado vigente llama a `submitList`, por lo que un filtro lanzado sobre la lista vacía previa jamás vacía la lista nueva (la guarda antigua de «ignorar vacío con query vacía» queda subsumida; con query vacía `filterRows` siempre devuelve al menos la fila dummy de padding). Los callbacks `onCommitted` se ejecutan dentro del callback de commit de `submitList`, preservando MOD-005. Ya no se usa `appFilteredList` propio (se usa `currentList` de `ListAdapter`). `listVersion` se eliminó por redundante: cada `setAppList` crea una lista nueva, así que basta comparar `source`.
- **MOD-015:** el chevron de carpeta se dibuja como drawable `ic_chevron_right` con límites proporcionales al `textSize` de la etiqueta (`textSize * 0.7`, máximo 24 dp) y se limpia en las filas que no son carpeta. Evita que el indicador quede desproporcionado cuando el usuario cambia el tamaño de texto. En la vista de fila se conserva además `appTitle.importantForAccessibility` de upstream #808 (`NO` para filas dummy sin `appPackage`).
- **MOD-016 (Retirada):** originalmente (`d8061a3`) rechazaba caracteres de búsqueda sin coincidencias restaurando `lastAcceptedQuery` y vibrando con un one-shot de 40 ms. Se **retiró en la sincronización con `abef86a` por decisión de producto explícita del usuario** (no para facilitar conflictos Git: una simulación 3-way en `/tmp` confirmó que los conflictos de `AppDrawerFragment` persistían sin MOD-016). Motivos funcionales frente a upstream:
  1. **Rompe la calculadora (#816):** expresiones como `12+34` no coinciden con etiquetas de apps y serían rechazadas antes de poder calcularse.
  2. **Rompe el desbloqueo de Private Space por búsqueda (#790):** MOD-016 excluía `PrivateSpaceHeader` y comprobaba subcadena directa sin `matchesPrivateSpaceLabel`.
  3. **No compila con #794:** `hasSearchMatch` leía `adapter.appsList`, que upstream pasó a `private` (junto con el uso de `ListAdapter.currentList`).
  4. **Interfiere con `DrawerSearch` (#802):** al hacer `binding.search.setQuery(lastAcceptedQuery, false)` revertía el input del `SearchView` fuera del flujo `adapter.onQueryChanged`, pudiendo dejar `DrawerSearch.query` y la lista desincronizados o disparar auto-launch no deseado.

  Se eliminaron de `AppDrawerFragment` `lastAcceptedQuery`, `hasSearchMatch()`, `vibrateNoMatch()` y la lógica de rechazo en `onQueryTextChange`/`onFolderChanged`. **Se conservan** `android.permission.VIBRATE` en `AndroidManifest.xml` y `Context.vibrateTap` en `Extensions.kt` porque los utilizan MOD-017 y MOD-018. El ID `MOD-016` queda reservado para no renumerar MOD-017 ni MOD-018.
- **MOD-017:** extensión `Context.vibrateTap()` en `helper/Extensions.kt` que centraliza la vibración (compatibilidad: `VibratorManager` desde API 31, `VibrationEffect` desde API 26, fallback anterior, sin vibrar si `hasVibrator()` es falso y excepciones silenciadas). Por defecto usa `VibrationEffect.EFFECT_TICK` en API 29+ y, si no está disponible o falla, cae a `createOneShot(15L, DEFAULT_AMPLITUDE)`; en <26 usa `vibrator.vibrate(15L)`. `HomeFragment.showAppList()` invoca `vibrateTap()` al inicio solo cuando `flag == FLAG_LAUNCH_APP`, por lo que vibra el swipe up hacia el App Drawer (y otras aperturas del drawer con `FLAG_LAUNCH_APP` desde `HomeFragment`) y no vibran los pickers de selección de app ni la navegación desde Ajustes. No añade preferencia ni interfaz; usa el permiso `VIBRATE` (originariamente añadido por MOD-016 y conservado tras retirarla). Tras la retirada de MOD-016, `AppDrawerFragment` ya no usa `vibrateTap`.
- **MOD-018:** feedback háptico sutil (`EFFECT_TICK` por defecto desde `f7fe53c`, fallback 15 ms) al tocar elementos lanzables o ejecutar gestos de acción. En el App Drawer (`AppDrawerAdapter`) vibra solo en el tap real de una fila (`appTitle.setOnClickListener`), no en el auto-launch por búsqueda (que invoca `appClickListener` directo) ni en `launchFirstInList()` por Enter. En la pantalla de inicio (`HomeFragment`) vibra al tocar un slot de app (`homeAppClicked`, incluida la fila completa desde `0fa8b1b`) y al tocar reloj, fecha o tiempo de pantalla; también vibra al deslizar izquierda/derecha solo cuando el gesto está habilitado (incluidos fallbacks de cámara/teléfono) y al doble toque solo cuando `lockModeOn` está activado, justo antes de bloquear. No vibra en gestos deshabilitados, long-press ni en `Set default launcher`. En el selector de carpetas (`FolderPickerAdapter`) vibra al tocar una carpeta, «Mover a la raíz» o «Nueva carpeta». El one-shot explícito de 40 ms que se mencionaba aquí era de `vibrateNoMatch()` (MOD-016) y **desaparece con la retirada de MOD-016**. Reutiliza `vibrateTap()` y el permiso `VIBRATE`; no añade preferencia ni interfaz.
- **MOD-019:** dos correcciones. (1) Con `allowDuplicateItems = false`, `FolderDrawerController.rootItems` oculta solo lo que está en carpetas alcanzables desde el cajón (`FolderStore.subtreeItemIds(null)`, calculado una vez por lista), no en cualquier carpeta; al quitar una carpeta del cajón, sus apps y las de sus subcarpetas vuelven a la lista aunque siga en el escritorio o en un gesto. Las apps ocultas por el usuario siguen ocultas. (2) `FolderRepository.reconcileExternalRefs` y `syncSlotNames` recorren siempre los 8 huecos y ambos gestos, aunque `homeAppsNum` sea menor o el gesto esté desactivado; antes esas carpetas quedaban a cero referencias y se borraban en la siguiente edición.
- **MOD-020:** decisión de producto. Añadir una app o un pinned-shortcut a una carpeta (también creando una nueva desde el selector) ya no lo retira de las demás, con cualquier valor de `allowDuplicateItems`, que pasa a controlar solo la visibilidad en la raíz (MOD-019). `FolderRepository` usa `FolderStore.addToFolder`; se eliminan `FolderStore.addItem` y `removeItemFromAllFolders`, que quedaban sin uso, junto con sus tres pruebas. Las carpetas no cambian: un único padre y añadirlas a otra siempre las mueve. No hay migración de datos (los elementos movidos antes siguen donde están).
- **MOD-021:** matiza MOD-020. Si el selector se abre desde una carpeta que contiene directamente la app o el pinned-shortcut, muestra una casilla marcada por defecto y no persistida; desmarcada, el elemento se mueve. `addItemToFolder` y `createRootFolderAndAddItem` aceptan `fromFolderId` opcional y quitan del origen en la misma escritura tras `ADDED` o `ALREADY_PRESENT`, si el destino es otro. La casilla (`folder_picker_keep.xml`) se inserta por código bajo `folderPath` para no editar `fragment_app_drawer.xml`, compartido con upstream. No cambia `FolderStore`.
- **MOD-022:** al pulsar Inicio con el diálogo abierto, `MainActivity` vuelve a Home y destruye el selector, pero el diálogo seguía visible y confirmar usaba un fragmento ya desvinculado. `showFolderNameDialog` devuelve el diálogo y `FolderPickerFragment` lo cierra en `onDestroyView`, como `SettingsFragment` con los suyos. El nombre a medio escribir se descarta. Desde la sync con `800ddb0` el diálogo usa `createDialog` y los botones nativos de upstream (`dialog_base.xml` ya no existe). El listener de «Crear» se sustituye después de mostrarlo, porque un botón nativo cerraría el diálogo también con el nombre vacío.
- **MOD-023:** con `FOLDERS_DATA` dañado o de otra versión, `reconcileExternalRefs` y `HomeFragment` vaciaban los huecos y gestos con carpeta, y la siguiente edición sobrescribía los datos. Ahora no se vacían: el hueco se muestra vacío y se recupera si los datos vuelven a ser legibles. Antes de sobrescribir un texto que no se lee por completo (`serialize(deserialize(texto)) != texto`), `save` lo copia en `FOLDERS_DATA_UNREADABLE`; solo se guarda la última copia y se recupera a mano (va incluida en el backup de ajustes). En `HomeFragment` solo cambia el bloque de carpetas del fork dentro de `setHomeAppText`.
- **MOD-024:** corrige dos regresiones de MOD-011 frente a upstream. `searchItems` no incluía las apps del espacio privado desbloqueado (solo si estaban en una carpeta) y deduplicaba por `package|user`, así que de un paquete con varias actividades quedaba una. Ahora la raíz añade `extraApps` y solo se descarta el contenido de carpetas que ya está visible. Dentro de una carpeta el espacio privado sigue sin buscarse, salvo lo que contenga la carpeta. No cambia ningún archivo de upstream.
- **MOD-025:** (1) los resultados de búsqueda que están en carpetas se ordenan con los demás (antes iban al final); el espacio privado sigue al final, como en upstream. (2) «Quitar» o «Borrar» sobre un resultado de una subcarpeta no hacía nada: ahora se quita de la carpeta abierta si está en ella y, si no, de todas las subcarpetas de esta que lo contienen; una carpeta anidada encontrada desde la raíz se quita de su carpeta padre. (3) Al abrir una carpeta se ven todas las entradas de un paquete con varios iconos, que entran y salen juntas. (4) En la raíz, el botón que elimina del todo un pinned-shortcut dice «Borrar» en vez de «Quitar», para no confundirlo con sacarlo de una carpeta; es la única línea que cambia en un archivo de upstream (`AppDrawerAdapter.kt`).
- **MOD-026:** (1) reloj, calendario y tiempo de uso solo pueden abrir apps, así que sus listas ya no muestran carpetas (`flagsWithoutFolders`). (2) `addToFolder` y `moveFolder` rechazan con `NAME_CONFLICT` mover una carpeta donde ya hay otra con su nombre; el selector muestra el aviso de nombre existente y no cambia nada. Los datos ya guardados con nombres repetidos se conservan. No cambia ningún archivo de upstream.
- **MOD-027:** (1) `openPathTo` olvidaba que la carpeta se abrió desde Inicio o un gesto, y tras pasar por el selector Atrás llevaba al cajón. Ahora conserva la carpeta de origen y la ruta empieza en ella. (2) Renombrar un hueco de Inicio con una carpeta no tenía efecto, porque el nombre del hueco se sincroniza con el de la carpeta. Ahora se renombra la carpeta en todas partes, con el aviso de nombre existente si procede. En `AppDrawerFragment` solo se añade un bloque antes del `when` de upstream que guarda el nombre.
- **MOD-028:** `SetupProvider` (upstream) entrega a Pro Launcher los huecos de Inicio y las apps de reloj, calendario y tiempo de pantalla. Un hueco con carpeta se enviaba como si `folder:<id>` fuese un paquete. `target()` ahora lo descarta con `isFolderMarker`, igual que un hueco vacío. Las apps de la carpeta no se envían en su lugar. Tras un merge, conservar esa condición.

## 6. Arquitectura y decisiones de implementación

- **Separación por paquete:** toda la lógica nueva vive en `app/src/main/java/app/olauncher/folders/`.
- **Un solo padre:** el padre se deriva de la lista de hijos. No se almacena un contador de referencias; se calcula a partir de padre existente y referencias externas. Es equivalente al contador persistente de la especificación y evita desincronización.
- **Persistencia sin tocar `Prefs`:** `FolderRepository` usa el mismo `SharedPreferences` (`app.olauncher`) con claves propias: `FOLDERS_DATA`, `FOLDERS_ALLOW_DUPLICATE_ITEMS`, `FOLDERS_SHOW_FOLDERS_FIRST`, `FOLDERS_SHOW_KEYBOARD_IN_FOLDERS`.
- **Referencias externas:** se reconstruyen en cada carga desde los slots reales de escritorio y swipe (los 8 huecos y ambos gestos, aunque estén ocultos o desactivados, MOD-019); las claves legacy no se usan.
- **Representación de fila de carpeta:** `AppModel.App` con `appPackage = folder:<id>`. Se evita modificar `AppModel`, `DiffUtil`, `MainViewModel`, `Prefs` y otras clases originales.
- **Navegación:** pila interna en el fragmento, con `OnBackPressedCallback`; al volver del selector se restaura la ruta mediante `savedStateHandle`.
- **Contenido de carpeta:** se resuelve con `currentAppList + viewModel.hiddenApps`; no se vuelve a ejecutar `getAppsList` al abrir carpetas.
- **Selector:** `FolderPickerFragment` reutiliza el layout visual del App Drawer; las rutas se muestran completas y se excluyen destinos que crearían ciclos.
- **Búsqueda:** en raíz, selector y dentro de carpetas. Desde cualquier nivel busca en los elementos de ese nivel y en el contenido de sus carpetas y subcarpetas; el corpus se resuelve con `apps + hiddenApps` (`+ extraApps` de PS solo desbloqueado para resolver contenido de carpetas) y se deduplica por identidad. Tras la sync con `abef86a` el filtro usa la arquitectura de upstream (`ListAdapter`, `DrawerSearch`, `Filter` con `Matches`, `filterRows`, `appLabelMatches` con normalización de diacríticos/separadores y `matchesPrivateSpaceLabel`) sobre `searchCorpus` en vez de `adapter.appsList` cuando hay texto. Private Space se integra con `viewModel.privateSpaceRows` (raíz solamente; cabecera con `hiddenUntilSearched` y desbloqueo por búsqueda de upstream). Las carpetas no se auto-abren por `autoLaunch` (solo con click o `launchFirstInList` explícito). La calculadora (#816) convive con carpetas: `isCalculationInput` muestra `calculationResult`, omite auto-launch y no filtra por coincidencia de etiqueta. Ocultar una app desde la raíz sigue llamando a `getHiddenApps()` (regla de carpetas: ocultar en raíz no quita referencias de carpetas), ignorando `null` transitorio en el observer para evitar parpadeos.
- **Teclado en carpetas:** `autoShowKeyboard` sigue siendo la preferencia global; `FOLDERS_SHOW_KEYBOARD_IN_FOLDERS` decide si el teclado se muestra automáticamente dentro de carpetas. Por defecto no.
- **Backup/restore:** `backup/PrefsBackup.kt` es el núcleo sin UI; `backup/BackupRestoreController.kt` concentra selector SAF, diálogos y E/S. Se copia el `SharedPreferences` completo, incluidas las claves dinámicas de renombrado, `FOLDERS_DATA` y los slots de escritorio/swipe. El restore sustituye todas las claves; las referencias de carpetas se reconcilian al volver a cargar.
- **Pinned-shortcuts:** Android solo muestra al launcher los shortcuts fijados por él mismo. Los fijados por otro launcher requieren volver a fijarse desde la app de origen.

## 7. Inventario de archivos modificados

Comprobado con `git diff 2606973..HEAD` y el árbol de trabajo.

| Archivo | Funcionalidad | Motivo | Riesgo de conflicto |
|---|---|---|---|
| `app/src/main/java/app/olauncher/folders/` (10 archivos) | Carpetas | Lógica nueva aislada | Bajo |
| `app/src/test/java/app/olauncher/folders/` (9 archivos) | Carpetas | Pruebas del modelo, del repositorio y de la raíz del cajón (MOD-019, MOD-020, MOD-023 a MOD-027); `FakeContext.kt` aporta las preferencias en memoria | Bajo |
| `app/src/test/java/android/os/` (`Process.java`, `UserHandle.java`) | Carpetas | Dobles mínimos para ejecutar en JVM las pruebas de MOD-019 y MOD-020 | Bajo |
| `app/src/main/java/app/olauncher/backup/` (2 archivos) | Backup/restore | Núcleo JSON y controlador de UI aislados | Bajo |
| `app/src/test/java/app/olauncher/backup/PrefsBackupTest.kt` | Backup/restore | Pruebas de serialización | Bajo |
| `app/src/main/java/app/olauncher/helper/Extensions.kt` | Vibración | Helper `vibrateTap` compartido por la apertura del drawer (MOD-017) y taps/gestos (MOD-018). También trae de upstream `setPlainWallpaperByTheme` y `openUrl` | Bajo |
| `ui/SettingsFragment.kt` | Carpetas y backup/restore | Navegación, selector, teclado, refresco y enlace del backup (auto-fusionado limpio en esta sync con cambios de upstream: `labelSettings()`, `setPlainWallpaperByTheme`) | Alto |
| `MainActivity.kt` | Backup/restore | Evitar volver a Home mientras el selector SAF está abierto (`keepScreenOnStop`), coexistiendo con el chequeo `launcherRestartTimestamp` de upstream en `onStart` (MOD-013) | Medio |
| `ui/AppDrawerAdapter.kt` | Carpetas / haptics | Sobre la base `ListAdapter`+`DrawerSearch`+`filterRows`+calculadora de upstream: indicador chevron escalado (MOD-015), acciones de carpeta y etiquetas dinámicas, corpus de búsqueda recursiva (`searchCorpus`, MOD-011), filtro versionado con listas inmutables y callback post-commit (MOD-014/MOD-005), exclusión de carpetas del auto-launch, `setAppList` sin mutar y vibración sutil al tocar fila (MOD-018) | Alto |
| `ui/AppDrawerFragment.kt` | Carpetas / búsqueda | Navegación por carpetas, selector, teclado en carpetas (MOD-010), `privateSpaceRows` de upstream + `extraApps` y corpus recursivo (MOD-007/MOD-011), scroll post-commit (MOD-005/MOD-014), `keepRenameVisible` (#410) y guards #802. **MOD-016 retirada**; la vibración de MOD-017 vive en `HomeFragment` | Alto |
| `ui/HomeFragment.kt` | Carpetas / vibración | Carpetas en escritorio y swipe (con rama `isFolderMarker` en `setHomeAppText` junto a `contentDescription = null` de #808); vibración al abrir el drawer (MOD-017) y vibración sutil al tocar elementos del escritorio (MOD-018) | Medio |
| `listener/ViewSwipeTouchListener.kt` | Inicio / haptics | Doble toque para bloquear sobre los huecos (`doubleTapEnabled`), con el toque simple confirmado (MOD-018) | Medio |
| `res/layout/fragment_home.xml` y `layout-land/...` | Inicio | Huecos a ancho completo para que toda la fila sea pulsable (MOD-018) | Medio |
| `data/Constants.kt` | Ajustes | URL de GitHub del fork y del proyecto original | Bajo |
| `folders/FolderPickerAdapter.kt` | Carpetas / haptics | Selector de carpetas; vibración sutil al tocar destino/acciones (MOD-018) | Bajo |
| `data/SetupProvider.kt` | Carpetas | Condición `isFolderMarker` en `target()` (MOD-028) | Bajo |
| `app/src/main/AndroidManifest.xml` | App Drawer / haptics | Permiso `VIBRATE` para MOD-017 y MOD-018 (conservado tras retirar MOD-016). Auto-fusionado con intents de upstream (Menu key / `OPEN_APP_DRAWER` en `MainActivity`) | Bajo |
| `res/layout/adapter_app_drawer.xml` | Carpetas | Celda «Carpeta» (`appFolder` junto a las acciones de upstream) | Medio |
| `res/layout/fragment_app_drawer.xml` y `layout-land/...` | Carpetas | Título de carpeta (`folderPath`), `searchRow` y contenedor intermedio `LinearLayout` con `recyclerView` como nieto del root (MOD-012) junto a `calculationResult` de upstream (#816) | Medio |
| `res/layout/fragment_settings.xml` | Backup/restore / Ajustes | Un `<include>` del bloque de backup, pie `tanuj_github` y enlaces Compartir, Valorar y X ocultos. Upstream eliminó la versión `layout-land` | Medio |
| `res/menu/launcher_actions.xml` | Ajustes | «Valorar» y «Compartir» ocultos en el menú de tres puntos (`visible="false"`), sin quitar su código | Bajo |
| `res/values/strings_fork.xml` y `values-es-rES` | Ajustes | Texto `tanuj_github`. Fuera de `strings.xml` porque `TranslationTest` exige ese archivo completo en todos los idiomas | Bajo |
| `res/layout/settings_backup_section.xml` | Backup/restore | Bloque visual aislado | Bajo |
| `res/navigation/nav_graph.xml` | Carpetas | Destino del selector | Medio |
| `res/values/strings_folders.xml` y traducciones es | Carpetas | Cadenas nuevas | Bajo |
| `res/values/strings_backup.xml` y traducciones es | Backup/restore | Cadenas nuevas | Bajo |
| `res/drawable/ic_folder.xml`, `ic_chevron_right.xml` | Carpetas | Iconos | Bajo |
| `res/layout/adapter_folder_picker_row.xml`, `dialog_folder_name.xml` | Carpetas | Selector y alta | Bajo |
| `res/layout/folder_picker_keep.xml` | Carpetas | Casilla del selector (MOD-021) | Bajo |
| `gradle/libs.versions.toml`, `app/build.gradle` | Backup/restore | `org.json` solo para pruebas JVM | Bajo |

MOD-010 y MOD-011 en `3836b32`; MOD-012 en `5719143`; MOD-009 en `c1ea348`; MOD-013 en `107ee5b`; MOD-014 en `8994e2f`; MOD-015 en `6192b69`. MOD-016 se introdujo en `d8061a3` y está **retirada** en el merge `4620c6d`. MOD-017 está confirmada en `c828508`. MOD-018 está confirmada en `0eda2f0`, `f7fe53c` (`EFFECT_TICK`) y `0fa8b1b` (fila completa tappable en Home), integrada en `HEAD` mediante el merge `71e3f25`; validada por el usuario en dispositivo (2026-12-31).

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
- Validado por el usuario en dispositivo (2026-12-31). Casos de la lista de comprobación: volver del selector de carpetas desde la raíz y desde una carpeta, con y sin búsqueda, comprobando que la lista sigue visible.

Resultados reales (2026-12-01, tras MOD-015):

- No se registraron ejecuciones nuevas de pruebas para este commit; el cambio solo ajusta el tamaño y la limpieza del drawable del chevron.

Resultados reales (2026-12-18, tras MOD-016):

- `testDebugUnitTest` + `compileDebugKotlin`: **54 tests, BUILD SUCCESSFUL**.
- Validación manual del usuario: la búsqueda no acepta caracteres que dejan la consulta sin coincidencias y el dispositivo vibra como feedback.

Resultados reales (2026-12-18, tras MOD-017):

- `./gradlew testDebugUnitTest assembleDebug lintDebug --console=plain`: `testDebugUnitTest` y `assembleDebug` **BUILD SUCCESSFUL**; **54 tests, 0 fallos, 0 errores**.
- `compileDebugKotlin`: correcto; los avisos de deprecación son preexistentes.
- `lintDebug`: **22 errores y 107 avisos preexistentes** (`NewApi`, `MissingTranslation`, etc.). La tarea termina en fallo por esos errores conocidos, sin hallazgos nuevos en `Extensions.kt`, `HomeFragment.kt` ni `AppDrawerFragment.kt`.
- No hay unit tests de la vibración (requeriría Robolectric o instrumentación); validado por el usuario en dispositivo (2026-12-31). Casos de la lista de comprobación: swipe up desde Home vibra una vez y no vibran los taps en huecos de home, reloj/calendario/tiempo de pantalla, la apertura de carpetas ni la navegación desde Ajustes.

Resultados reales (2026-12-21, tras MOD-018):

- `./gradlew testDebugUnitTest assembleDebug --console=plain`: **BUILD SUCCESSFUL** (`testDebugUnitTest` + `assembleDebug`).
- `compileDebugKotlin`: correcto; los avisos de deprecación son preexistentes.
- `lintDebug`: no ejecutado en esta pasada.
- Validado por el usuario en dispositivo (2026-12-31). Casos de la lista de comprobación: tap en fila del App Drawer vibra sutilmente; tap en app/clock/date/screen-time del escritorio vibra sutilmente; tap en filas del selector de carpetas vibra sutilmente; swipe izquierda/derecha vibra solo si el gesto está habilitado; doble toque vibra solo si `lockModeOn` está activado; no vibra en auto-launch por búsqueda ni en long-press/gestos deshabilitados; no hay doble vibración perceptible al abrir el drawer por swipe up.

Resultados reales (2026-12-30, sincronización con upstream `abef86a` y retirada de MOD-016, merge `4620c6d`):

- `./gradlew testDebugUnitTest assembleDebug --console=plain`: **BUILD SUCCESSFUL** (también repetido tras los últimos ajustes junto con `lintDebug --continue`). APK debug generado (`app/build/outputs/apk/debug/app-debug.apk`).
- `testDebugUnitTest`: **72 tests, 0 fallos, 0 errores, 0 omitidos**. Incluye los tests previos del fork (carpetas, `PrefsBackupTest`, `ShortcutIdentityTest`) y los nuevos venidos de upstream (`CalculatorTest`, `DrawerSearchTest`, `AppSearchMatcherTest`, `LauncherThemeTest`).
- `./gradlew lintDebug` (también con `--continue`): la tarea termina en fallo por errores de lint, reportando **31 errores y 112 avisos**. Comparación exacta mediante copias limpias con `git archive` en `/tmp/opencode` (mismo SDK/Gradle, eliminadas tras medir):
  - `HEAD` previo al merge (`71e3f25`): **22 errores y 107 avisos** (cifra real medida; algunas notas antiguas decían 106 avisos).
  - Upstream puro `MERGE_HEAD` (`abef86a`): **31 errores y 110 avisos** (upstream ya falla `lintDebug` sin baseline).
  - Nuestro merge: los **31 errores son exactamente los mismos 31 de upstream puro** (comparación de conjuntos de issues `(id, mensaje, rutas)`: 0 errores en el merge que no estén en upstream y 0 de upstream ausentes en el merge). Detalle: 19 `NewApi` (17 ya en `HEAD` + 2 nuevos de upstream en `styles.xml` `CalculationResult` por `android:paddingHorizontal`/`android:paddingVertical`, API 26 con minSdk 24), 10 `MissingTranslation` (3 ya en `HEAD` + 7 nuevas de strings de upstream: `lock_layout_description`, `all_apps`, `select_an_app`, `cannot_hide_pinned_shortcuts`, `settings`, `private_space_lock`, `private_space_unlock`) y 2 `UnsafeImplicitIntentLaunch` (ya en `HEAD`). No se corrigen en esta sync por ser código/recursos de upstream ajenos a nuestras modificaciones (corregirlos sería una decisión aparte: `@RequiresApi`/`translatable`/`lintOptions`).
  - Avisos: los 2 avisos que separan al merge de upstream puro (112 vs 110) son recursos preexistentes del fork (`Overdraw` en `adapter_folder_picker_row.xml` por el fondo del tema cambiado por upstream, y `UnusedResources` de `R.string.new_app_minimal_todo_lists`, cuyo uso en `SettingsFragment` ya estaba comentado en el fork antes del merge-base `0cc0a38` a favor de `tanuj_github`).
  - **Cero hallazgos de lint (errores o avisos)** en `AppDrawerAdapter.kt`, `AppDrawerFragment.kt`, `MainActivity.kt`, `backup/` ni `folders/`. En `fragment_app_drawer.xml` (portrait y land) solo aparece el `Overdraw` de fondo del root que también reporta upstream puro.
- Auditoría estática: 0 marcadores `<<<<<<<`/`=======`/`>>>>>>>` en `app/src` y `README.md`; 0 referencias a APIs retiradas (`lastAcceptedQuery`, `appFilteredList`, `adapter.filter.filter`, `allowAutoLaunch`, `privateSpaceAvailable`/`privateSpaceLocked`/`privateSpaceApps`, `togglePrivateSpaceLock`, `restartLauncherOrCheckTheme`). Verificación de líneas `+` del diff upstream `0cc0a38..abef86a`: presentes al 100 % en los archivos `.kt`/`.xml` salvo las sustituciones conscientes de `AppDrawerAdapter.kt` y `AppDrawerFragment.kt` documentadas arriba. Las copias temporales `/tmp/opencode/lint-head` y `/tmp/opencode/lint-upstream` se borraron tras extraer los resultados.
- Sincronización validada por el usuario en dispositivo (2026-12-31). Casos de la lista de comprobación: apertura del drawer (swipe, tecla Menu #472, intent `OPEN_APP_DRAWER` #712), búsqueda con diacríticos/apóstrofes (#812) y recursiva en carpetas/subcarpetas (MOD-011), ausencia de rechazo de caracteres tras retirar MOD-016, calculadora en raíz y dentro de carpetas (#816) sin auto-launch ni superposición de lista, auto-launch único sin dobles lanzamientos ni lanzamientos obsoletos (#802) y nunca de carpetas, Private Space bloqueado/oculto/desbloqueado (#790) en raíz y ausente dentro de carpetas, ocultar una app en raíz sin que desaparezca de sus carpetas (y sin parpadeo) y sin duplicar filas (#794), no vaciado del drawer al volver del selector (MOD-014), apertura de carpetas desde resultados de búsqueda y Atrás, `keepScreenOnStop` del backup SAF junto a reinicio por cambio de tema (#793), TalkBack de slots home/settings/app drawer (#808), tamaño de texto 2× con long-press (#804), renombrado sobre el teclado (#410) y vibraciones MOD-017/MOD-018 (sin vibración de búsqueda sin resultados).

Resultados reales (2026-12-31, tras MOD-019 y MOD-020):

- `gradle testDebugUnitTest assembleDebug --console=plain` (Gradle 8.11.1, JDK 21, en una copia del árbol de trabajo): **BUILD SUCCESSFUL**.
- `testDebugUnitTest`: **88 tests, 0 fallos, 0 errores, 0 omitidos** (72 anteriores, menos 3 de la política de duplicados retirada, más 19 nuevos: 14 en `FolderReferencesTest` y 5 en `FolderMembershipTest`).
- Con el código anterior, 14 de los 19 tests nuevos fallaban. Los otros 5 son guardas de comportamiento que no cambia: ocultación en la raíz de lo que está en carpetas del cajón, borrado al sustituir la última referencia, movimiento de carpetas y vuelta a la raíz de una app o shortcut asignado directamente al escritorio y a un gesto.
- `lintDebug` y `assembleRelease`: no ejecutados.
- Validado por el usuario en dispositivo (2026-12-31).

Resultados reales (2026-12-31, tras MOD-021):

- `gradle testDebugUnitTest assembleDebug --console=plain` (Gradle 8.11.1, JDK 21, en una copia del árbol de trabajo): **BUILD SUCCESSFUL**.
- `testDebugUnitTest`: **94 tests, 0 fallos, 0 errores, 0 omitidos** (88 anteriores más 6 en `FolderMembershipTest`).
- `lintDebug`: 31 errores y 112 avisos, las mismas cifras ya registradas; sigue fallando por los errores de upstream. `assembleRelease`: no ejecutado.
- Validado por el usuario en dispositivo (2026-12-31).

Resultados reales (2026-12-31, tras MOD-023):

- `gradle testDebugUnitTest assembleDebug --console=plain` (Gradle 8.11.1, JDK 21, en una copia del árbol de trabajo): **BUILD SUCCESSFUL**.
- `testDebugUnitTest`: **98 tests, 0 fallos, 0 errores, 0 omitidos** (4 nuevos en `FolderUnreadableDataTest`; 3 fallaban con el código anterior).
- `lintDebug` y `assembleRelease`: no ejecutados.
- Validado por el usuario en dispositivo (2026-12-31); los datos ilegibles solo se han probado en JVM.

Resultados reales (2026-12-31, tras MOD-024):

- `gradle testDebugUnitTest assembleDebug --console=plain` (Gradle 8.11.1, JDK 21, en una copia del árbol de trabajo): **BUILD SUCCESSFUL**.
- `testDebugUnitTest`: **104 tests, 0 fallos, 0 errores, 0 omitidos** (6 nuevos en `FolderSearchTest`; 4 fallaban con el código anterior).
- `lintDebug` y `assembleRelease`: no ejecutados.
- Validado por el usuario en dispositivo (2026-12-31).

Resultados reales (2026-12-31, tras MOD-025):

- `gradle testDebugUnitTest assembleDebug --console=plain` (Gradle 8.11.1, JDK 21, en una copia del árbol de trabajo): **BUILD SUCCESSFUL**.
- `testDebugUnitTest`: **109 tests, 0 fallos, 0 errores, 0 omitidos** (5 nuevos y 1 adaptado en `FolderSearchTest`; 5 de esos 6 fallaban con el código anterior).
- `lintDebug` y `assembleRelease`: no ejecutados.
- Validado por el usuario en dispositivo (2026-12-31).

Resultados reales (2026-12-31, tras MOD-026):

- `gradle testDebugUnitTest assembleDebug --console=plain` (Gradle 8.11.1, JDK 21, en una copia del árbol de trabajo): **BUILD SUCCESSFUL**.
- `testDebugUnitTest`: **113 tests, 0 fallos, 0 errores, 0 omitidos** (4 nuevos en `FolderRulesTest`; 2 fallaban con el código anterior).
- `lintDebug` y `assembleRelease`: no ejecutados.
- Validado por el usuario en dispositivo (2026-12-31).

Resultados reales (2026-12-31, tras MOD-027):

- `gradle testDebugUnitTest assembleDebug --console=plain` (Gradle 8.11.1, JDK 21, en una copia del árbol de trabajo): **BUILD SUCCESSFUL**.
- `testDebugUnitTest`: **116 tests, 0 fallos, 0 errores, 0 omitidos** (3 nuevos en `FolderNavigationTest`; 2 fallaban con el código anterior). El botón de renombrar un hueco no tiene prueba automática.
- `lintDebug` y `assembleRelease`: no ejecutados.
- Validado por el usuario en dispositivo (2026-12-31).

Resultados reales (2026-12-31, tras eliminar código sin uso):

- `gradle testDebugUnitTest assembleDebug lintDebug --continue --console=plain` (Gradle 8.11.1, JDK 21, en una copia del árbol de trabajo): pruebas y APK correctos; `lintDebug` falla por los errores ya conocidos.
- `testDebugUnitTest`: **116 tests, 0 fallos, 0 errores, 0 omitidos**.
- `lintDebug`: los mismos **31 errores** y **113 avisos**, uno más que antes: `R.string.remove`, de upstream, quedó sin uso con MOD-025. Se conserva para no modificar las traducciones de upstream.
- `assembleRelease`: no ejecutado.

Resultados reales (2026-12-31, tras MOD-028):

- `gradle testDebugUnitTest assembleDebug --parallel --console=plain` (Gradle 8.11.1, JDK 21, en una copia del árbol de trabajo): **BUILD SUCCESSFUL**; **116 tests, 0 fallos, 0 errores, 0 omitidos**.
- `SetupProvider` no tiene prueba automática (necesita servicios de Android) y no se ha comprobado la recepción en Pro Launcher.
- `lintDebug` y `assembleRelease`: no ejecutados.

Resultados reales (2027-01-01, sincronización con upstream `800ddb0`):

- `gradlew testDebugUnitTest assembleDebug` y `gradlew lintDebug assembleRelease` (Gradle 8.11.1, JDK 21, Windows, en una copia del árbol de trabajo): **BUILD SUCCESSFUL**. El APK release no está firmado y no se ha probado.
- `testDebugUnitTest`: **135 tests, 0 fallos, 0 errores, 0 omitidos** (los 116 anteriores más 19 de upstream).
- `lintDebug`: **0 errores y 110 avisos**; upstream `800ddb0` puro da 0 y 108. Los dos avisos propios son el `Overdraw` de `adapter_folder_picker_row.xml` y `R.string.remove` sin uso (MOD-025).
- Comparadas las líneas añadidas por el fork y por upstream desde `abef86a` con el árbol final: solo faltan las combinadas o sustituidas a propósito.
- Probado en emulador (Android 16, APK debug): crear, anidar, renombrar y borrar carpetas; nombre vacío; casilla de MOD-021 en ambos estados; búsqueda recursiva y Enter sobre una app y una carpeta; calculadora dentro de una carpeta; carpeta en un hueco y en un gesto; Atrás a Inicio; selector de reloj sin carpetas; apps ocultas en el selector de huecos y ausentes del cajón; backup y restauración; actualización desde `v6.11.5-12` conservando carpetas; giro en tamaño de tableta. Sin cierres inesperados.
- No comprobado: vibración, espacio privado, pinned-shortcuts reales, pantallas e-ink, tema claro y validación del usuario en su móvil.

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

MOD-013 validada por el usuario en dispositivo (2026-12-31). Casos de la lista de comprobación:

- Guardar un backup desde Ajustes y comprobar que el archivo JSON es legible.
- Restaurar en la misma instalación: carpetas, referencias de escritorio/swipe, apps ocultas, renombrados, tema, tamaño de texto y wallpaper diario.
- Restaurar sobre una instalación distinta o tras desinstalar/reinstalar.
- Cancelar los diálogos de selección y confirmación sin modificar datos.
- Abrir un archivo inválido y comprobar que no se altera nada.

Validado por el usuario en dispositivo (2026-12-31). Casos de la lista de comprobación: comportamiento final de MOD-010 y MOD-011 (teclado y búsqueda recursiva en dispositivos reales), comprobar en dispositivo que desaparece el warning `RecyclerView does not support scrolling...` con MOD-012, comprobar que el chevron de carpeta escala con el tamaño de texto (MOD-015) y una pasada completa de aceptación.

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
| 2026-12-18 | Rechazar entrada de búsqueda sin coincidencias en el App Drawer (MOD-016, retirada después) | Búsqueda/App Drawer | `d8061a3` |
| 2026-12-18 | Vibración háptica al abrir el App Drawer con swipe up | App Drawer / haptics | `c828508` |
| 2026-12-21 | Vibración háptica sutil al tocar elementos de lista/escritorio (MOD-018) | App Drawer / haptics | `0eda2f0` |
| 2026-12-21 | `EFFECT_TICK` en vibraciones (ajuste de MOD-018) | App Drawer / haptics | `f7fe53c` |
| 2026-12-26 | Fila completa tappable en Home conservando doble toque para bloquear (ajuste MOD-018) y merge previo de upstream `0cc0a38` | Home / Infraestructura | `0fa8b1b`, merge `71e3f25` |
| 2026-12-30 | Retirada de MOD-016 por decisión de producto (incompatible con #816, #790, #794, #802) | Búsqueda/App Drawer | `4620c6d` (sin `git revert`) |
| 2026-12-30 | Sincronización con `upstream/master` (`abef86a`): calculadora #816, Private Space #790, `DrawerSearch` #802, ocultar sin duplicados #794, a11y #808, Menu key #472, intent #712, etc., conservando carpetas, backup y MOD-017/018 | Infraestructura / Carpetas / Backup | `4620c6d` |
| 2026-12-31 | Raíz del cajón según carpetas alcanzables; las carpetas en huecos ocultos o gestos desactivados se conservan (MOD-019) | Carpetas | `a0e150c` |
| 2026-12-31 | Apps y pinned-shortcuts en un número ilimitado de carpetas (MOD-020) | Carpetas | `a0e150c` |
| 2026-12-31 | Casilla «Conservar también en esta carpeta» en el selector (MOD-021) | Carpetas | `79c48e4` |
| 2026-12-31 | Cerrar el diálogo «Nueva carpeta» al destruirse el selector (MOD-022) | Carpetas | `3bf218f` |
| 2026-12-31 | Datos de carpetas ilegibles: no vaciar huecos ni gestos y conservar una copia (MOD-023) | Carpetas | `3e759fc` |
| 2026-12-31 | Búsqueda: recuperar las apps del espacio privado y todas las entradas de un paquete (MOD-024) | Búsqueda | `02d83bb` |
| 2026-12-31 | Orden y retirada de resultados que están en carpetas, y todas las entradas de un paquete al abrir la carpeta (MOD-025) | Búsqueda / Carpetas | `96416e0` |
| 2026-12-31 | Carpetas fuera de reloj, calendario y tiempo de uso, y nombres únicos al moverlas (MOD-026) | Carpetas | `9d983a2` |
| 2026-12-31 | Carpetas en Inicio: Atrás tras el selector y renombrar un hueco (MOD-027) | Carpetas / Inicio | `70c7f4a` |
| 2026-12-31 | Eliminar código propio sin uso: métodos de `folders/`, parámetros de `vibrateTap` y `listVersion` del adaptador. Sin cambios de comportamiento | Infraestructura | `a03da85` |
| 2026-12-31 | Recuperar en `.gitignore` las exclusiones de upstream `/captures`, `.externalNativeBuild`, `.cxx` y `google-services.json` (retiradas en `3ba6ce1`) | Infraestructura | `6a2381f` |
| 2026-12-31 | No enviar carpetas a Pro Launcher (MOD-028) | Carpetas | `366de5b` |
| 2026-12-31 | Poner al día la documentación: merge `4620c6d`, versiones, inventario y validaciones manuales | Documentación | `1b2bc63`, `b58ec03` |
| 2027-01-01 | Sincronización con `upstream/master` (`800ddb0`, v7.1.1): diálogos nativos, paneles de cristal en Ajustes, e-ink, pantallas grandes y lista separada para selectores, conservando todos los MOD vigentes | Infraestructura / Carpetas / Backup | Pendiente |

## 11. Problemas conocidos y deuda técnica

- Lint da 0 errores y 110 avisos tras la sincronización con `800ddb0`: upstream corrigió los 31 errores que arrastraba. Dos avisos son propios (sección 8).
- La búsqueda **ya no rechaza** la entrada cuando no hay coincidencias (MOD-016 **retirada** en la sync con `abef86a` por decisión de producto). Ahora una consulta sin resultados deja la lista vacía y, al pulsar Enter/IME action sin coincidencias en `adapter.itemCount == 0`, abre la búsqueda web de Olauncher (`openSearch`), salvo si empieza por `!` (abre DuckDuckGo) o es una expresión matemática (copia el resultado de la calculadora). Ya no vibra al teclear caracteres sin coincidencias.
- Las vibraciones usan `Vibrator` directo (no `performHapticFeedback`), por lo que no respetan el ajuste de “vibración al tocar” del sistema, a cambio de ser consistentes entre la apertura del drawer y los taps/gestos. El feedback usa `EFFECT_TICK` (API 29+) con fallback one-shot de 15 ms (o 15 ms por defecto en `vibrateTap`); el antiguo one-shot de 40 ms de MOD-016 ya no existe. No tienen preferencia propia, por decisión de producto.
- `allowDuplicateItems`, `showFoldersFirst` y `showKeyboardInFolders` no tienen interfaz de usuario, por especificación.
- `showFoldersFirst` usa `false` por defecto en el fork; la especificación proponía `true`.
- La búsqueda recursiva no muestra la ruta de la carpeta de origen de cada resultado; los resultados de subcarpetas aparecen como filas planas.
- Al abrir una carpeta desde un resultado de búsqueda, Atrás vuelve al nivel donde se estaba buscando, no a la carpeta padre real del resultado.
- La pila de navegación de carpetas es interna al fragmento y no se conserva ante recreación por configuración. Desde la sync con `800ddb0`, girar una tableta ya no vuelve a Inicio: si la carpeta se abrió desde el cajón se muestra la raíz del cajón; si se abrió desde Inicio o un gesto, se conserva.
- Los pinned-shortcuts fijados por otro launcher no son visibles para Olauncher; hay que volver a fijarlos desde la app de origen.
- La identidad de app dentro de carpetas es `package|user`, sin actividad; varias actividades del mismo paquete entran y salen juntas de una carpeta (MOD-025).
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
