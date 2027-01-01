# Guía de sincronización con el repositorio original

## 1. Objetivo

Este documento define el procedimiento para incorporar al fork los cambios publicados en el repositorio original de Olauncher.

El objetivo principal es mantener el fork razonablemente sincronizado con upstream, conservando todas las funcionalidades propias.

La sincronización debe realizarse de forma cuidadosa e incremental, priorizando la compatibilidad con el proyecto original.

## 2. Reglas fundamentales

1. Nunca sobrescribir el fork con el repositorio original.
2. Nunca descartar funcionalidades propias para resolver conflictos más fácilmente.
3. Nunca asumir que una operación de merge o rebase conservará automáticamente el comportamiento esperado.
4. Analizar siempre los cambios de upstream antes de incorporarlos.
5. Identificar las dependencias entre los cambios originales y las modificaciones propias.
6. Conservar el comportamiento original de upstream salvo que exista un requisito documentado del fork que indique lo contrario.
7. Preferir las implementaciones originales cuando sean compatibles con los requisitos del fork.
8. Evitar cambios innecesarios en archivos ajenos a la sincronización.
9. Nunca resolver conflictos seleccionando automáticamente «ours» o «theirs» sin analizar las consecuencias.
10. No considerar completada una sincronización hasta haber verificado el resultado.

## 3. Configuración del repositorio y Git

Antes de la primera sincronización, inspeccionar el repositorio y verificar:

- El remoto de Git denominado `origin`.
- El remoto de Git denominado `upstream`.
- Las ramas locales.
- La rama actual.
- El último commit de upstream.
- El commit común a partir del cual divergen el fork y upstream.

Configuración esperada:

- `origin`: repositorio del fork personalizado.
- `upstream`: repositorio original de Olauncher.

### Estado actual (2027-01-01)

- `origin`: `https://github.com/ryosoftware/Olauncher.git` (fork).
- `upstream`: `https://github.com/tanujnotes/Olauncher` (remoto ya configurado).
- Última sincronización: `800ddb0` (v7.1.1), con el merge pendiente de commit; versión `v7.1.1-1` (`versionCode 118`).
- Sincronizaciones anteriores: merge `4620c6d` (integró `abef86a`) y merge `71e3f25` (integró `0cc0a38`; antes, `fbad0fd` integró `480d897`).

Antes de la primera sincronización:

1. Añadir el repositorio original como remoto `upstream`.
2. Confirmar que `origin` sigue apuntando al fork.
3. Confirmar que el árbol de trabajo está limpio o los cambios están preservados.

Comandos de ejemplo:

```bash
git remote -v
git branch -vv
git status
git log --oneline --graph --decorate -20
```

Si no existe el remoto `upstream`, identificar la URL del repositorio original mediante fuentes fiables antes de añadirlo.

Nunca asumir una URL.

## 4. Comprobaciones previas a la sincronización

### 4.1. Comprobar el estado del repositorio

- Asegurarse de que el árbol de trabajo está limpio.
- Identificar modificaciones sin confirmar.
- Comprobar si hay trabajo pendiente.
- Confirmar la rama actual.
- Asegurarse de que el estado actual del fork está confirmado mediante commits o preservado de forma segura.

Nunca descartar modificaciones sin confirmar.

Si el árbol de trabajo no está limpio, detener el procedimiento y explicar qué debe guardarse o confirmarse antes de continuar.

### 4.2. Identificar los puntos de sincronización

Determinar:

- El ancestro común entre el fork y upstream.
- El último commit de upstream incorporado al fork.
- El HEAD actual de upstream.
- El HEAD actual del fork.

Utilizar el historial de Git y la información de merge-base. No depender exclusivamente de la documentación.

### 4.3. Revisar los cambios entrantes

Obtener los cambios de upstream e inspeccionar todos los commits posteriores al último commit integrado.

Revisar:

- Mensajes de los commits.
- Archivos modificados.
- Diferencias relevantes.
- Nuevas dependencias.
- Cambios en interfaces públicas.
- Cambios en modelos de datos.
- Cambios en persistencia.
- Cambios en el ciclo de vida de la aplicación y navegación.
- Cambios en componentes de interfaz.
- Cambios en la configuración de construcción.

No integrar cambios sin comprender previamente su posible impacto.

## 5. Análisis de impacto

Comparar los cambios entrantes de upstream con el registro de modificaciones propias de `FORK_MAINTENANCE.md`.

Clasificar cada cambio entrante:

| Categoría | Descripción |
|---|---|
| No relacionado | No afecta a las funcionalidades propias. |
| Compatible | Afecta a zonas modificadas, pero no entra en conflicto con su comportamiento. |
| Solapado | Modifica los mismos archivos o componentes que alguna funcionalidad propia. |
| Conflictivo | Introduce un comportamiento incompatible con los requisitos del fork. |
| Potencialmente incompatible | Puede invalidar supuestos, persistencia o interfaces utilizadas por funcionalidades propias. |

Para cada cambio solapado, conflictivo o potencialmente incompatible:

1. Identificar la funcionalidad propia afectada.
2. Explicar las consecuencias sobre su comportamiento.
3. Determinar si se puede reutilizar la implementación original.
4. Definir las adaptaciones necesarias.
5. Identificar las pruebas necesarias para validar el resultado.

Actualizar el análisis de impacto antes de realizar modificaciones arriesgadas.

## 6. Estrategia de sincronización

Seleccionar la estrategia más segura según el historial del repositorio.

Preferir la sincronización mediante merge normal cuando sea posible, conservando el historial de commits existente del fork.

Utilizar rebase únicamente cuando se solicite expresamente o exista una razón técnica clara y se comprendan sus implicaciones para las ramas compartidas.

Nunca reescribir el historial publicado sin autorización expresa.

Evitar sustituir el proyecto completo por una copia nueva de upstream.

## 7. Resolución de conflictos

Cuando aparezcan conflictos:

1. Identificar la finalidad del cambio original.
2. Identificar la finalidad de la modificación propia.
3. Comprender el comportamiento esperado de ambos.
4. Implementar una solución combinada siempre que sea posible.
5. Conservar las mejoras originales que no contradigan los requisitos del fork.
6. Conservar las funcionalidades propias.
7. Minimizar el alcance de la resolución.
8. Documentar cualquier divergencia intencionada.

Si un conflicto requiere una decisión funcional ambigua, detenerse y solicitar aclaraciones antes de realizar cambios irreversibles.

No utilizar la resolución automática de conflictos como sustituto de la comprensión del código.

## 8. Validación de funcionalidades propias

Después de integrar los cambios, verificar todas las funcionalidades propias afectadas.

Para la gestión de carpetas, consultar `../FOLDER_FEATURE.md` y comprobar como mínimo:

- Creación de carpetas.
- Renombrado de carpetas.
- Eliminación de carpetas.
- Incorporación de aplicaciones a carpetas.
- Incorporación de pinned-shortcuts a carpetas.
- Movimiento de carpetas entre ubicaciones jerárquicas.
- Navegación por carpetas anidadas.
- Navegación mediante el botón Atrás.
- Ordenamiento de carpetas.
- Integración con el escritorio.
- Integración con acciones de deslizamiento.
- Contador de referencias.
- Persistencia después de reiniciar la aplicación.
- Prevención de relaciones circulares entre carpetas.
- Eliminación correcta de carpetas sin referencias activas.
- Búsqueda recursiva en el nivel actual y sus subcarpetas.
- Visibilidad de la barra de búsqueda dentro de carpetas.
- Teclado automático en carpetas según `autoShowKeyboard` y `showKeyboardInFolders`.

También deben verificarse las funcionalidades originales afectadas.

No asumir que una compilación correcta demuestra que todo funciona correctamente.

## 9. Construcción y verificación

Ejecutar los comandos reales de construcción y pruebas del proyecto.

Determinar los comandos correctos a partir de la configuración y documentación del repositorio.

Como mínimo, cuando estén disponibles:

- Compilar la aplicación.
- Ejecutar pruebas unitarias.
- Ejecutar pruebas de integración relevantes.
- Ejecutar análisis estático o comprobaciones de estilo.
- Verificar el empaquetado de la aplicación.

Registrar:

- Comandos ejecutados.
- Resultados.
- Errores.
- Pruebas no disponibles.
- Pruebas no ejecutadas.
- Riesgos pendientes.

Nunca informar como satisfactorias pruebas que no se hayan ejecutado.

## 10. Actualización de la documentación

Después de completar una sincronización, actualizar:

### FORK_MAINTENANCE.md

- Último commit de upstream integrado.
- Commit actual del fork.
- Inventario de archivos modificados.
- Registro de modificaciones propias.
- Decisiones de implementación que hayan cambiado.
- Nueva deuda técnica o problemas resueltos.

### Documentación de funcionalidades

Actualizar las especificaciones únicamente cuando haya cambiado realmente el comportamiento requerido.

### Este documento

Registrar las decisiones importantes y las lecciones aprendidas durante la sincronización.

## 11. Historial de sincronizaciones

Mantener un historial de las operaciones de sincronización.

| Fecha | Commit de upstream | Commit del fork | Resultado | Observaciones |
|---|---|---|---|---|
| 2026-11-10 | `2606973` | `0dc1c57` | Sin sincronizar | Base del fork; 9 commits propios; hay cambios locales pendientes |
| 2026-11-20 | `480d897` | `fbad0fd` | Merge realizado | Integrados `51bd5b2` y PR #791 (solo `fastlane/`); sin conflictos |
| 2026-12-08 | `480d897` | `6192b69` | Sin cambios nuevos | `origin` al día con el fork; entonces faltaba el remoto `upstream` (ya configurado) |
| 2026-12-26 | `0cc0a38` | `71e3f25` | Merge realizado (por el usuario) | Merge intermedio previo a esta sesión; incluye MOD-016 (`d8061a3`), MOD-017 (`c828508`) y MOD-018 (`0eda2f0`, `f7fe53c`, `0fa8b1b`). |
| 2026-12-30 | `abef86a` (`upstream/master`) | `4620c6d` (primer padre `71e3f25`) | Completado | Merge-base `0cc0a38`. 8 archivos en conflicto: `README.md`, `MainActivity.kt`, `HomeFragment.kt`, `AppDrawerAdapter.kt`, `AppDrawerFragment.kt`, `strings.xml`, `fragment_app_drawer.xml` y `layout-land/fragment_app_drawer.xml`. MOD-016 retirada por decisión de producto. Tests (72) y `assembleDebug` en verde; lint con los mismos 31 errores que upstream puro. |
| 2027-01-01 | `800ddb0` (`upstream/master`, v7.1.1) | Pendiente (primer padre `f533a2e`) | Resuelto; falta el commit y la validación en el móvil | Merge-base `abef86a`, 19 commits. 9 archivos en conflicto y 4 problemas sin marcador (11.2). 135 tests, `assembleDebug`, `assembleRelease` y lint correctos. |

### 11.1 Decisiones y lecciones aprendidas en la sincronización con `abef86a` (2026-12-30)

**Contenido de upstream incorporado (`0cc0a38..abef86a`, 18 commits sin contar merges):**
- Calculadora en la búsqueda del App Drawer (#816, `3ccd00a`): `Calculator.kt`, vista `calculationResult` en ambos layouts del App Drawer y estilo `CalculationResult` en `styles.xml`. El `LinearLayout` contenedor de `calculationResult` + `recyclerView` sustituye al `FrameLayout` de MOD-012; `recyclerView` sigue siendo nieto del root con `animateLayoutChanges="true"`, por lo que MOD-012 se mantiene cumplido sin superponer el resultado del cálculo.
- Apertura del App Drawer con tecla Menu (#472, `07df508`) e intent `app.olauncher.action.OPEN_APP_DRAWER` (#712, `33b99bb`), documentados en `README.md`.
- Refresco de apps ocultas al deshabilitar/rehabilitar apps (#306, `99be5de`).
- Insets de la barra de búsqueda sin teñir la status bar (#796, `7be7884`), campos de renombrado por encima del teclado (#410, `a786b91`) y TalkBack / content descriptions (#808, `213fc5a`). En `HomeFragment.setHomeAppText` se pone `contentDescription = null` antes de la rama de carpetas (`folderRepository.folderName`, con `showEmptySlot` si la carpeta ya no existe).
- Tema/color consistentes (#793, `7d1deaf`, `setPlainWallpaperByTheme` en `SettingsFragment`), etiqueta de wallpaper con wrap (#800), tamaño de texto de teléfono hasta 2× con pulsación larga en `+` (#804) y apóstrofes tipográficos en búsqueda (#812, ya presente en `separatorsRegex` de `AppSearchMatcher`).
- Evitar filas duplicadas al ocultar apps (#794, `52299fa`): `appsList` pasa a `private` e inmutable y `appHideListener` deja de recibir `position` ni mutar `appFilteredList`.
- Búsqueda de Private Space y ajuste de ocultar bloqueado (#790, `2c255ea`): `MainViewModel.privateSpaceRows` (`[header]` bloqueado o `header + apps` desbloqueado; `PrivateSpaceHeader.hiddenUntilSearched` y `user = handle` del perfil privado) sustituye a `privateSpaceAvailable`, `privateSpaceLocked` y `privateSpaceApps`. `AppDrawerFragment` ahora observa `privateSpaceRows` y **ya no construye `PrivateSpaceHeader` manualmente**; `filterRows` del adapter gestiona `hiddenUntilSearched` y `matchesPrivateSpaceLabel`.
- Anti doble lanzamiento por búsquedas obsoletas (#802, `332aaf0`): nueva clase `DrawerSearch` (`query`, `changeQuery`, `consumeAutoLaunch`, `cancelAutoLaunch`), guardas `!isResumed || currentDestination != R.id.appListFragment` en click y submit, `closeDrawer()` con `popBackStack(R.id.appListFragment, true)` y `adapter.cancelAutoLaunch()` en `onPause`/`onFolderChanged`. Tests `DrawerSearchTest` incluidos.
- SetupProvider comparte ajustes compatibles con Pro Launcher en el primer setup (`64e18e1`), categorías de Ajustes (`0a22031`), traducciones al urdu (#806) e indonesio (`460eb89`). `SetupProvider` dispara `ExportedContentProvider` en lint, pero ya viene de upstream.

**Retirada de MOD-016 (decisión de producto explícita del usuario):**
- Se comprobó con una simulación 3-way fuera del repo que los conflictos de `AppDrawerFragment` se producían **también sin MOD-016**, por lo que no se retiró para facilitar el merge.
- Se retiró porque choca funcionalmente con cuatro cambios de upstream a la vez: (1) rechaza expresiones de la calculadora #816 (`12+34`) por no ser etiquetas de apps; (2) rompe el desbloqueo de Private Space por búsqueda #790 (excluía `PrivateSpaceHeader` y no usaba `matchesPrivateSpaceLabel`); (3) no compila tras #794 porque `hasSearchMatch` leía `adapter.appsList` (ahora `private`); y (4) al revertir el texto del `SearchView` desincroniza `query` de `DrawerSearch` (#802) y puede disparar auto-launch inconsistente.
- Se eliminaron `lastAcceptedQuery`, `hasSearchMatch()`, `vibrateNoMatch()` y las llamadas a `appLabelMatches` propias de MOD-016 en el fragmento. **Se conservaron** `android.permission.VIBRATE` y `Context.vibrateTap` porque los usan MOD-017 y MOD-018.

**Cómo se adaptaron los MODs conservados sobre la estructura nueva de upstream:**
- `AppDrawerAdapter` conserva de upstream `ListAdapter` + `DIFF_CALLBACK`, `Filter` interno `appFilter` con `Matches` y `DrawerSearch`, y añade del fork `folderContext`, `onFolderAction`, `folderRemoveLabel`, `searchCorpus` y `onCommitted: Runnable?` en `setAppList`. `publishResults` ejecuta los callbacks de commit pendientes dentro del callback de `submitList` (mantiene el scroll post-commit de MOD-005).
- MOD-011 (búsqueda recursiva) sobre `filterRows` de upstream: con query no vacía `matches` se calcula sobre `searchCorpus ?: rows` excluyendo `PrivateSpaceHeader`, filas dummy (`appPackage.isEmpty()`) y aplicando `appLabelMatches`; la sección de Private Space se toma siempre de las filas visibles (`rows`), nunca del corpus, para no duplicarla ni sacar apps de PS ocultas dentro de carpetas cuando PS está bloqueado. Ojo: `header.user` es el `UserHandle` del perfil privado (`handle`), no el personal; por eso `matches.filterNot { it.user == header.user }` solo quita de `matches` las apps de PS que ya vienen al final y **respeta las carpetas** (cuyo `user` es el personal).
- MOD-014 adaptada: `appsList` es inmutable y cada `setAppList` crea una referencia nueva (`apps + dummy`); la guarda de `publishResults` exige `matches.source === appsList`, mismo `corpus` y `query == search.query`. La antigua guarda «ignorar vacío con query vacía» ya no hace falta porque con query vacía `filterRows` siempre incluye la fila dummy de padding.
- Carpetas y auto-launch: `autoLaunch()` exige `appPackage.isNotEmpty()` y `!isFolderMarker(appPackage)` para no abrir carpetas automáticamente (las carpetas usan `folder:<id>` no vacío). `launchFirstInList()` (Enter explícito) sí abre la carpeta si es el primer resultado, como en HEAD. `DrawerSearch` reemplaza a los flags manuales `allowAutoLaunch`/`autoLaunchedQuery`/`isBangSearch` (que se eliminaron), manteniendo las exclusiones de `!` y espacio inicial.
- Apps ocultas en carpetas al ocultar desde la raíz: upstream cambió `appHideListener` para llamar `viewModel.getHiddenApps()` solo cuando `flag == FLAG_HIDDEN_APPS`. Eso rompería la especificación de carpetas (`FOLDER_FEATURE.md` 16.6: «Ocultar una aplicación en la vista principal no elimina sus referencias dentro de carpetas»), porque el contenido de carpeta se resuelve con `currentHiddenApps`. Se conserva la llamada incondicional a `getHiddenApps()` del fork y el observer de `hiddenApps` ignora `null` (valor transitorio que publica `getHiddenApps()` al recargar) para que las apps ocultas dentro de carpetas no parpadeen.

**Lecciones de verificación:**
1. Medir `lintDebug` tanto en `HEAD` como en `MERGE_HEAD` puros (se hizo con `git archive` en `/tmp/opencode`, sin tocar el repo) antes de atribuir errores de lint al merge: `HEAD` daba 22 errores / 107 avisos y upstream puro `abef86a` ya da **31 errores / 110 avisos**. Los 9 errores adicionales son de upstream sin baseline: 2 `NewApi` por `android:paddingHorizontal`/`paddingVertical` en `styles.xml` `CalculationResult` (API 26, minSdk 24) y 7 `MissingTranslation` (`lock_layout_description`, `all_apps`, `select_an_app`, `cannot_hide_pinned_shortcuts`, `settings`, `private_space_lock`, `private_space_unlock`). Los 31 errores del merge resultante son exactamente los mismos 31 de upstream puro.
2. No fiarse de los auto-merges silenciosos: conviene cruzar todas las líneas añadidas por upstream (`git diff merge-base..MERGE_HEAD`) contra el working tree para detectar líneas revertidas sin marcador. Así se confirmó que `SettingsFragment.kt` auto-fusionó correctamente (sus diffs respecto a `HEAD` son cambios de upstream: `labelSettings()`, `setPlainWallpaperByTheme`, quitar `getHiddenApps()` de `showHiddenApps()` porque `AppDrawerFragment` ya lo llama en `FLAG_HIDDEN_APPS`, etc.), y que el `footer` con `tanuj_github` era una decisión previa del fork (anterior al merge-base `0cc0a38`), no una pérdida de este merge.
3. Orden de resolución que funcionó bien: bloques pequeños primero (`strings.xml`, `HomeFragment.kt`, layouts, `MainActivity.kt`, `README.md`) y núcleo (`AppDrawerAdapter.kt`, `AppDrawerFragment.kt`) al final, sobrescribiendo limpio el adapter/fragment con una fusión consciente en vez de editar 8–9 bloques con marcadores.

### 11.2 Decisiones y lecciones de la sincronización con `800ddb0` (2027-01-01)

**Conflictos y resolución:**
- `MainActivity.onStop`: se combinan `!keepScreenOnStop` (MOD-013) y `!isChangingConfigurations` (upstream).
- `HomeFragment.showAppList`: vibración (MOD-017) y `getAppList()` solo para `FLAG_LAUNCH_APP`. Los selectores de huecos y gestos usan `pickerApps`, que carga `AppDrawerFragment.onStart`, para que las apps ocultas no lleguen al cajón normal.
- `AppDrawerFragment`: `getAppList(includeHiddenApps)` de upstream, conservando la recarga incondicional de `getHiddenApps()` al ocultar.
- `AppDrawerAdapter`: `showAvailability` y `saveRename` de upstream junto al menú, los textos y la vibración del fork. Una carpeta con el nombre vacío conserva el suyo porque no tiene `hint`.
- `SettingsFragment` y `fragment_settings.xml`: diseño de upstream con la sección de backup, el pie de atribución y los enlaces ocultos del fork. «Valorar» y «Compartir» también se ocultan en el menú nuevo de tres puntos (`launcher_actions.xml`, `android:visible="false"`); se conservan los elementos y su código en `showLauncherMenu`. Se acepta la eliminación de `layout-land/fragment_settings.xml`.

**Problemas que Git no marcó como conflicto:**
1. `FolderDialogs.kt` usaba `DialogBaseBinding`, de un layout eliminado por upstream.
2. `BackupRestoreController.kt` pasaba un recurso a `createDialog`, que ahora espera texto.
3. `launchFirstMatch` llamaba a `filterRows` sin `searchCorpus`; sin él, Enter no encuentra lo que está en carpetas.
4. `TranslationTest` exige `strings.xml` completo en todos los idiomas. Las cadenas propias van en archivos aparte (`strings_folders.xml`, `strings_backup.xml`, `strings_fork.xml`).

**Lección:** tras resolver los marcadores, buscar en `folders/` y `backup/` usos de recursos o funciones que upstream haya eliminado o cambiado.

## 12. Recuperación y reversión

Antes de una sincronización arriesgada:

- Preservar el estado actual del fork.
- Asegurarse de que el commit inicial pueda identificarse.
- Utilizar una rama específica para la sincronización.
- Mantener los cambios de sincronización separados de otros trabajos de desarrollo.

Si la integración falla:

1. No descartar el estado de trabajo actual.
2. Identificar el punto del fallo.
3. Preservar el trabajo útil realizado durante la resolución de conflictos.
4. Restaurar el último estado conocido como correcto si es necesario.
5. Documentar el fallo y los pasos de recuperación.

Nunca ejecutar operaciones destructivas de Git sin comprender sus consecuencias.

## 13. Instrucciones para agentes de IA

Cualquier agente de IA que realice una sincronización debe:

1. Leer `AGENTS.md`.
2. Leer `FORK_MAINTENANCE.md`.
3. Leer las especificaciones de las funcionalidades afectadas.
4. Leer este documento.
5. Inspeccionar el historial real de Git y el estado del árbol de trabajo.
6. Revisar los cambios entrantes de upstream antes de modificar archivos.
7. Conservar las funcionalidades propias.
8. Ejecutar las comprobaciones disponibles.
9. Actualizar toda la documentación afectada.
10. Presentar un informe final que describa qué se ha integrado, qué se ha adaptado y qué queda pendiente.

La IA no debe asumir que las decisiones tomadas en sincronizaciones anteriores siguen siendo válidas para futuras versiones de upstream.

Cada sincronización debe evaluarse en función de los cambios reales que se incorporan.

## 14. Criterios para considerar completada una sincronización

Una sincronización solo se considera satisfactoria cuando:

- Se han incorporado los commits de upstream previstos.
- Se han conservado las funcionalidades propias del fork.
- Los conflictos se han resuelto y revisado.
- La aplicación compila correctamente, siempre que el entorno lo permita.
- Se han ejecutado las pruebas relevantes disponibles.
- Las limitaciones pendientes están documentadas.
- El historial de Git y el árbol de trabajo se encuentran en un estado conocido y coherente.

Un merge de Git satisfactorio, por sí solo, no constituye una sincronización satisfactoria.

### Restricción sobre commits durante la sincronización

La IA no puede crear commits ni modificar el historial de Git durante el proceso de sincronización con upstream.

- Los commits los realiza exclusivamente el usuario humano.
- La IA puede preparar y resolver cambios, ejecutar comprobaciones y dejar el árbol de trabajo listo para que el usuario revise y confirme los resultados.
- Cuando una fase de sincronización esté lista para confirmarse, la IA debe indicárselo al usuario y explicar qué cambios quedarían incluidos.
- Puede proponer un mensaje de commit, pero nunca ejecutarlo.
- Si necesita que el usuario haga un commit antes de continuar, debe explicar por qué es necesario y esperar a que lo realice.
- No debe ejecutar `git commit`, `git commit --amend` ni ninguna otra operación que cree o reescriba commits.

Esta regla se aplica también a los commits de merge y a cualquier otra operación de integración de cambios upstream.

## 15. Notas específicas de la funcionalidad de carpetas

Archivos de mayor riesgo de conflicto con upstream:

- `ui/SettingsFragment.kt`
- `MainActivity.kt`
- `ui/AppDrawerAdapter.kt`
- `ui/AppDrawerFragment.kt`
- `ui/HomeFragment.kt`
- `res/layout/adapter_app_drawer.xml`
- `res/layout/fragment_app_drawer.xml` y `res/layout-land/fragment_app_drawer.xml`
- `res/layout/fragment_settings.xml`
- `res/navigation/nav_graph.xml`

El resto de la funcionalidad está aislado en `app/src/main/java/app/olauncher/folders/`,
`app/src/main/java/app/olauncher/backup/` y en recursos nuevos. Al sincronizar, revisar
especialmente los enlaces con `AppModel`, `Prefs`, `MainViewModel` y el ciclo de vida de
`MainActivity` (el launcher vuelve a Home en `onStop`).

Estado de referencia tras la sincronización con `800ddb0`: **135 pruebas unitarias**, 0 errores de lint
y 110 avisos.

Estado de referencia anterior (sincronización con `abef86a`, merge `4620c6d`):

- **72 pruebas unitarias** (`testDebugUnitTest`: 0 fallos, 0 errores, 0 omitidas), incluidas las de
  carpetas, backup y las nuevas de upstream (`CalculatorTest`, `DrawerSearchTest`,
  `AppSearchMatcherTest`, `LauncherThemeTest`).
- `assembleDebug` correcto; `assembleRelease` correcto en una validación anterior (no ejecutado en
  esta sync).
- Lint con **31 errores y 112 avisos** tras la sync (antes del merge eran 22 errores y 107 avisos).
  Los **31 errores son idénticos a los de upstream puro `abef86a`** (medido en copia limpia con
  `git archive`: upstream `abef86a` da 31/110). Los 9 errores extra respecto a HEAD previo vienen
  de upstream: 2 `NewApi` de `android:paddingHorizontal/Vertical` en `styles.xml` (`CalculationResult`,
  API 26 con minSdk 24) y 7 `MissingTranslation` de strings de upstream (`lock_layout_description`,
  `all_apps`, `select_an_app`, `cannot_hide_pinned_shortcuts`, `settings`, `private_space_lock`,
  `private_space_unlock`). Los 2 avisos extra respecto a upstream puro son recursos preexistentes
  del fork (`Overdraw` de `adapter_folder_picker_row.xml` y `UnusedResources` de
  `new_app_minimal_todo_lists`). Sin errores de lint en `AppDrawerAdapter.kt`, `AppDrawerFragment.kt`,
  `MainActivity.kt`, `folders/` ni `backup/`.
- Búsqueda recursiva en carpetas y subcarpetas sobre el `filterRows`/`DrawerSearch` de upstream;
  barra visible dentro de carpetas. `appLabelMatches` admite diacríticos y separadores. Auto-launch
  solo tras edición real de query (no refrescos, no `!`, no espacio inicial, no IME componiendo CJK) y
  **nunca abre carpetas automáticamente**. MOD-016 (rechazo de input sin coincidencias) **retirada**.
- Calculadora en búsqueda (#816) integrada con carpetas: las expresiones (`isCalculationInput`)
  muestran `calculationResult` y desactivan auto-launch sin romper el corpus recursivo; Enter copia
  el resultado. Private Space (#790) usa `viewModel.privateSpaceRows` y `matchesPrivateSpaceLabel`,
  solo en la raíz (`!folderController.isInsideFolder`), sin construir cabeceras manuales.
- Teclado automático en carpetas controlado por `FOLDERS_SHOW_KEYBOARD_IN_FOLDERS` (por defecto
  `false`) además de `autoShowKeyboard` (y además respeta la regla de upstream de mostrarlo en
  `onStart` mediante `showKeyboard(shouldAutoShowKeyboard())`).
- Backup/restore manual en JSON que copia todo `SharedPreferences` (`FOLDERS_DATA` incluido) y
  sustituye la configuración al restaurar.
- El selector SAF de backup/restore usa `MainActivity.setKeepScreenOnStop` para que `onStop` no
  devuelva a Home mientras el fragmento espera el resultado; `onStart` lo resetea a `false` junto
  con el chequeo de `launcherRestartTimestamp` de upstream.
- Pinned-shortcuts: Android solo entrega al launcher los fijados por él mismo; no se pueden ocultar
  (toast `cannot_hide_pinned_shortcuts` de upstream) y dentro de carpetas solo se retiran de ella.

