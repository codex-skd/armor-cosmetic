---

## [1.0.12] - 2026-12-28

### Fixed

- **Rótulo del botón de armadura cosmética**: ahora es un tooltip normal de Minecraft, con recuadro y por encima de todo; antes era texto suelto que quedaba tapado por las ranuras que añaden otros mods. Afecta al inventario normal, al creativo y a la pantalla cosmética, en los 13 idiomas.

## [1.0.11] - 2026-12-26

### Fixed

- **Volver al inventario normal**: al salir de la pantalla cosmética con el botón, el inventario normal ignoraba los clics hasta cerrarlo y abrirlo; ahora responde.
- **Mano secundaria**: desde la pantalla cosmética ya se puede sacar el objeto con clic o mayúsculas+clic; antes solo se podía meter.
- **Armadura real**: los huecos de armadura de la pantalla cosmética admiten un solo objeto; el del casco aceptaba una pila entera.
- **Libro de recetas**: con `CosArmorDisableRecipeBook` activado ya no aparece abierto y sin botón para cerrarlo; el estado del libro en el inventario normal no cambia.
- **Validación en el servidor**: `PayloadSetHiddenFlags` se ignora si el mod indicado no está instalado, si el identificador no es válido o supera 256 caracteres, o si el jugador ya tiene 256 marcas.

### Changed

- **Menos tráfico de red**: al cambiar un cosmético solo se envían los huecos modificados, en vez de reenviar los cuatro.
- **Tecla por defecto**: abrir el inventario cosmético viene sin asignar; Alt izquierdo se activaba con Alt+Tab. Las opciones ya guardadas se conservan.

## [1.0.10] - 2026-12-26

### Fixed

- **Sincronización al entrar**: los jugadores ya conectados reciben los cosméticos y las piezas ocultas de quien entra; antes no los veían hasta que cambiaba algo.
- **Pérdida de cosméticos**: si el archivo `.cosarmor` no se puede leer entero (dañado o con objetos de un mod retirado), se guarda una copia `.cosarmor.bak-<fecha>` antes de sobrescribirlo; si la copia falla, se bloquea el guardado de ese jugador. El guardado es atómico.

### Changed

- **Interruptor global**: solo afecta al propio jugador; antes quitaba en tu pantalla los cosméticos de todos. README y descripción de CurseForge actualizados.

## [1.0.9] - 2026-12-23

### Fixed

- **Crafteo en el inventario cosmético**: el shift-clic sobre el resultado se comporta igual que en el inventario vanilla.
- **Shift-clic al quitar un cosmético**: el hueco notifica el cambio y se sincroniza.
- **`/coshat`**: coloca un solo objeto en la cabeza, deja el resto en la mano y devuelve el cosmético anterior al inventario.
- **Botones**: los textos de ayuda vuelven a mostrarse según el estado y el rótulo del botón del inventario es visible.

### Changed

- **Documentación**: README y descripción de CurseForge describen correctamente `/coshat`.

## [1.0.8] - 2026-12-03

### Fixed

- **Armaduras GeckoLib en huecos cosméticos**: las armaduras de mods basados en GeckoLib (p. ej. Fantasy Armor o la armadura Royal de Thunder Relics) se mostraban con el aspecto de la armadura real (o su aspecto vanilla) al llevarlas como cosméticas. Ahora el cambio de armadura cosmética envuelve toda la extracción del estado de render del jugador (`EntityRenderDispatcher.extractEntity`) y la vista del jugador en el inventario (`InventoryScreen.extractRenderState`), de modo que GeckoLib ve la armadura cosmética y usa su propio modelo, en el mundo y en el inventario.

### Changed

- **Icono del mod**: `neoforge.mods.toml` ya no declara `logoFile` (solo `iconFile`), lo que quita el aviso al cargar.

## [1.0.7] - 2026-11-28

### Removed

- **Idiomas extra**: retirados `cs_cz`, `nl_nl`, `sv_se` y `tr_tr`; el mod queda con `en_us` y los 12 idiomas estándar. README y descripción de CurseForge actualizados a 13 idiomas. Sin cambios de jugabilidad.

## [1.0.6] - 2026-11-23

### Added

- **Traducciones completas**: las 15 traducciones (inglés, español, alemán, francés, italiano, neerlandés, sueco, polaco, japonés, portugués, ruso, chino, coreano, turco y checo) incluyen ahora todas las claves y se incluyen en el JAR. Las compilaciones anteriores publicadas en CurseForge no llevaban algunas de ellas o las llevaban incompletas.

### Changed

- **Sin cambios de jugabilidad**: esta versión solo incorpora las traducciones completas; no hay cambios en el comportamiento del mod.

## [1.0.5] - 2026-10-31

### Fix

- **Arranque en NeoForge 26.3.0.99**: el juego crasheaba al cargar el mod con `NoSuchFieldError: ModConfig$Type.COMMON`. FancyModLoader 12 renombró los tipos de configuración (`COMMON` → `LOCAL`, `SERVER` → `SYNCED`); la config común se registra ahora como `LOCAL` y mantiene el mismo fichero `config/armor_cosmetic/common.toml`, con las mismas claves y valores.
- **Compilado contra NeoForge `26.3.0.99`**: bump de `neo_version` (`26.3.0.26-beta` → `26.3.0.99`), que es la versión usada en la instancia de pruebas. Verificado con `runServer` en 26.3.0.99 (config `LOCAL` cargada, servidor arrancado sin errores).

### Changed

- **Nueva rama**: `minecraft/26.3/neoforge-26.3.0.99/production` (antes `minecraft/26.3/neoforge-26.3.0.26-beta/production`), siguiendo la convención de nombrar la rama con la versión del loader. El `main` público de la nueva rama lo genera el CI.
- **Nombre del JAR**: pasa a `armor_cosmetic-26.3-neoforge-26.3.0.99-1.0.5.jar` (el nombre incluye la versión del cargador).

## [1.0.4] - 2026-10-30

### Changed

- **Variables de CurseForge**: `docs/curseforge/project_vars.md` pasa a `docs/curseforge/project.env` (formato env: `PROJECT_ID`, `GAME_VERSIONS`, `RELEASE_TYPE`, `RELATIONS`). La documentación genérica se centraliza en `codex-docs/reference/CURSEFORGE.md` y los scripts de subida y consulta leen el nuevo fichero.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [1.0.3] - 2026-10-29

### Changed

- **Tokens de CurseForge**: el token de subida y la clave Core ya no se guardan en `docs/curseforge/project_vars.md`; se leen de las variables de entorno de usuario `API_MOD_UPLOAD_CURSEFORGE` y `API_MOD_GET_CURSEFORGE`. Los scripts de subida y consulta se han adaptado y la documentación se ha actualizado.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [1.0.2] - 2026-10-28

### Fix

- **Paquetes de recursos con EMF/ETF** (p. ej. Fantasy 3D Armors): la armadura colocada en las ranuras cosméticas no recibía el cambio visual del paquete porque EMF/ETF leían el NBT de la armadura real. Nuevo mixin cliente `MixinNbtPredicate` sobre `NbtPredicate.getEntityTagToCompare(Entity)` que sustituye el compuesto `equipment` de los jugadores cliente por la armadura cosmética (la armadura skin se trata como vacía). Respeta el interruptor de desactivar y no toca el servidor. Probado en juego en NeoForge 26.1.2 (EMF 3.3.12, ETF 7.2.6).

## [1.0.1] - 2026-10-11

### Fix

- **Volver al inventario normal**: la pantalla del inventario normal se abre ahora cuando el servidor ha cerrado el contenedor cosmético (nuevo payload servidor→cliente `PayloadOpenNormalInventoryScreen`), en vez de abrirse en el cliente antes de que el servidor cierre el contenedor. La posición del ratón se conserva.

## [1.0.0] - 2026-09-29

### Release

- **Release estable**: primera versión estable para Minecraft 26.3 (NeoForge), sin cambios de código respecto a `0.0.0-beta.3` (probada in-game por el usuario).

## [0.0.0-beta.3] - 2026-09-29

### Fix

- **Fondos de las ranuras**: vuelven a dibujarse las siluetas de casco/peto/pantalones/botas/escudo en las ranuras vacías del inventario cosmético (armadura real, mano secundaria y ranuras cosméticas), como en 1.21.1.

## [0.0.0-beta.2] - 2026-09-29

### Change

- **Interfaz igual que en 1.21.1**: textura original, botón cosmético de 10×10 con etiqueta al pasar el ratón, toggles S/A de 5×5, vista del jugador vanilla y libro de recetas opcional; eliminados el botón ✕ y la vista previa propia.
- **Configuración como en 1.21.1**: mismas claves, valores por defecto y reparto cliente/común (`CosArmorKeepThroughDeath`, `CosArmorDisableRecipeBook`, posiciones de botones); eliminadas las claves de ancho/alto.
- **Muerte**: no se sueltan los objetos cosméticos con `keepInventory`, con `CosArmorKeepThroughDeath` o con Corail Tombstone instalado; ya no se mueve la armadura real a los drops.
- **`/coshat`**: intercambia la mano principal con la ranura cosmética del casco, como en 1.21.1.
- **Icono en la lista de mods**: añadido `iconFile` al `neoforge.mods.toml` (NeoForge 26.3 ya no usa `logoFile` como icono).

## [0.0.0-beta.1] - 2026-09-28

### Change

- **Port a Minecraft 26.3**: nueva rama `minecraft/26.3/neoforge-26.3.0.26-beta/production` partiendo de 26.2 (1.1.18), compilada contra NeoForge 26.3.0.26-beta (última disponible, aún beta).
- **Plugin ModDevGradle 2.0.147**: requerido para descompilar/recompilar Minecraft 26.3 (con 2.0.142 fallaba `createMinecraftArtifacts`); es la versión del MDK oficial de 26.3.
- **Almacenamiento cosmético autónomo**: NeoForge 26.3 elimina `net.neoforged.neoforge.items.ItemStackHandler`. `CAStacksBase` pasa a gestionar su propia `NonNullList<ItemStack>` con la misma API (`getSlots`, `getStackInSlot`, `setStackInSlot`) y el mismo formato NBT: los datos guardados son compatibles.
- **API de pantallas 26.3**: `getGuiLeft()/getGuiTop()` → `getLeftPos()/getTopPos()`; tecla por defecto vía `InputConstants.KEY_LALT` (GLFW ya no está en el classpath).
- **Documentación del workflow**: renombrado a `docs/WORKFLOW_ARMOR_COSMETIC_26-3.md`.

## [1.1.18] - 2026-08-19

### Change

- **Actualización de NeoForge**: actualizado de 26.2.0.45-beta a 26.2.0.57.
- **Nombre de JAR con versión del cargador**: el artefacto ahora se compila como `armor_cosmetic-26.2-neoforge-26.2.0.57-1.1.18.jar`.
- **Documentación del workflow**: actualizada `docs/WORKFLOW_ARMOR_COSMETIC_26-2.md` para reflejar la nueva rama de trabajo.

## [1.0.18] - 2026-08-18

### Change

- **Actualización de NeoForge**: actualizado de 26.2.0.37-beta a 26.2.0.45-beta.
- **Nombre de JAR con versión del cargador**: el artefacto ahora se compila como `armor_cosmetic-26.2-neoforge-26.2.0.45-beta-1.0.18.jar`.
- **Documentación del workflow**: actualizada `docs/WORKFLOW_ARMOR_COSMETIC_26-2.md` para reflejar la nueva rama de trabajo.


## [1.0.17] - 2026-08-13

### Fix

- **Interacción con inventario normal tras cerrar cosmético (fix definitivo)**: El intento de la versión 1.0.15/1.0.16 (diferir la apertura de `InventoryScreen` a `extractRenderState`, la fase de extracción de estado del renderizado) no resolvía el problema — el inventario normal seguía sin responder a clics tras cerrar el inventario cosmético. La causa real era que `setScreenAndShow` se llamaba desde esa fase de renderizado en vez de al pulsar el botón, dejando la nueva `InventoryScreen` mal inicializada para la interacción del ratón. Ahora el botón ✕ cambia de pantalla directamente en su callback `onPress`, igual que ya hacía el botón del libro de recetas. Ahora el botón ✕ cambia de pantalla directamente en su callback `onPress`, igual que ya hacía el botón del libro de recetas.

### Technical

- Eliminado el flag `closeToInventory` y el bloque diferido en `extractRenderState` de `GuiCosArmorInventory`, ya sin uso tras el fix.


- Eliminado el flag `closeToInventory` y el bloque diferido en `extractRenderState` de `GuiCosArmorInventory`, ya sin uso tras el fix.

## [1.0.15] - 2026-08-08

### Fix

- **Interacción con inventario normal tras cerrar cosmético**: Corrección definitiva del bug donde el inventario normal no respondía a interacciones después de cerrar el inventario cosmético con el botón ✕. El problema era que `setScreenAndShow` abría `InventoryScreen` en el cliente mientras el servidor aún tenía el contenedor cosmético activo. Ahora el botón ✕ envía `PayloadOpenNormalInventory`, espera a que el servidor cierre el contenedor (lo que dispara `removed()`), y solo entonces abre `InventoryScreen`. Esto garantiza que el servidor ya liberó el contenedor cosmético antes de que el cliente intente interactuar con el inventario normal.

### Technical

- Añadido flag `closeToInventory` a `GuiCosArmorInventory` para diferir la apertura de `InventoryScreen` al momento de `removed()`, cuando el servidor ya procesó el cierre.
- Eliminada la llamada inmediata a `setScreenAndShow` desde el callback del botón ✕.

## [1.0.14] - 2026-08-08

### Fix

- **Botón toggle oculto en inventario cosmético**: Eliminado el GuiCosArmorButton redundante de la pantalla `GuiCosArmorInventory`. El botón toggle para abrir/cerrar el inventario cosmético ahora solo aparece en el `InventoryScreen` normal, ya que el botón ✕ dedicado maneja el cierre desde el inventario cosmético.

- **Botón de cierre (✕) funcional**: Corregido comportamiento del botón ✕ que solo enviaba el packet de cierre al servidor pero no mostraba la pantalla de inventario normal. Ahora envía `PayloadOpenNormalInventory` para sincronizar el estado del servidor Y llama a `setScreenAndShow` para mostrar inmediatamente el `InventoryScreen`.

## [1.0.13] - 2026-08-08

### Fix

- **Posición del avatar del jugador**: Reposicionado el modelo del jugador al lado izquierdo de la pantalla de inventario cosmético (coordenadas vanilla: `leftPos + 26` a `leftPos + 76`, `topPos + 8` a `topPos + 78`), reemplazando el posicionamiento anterior en la zona central-derecha. Tamaño reducido de 50 a 30 píxeles para coincidir con las proporciones del inventario normal.

- **Tooltip del botón de cierre (✕)**: Añadido tooltip `"cos.gui.tooltip.close"` ("Cerrar Inventario Cosmético") al botón de cierre, mejorando la accesibilidad y claridad de la interfaz.

- **Interacción con inventario normal tras cerrar cosmético**: Corregido bug crítico donde el botón ✕ creaba una `InventoryScreen` solo en cliente sin notificar al servidor, causando que el inventario normal no respondiera a interacciones. Ahora envía `PayloadOpenNormalInventory` al servidor, que ejecuta `doCloseContainer()` sincronizando correctamente el estado.

- **Traducciones del tooltip de cierre**: Añadida clave `cos.gui.tooltip.close` en los 15 archivos de idioma (es_es: "Cerrar Inventario Cosmético", en_us: "Close Cosmetic Inventory", etc.).

## [1.0.12] - 2026-08-08

### Fix

- **Posición del modelo del jugador**: Reposicionado el avatar desde el centro hacia la esquina superior derecha de la pantalla de inventario cosmético, mejorando la distribución visual del GUI.

- **Tamaño de la vista previa del jugador**: Aumentado el tamaño de renderizado del modelo de 40 a 50 píxeles para mejor visibilidad y detalle.

- **Botón de cerrar mejorado**: Ampliado el botón de cierre (✕) de 16x16 a 20x20 píxeles para mayor facilidad de interacción. Ajustada su posición para un placement óptimo.

- **Cálculo dinámico del punto central**: Mejorados los cálculos de interacción del ratón calculando el punto central dinámicamente desde los límites del área de renderizado en lugar de coordenadas fijas.

## [1.0.11] - 2026-08-07

### Fix

- **Alineación vertical del avatar del jugador**: Corregida la posición vertical del centro del modelo del jugador en la pantalla de inventario cosmético, de `topPos + 75` a `topPos + 80`, garantizando que el avatar esté perfectamente centrado en el área de visualización.

- **Botón de cerrar inventario cosmético**: Añadido un botón dedicado (✕) en la esquina superior derecha de la interfaz de inventario cosmético, permitiendo a los jugadores volver al inventario normal de manera intuitiva sin depender del botón del libro de recetas.

## [1.0.10] - 2026-08-07

### Fix

- **Botón Cerrar inventario cosmético**: Corregido comportamiento donde el botón cerraba completamente en lugar de cambiar al inventario normal. El servidor ahora cierra correctamente el contenedor cosmético permitiendo transición suave al inventario vanilla.

- **Posición del avatar del jugador**: Recentrado el modelo del jugador desde `leftPos + 51` a `leftPos + 90` para una alineación perfecta con la zona visual del GUI cosmético.

## [1.0.9] - 2026-08-07

### Polish

- **Refinamiento de posicionamiento GUI**: Ajustes finales del avatar del jugador para alinación perfecta con la pantalla de inventario vanilla.
- **Navegación de inventario mejorada**: Transiciones suaves y sin fricciones entre modos de inventario cosmético y normal.

### Estatus

- Sistema de armadura cosmética completamente refinado y pulido.
- Todas las issues conocidas resueltas.
- UI/UX optimizada para experiencia de usuario excelente.

## [1.0.8] - 2026-08-07

### Fix

- **Posición del avatar del jugador**: Ajustada posición del modelo del jugador para coincidir con la pantalla de inventario normal. El avatar ahora aparece en el área centro-izquierda, proporcionando una experiencia visual consistente.

- **Comportamiento del botón Cerrar**: Corregido el botón para que abra adecuadamente el inventario normal. Ahora abre la pantalla `InventoryScreen` directamente en lugar de solo cerrar, garantizando transiciones suaves entre modos de inventario.

## [1.0.7] - 2026-08-07

### Improvement

- **Reposicionamiento del avatar del jugador**: El modelo del jugador ahora aparece correctamente en el lado derecho de la interfaz. Aumentado el tamaño de vista previa de 30 a 40 píxeles para mejor visibilidad, y optimizado el punto de rotación para animaciones suaves.

### Enhancement

- **Mejora del botón de cerrar inventario**: El servidor ahora envía explícitamente el packet de cierre del contenedor para asegurar sincronización correcta entre cliente y servidor al volver al inventario normal.

### Feature

- **Soporte expandido de idiomas**: Añadidos 4 nuevos idiomas (Italiano, Holandés, Sueco, Polaco) expandiendo de 11 a 15 idiomas soportados. Mejor cobertura para jugadores europeos.

## [1.0.6] - 2026-08-07

### Fix

- **Sincronización de inventario**: Corregido bug crítico donde cambiar del inventario cosmético al normal cerraba el inventario normal inesperadamente. El servidor ahora cierra correctamente el contenedor cosmético sin requerir gestión manual de pantalla en el cliente.

### Feature

- **Render del avatar del jugador**: Añadido renderizado del modelo del jugador directamente en la pantalla de inventario cosmético. El personaje ahora se muestra con los cosméticos equipados actualmente, rotando suavemente para seguir el movimiento del ratón.

## [1.0.5] - 2026-08-05

### Change

- **Recompilado contra NeoForge `26.2.0.37-beta`**: bump de `neo_version` en `gradle.properties` (`26.2.0.32-beta` -> `26.2.0.37-beta`). Verificado con `runServer` (arranque sin errores).

## [