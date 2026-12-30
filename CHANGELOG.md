# Armor Cosmetic - Changelog

## [1.1.15] - 2026-12-30

### Fixed

- **Dragon Survival**: en forma de dragón, las piezas ocultas con el punto de cada hueco ya no se dibujan y la armadura cosmética se ve sobre el dragón; antes se mostraba siempre la armadura real. El punto global se respeta. Integración opcional: sin Dragon Survival no cambia nada. Límites: la vista previa de la mesa de herrería sigue mostrando la armadura real, y una mochila de Sophisticated Backpacks en el hueco del pecho se sigue viendo.

## [1.1.14] - 2026-12-27

### Fixed

- **Rótulo del botón de armadura cosmética**: ahora es un tooltip normal de Minecraft, con recuadro y por encima de todo; antes era texto suelto que quedaba tapado por las ranuras que añaden otros mods. Afecta al inventario normal, al creativo y a la pantalla cosmética, en los 13 idiomas.

## [1.1.13] - 2026-12-26

### Fixed

- **Volver al inventario normal**: al salir de la pantalla cosmética con el botón, el inventario normal ignoraba los clics hasta cerrarlo y abrirlo; ahora responde.
- **Mano secundaria**: desde la pantalla cosmética ya se puede sacar el objeto con clic o mayúsculas+clic; antes solo se podía meter.
- **Armadura real**: los huecos de armadura de la pantalla cosmética admiten un solo objeto; el del casco aceptaba una pila entera.
- **Libro de recetas**: con `CosArmorDisableRecipeBook` activado ya no aparece abierto y sin botón para cerrarlo; el estado del libro en el inventario normal no cambia.
- **Validación en el servidor**: `PayloadSetHiddenFlags` se ignora si el mod indicado no está instalado, si el identificador no es válido o supera 256 caracteres, o si el jugador ya tiene 256 marcas.

### Changed

- **Menos tráfico de red**: al cambiar un cosmético solo se envían los huecos modificados, en vez de reenviar los cuatro.
- **Tecla por defecto**: abrir el inventario cosmético viene sin asignar; Alt izquierdo se activaba con Alt+Tab. Las opciones ya guardadas se conservan.

## [1.1.12] - 2026-12-26

### Added

- **Diagnóstico de la armadura**: opción de cliente `CosArmorDebugLog`, apagada por defecto, que escribe en el log (`[Armor debug]`) el recorrido de la armadura del propio jugador: clic en los puntos, respuesta del servidor, estado del cliente y piezas que llegan al dibujado. Solo escribe cuando algo cambia y no modifica el renderizado. Traducida a los 13 idiomas.

## [1.1.11] - 2026-12-24

### Fixed

- **Sincronización al entrar**: los jugadores ya conectados reciben los cosméticos y las piezas ocultas de quien entra; antes no los veían hasta que cambiaba algo.
- **Pérdida de cosméticos**: si el archivo `.cosarmor` no se puede leer entero (dañado o con objetos de un mod retirado), se guarda una copia `.cosarmor.bak-<fecha>` antes de sobrescribirlo; si la copia falla, se bloquea el guardado de ese jugador. El guardado es atómico.

### Changed

- **Interruptor global**: solo afecta al propio jugador; antes quitaba en tu pantalla los cosméticos de todos. README y descripción de CurseForge actualizados.

## [1.1.10] - 2026-12-22

### Fixed

- **Crafteo en el inventario cosmético**: el shift-clic sobre el resultado consume los ingredientes como en vanilla; antes no se llamaba a `onTake` y se duplicaban materiales.
- **Shift-clic al quitar un cosmético**: el hueco notifica el cambio y se sincroniza.
- **`/coshat`**: coloca un solo objeto en la cabeza, deja el resto en la mano y devuelve el cosmético anterior al inventario.
- **Botones**: los textos de ayuda vuelven a mostrarse según el estado y el rótulo del botón del inventario es visible.

### Changed

- **Documentación**: README y descripción de CurseForge describen correctamente `/coshat`.

## [1.1.9] - 2026-12-03

### Changed

- **Icono del mod**: `neoforge.mods.toml` usa `iconFile` en lugar de la propiedad obsoleta `logoFile` (quita el aviso al cargar).

## [1.1.8] - 2026-11-30

### Fixed

- **Armaduras GeckoLib en huecos cosméticos**: las armaduras de mods basados en GeckoLib (p. ej. la armadura Royal de Thunder Relics) se mostraban con su aspecto vanilla (netherita) al llevarlas como cosméticas sobre otra armadura o sin armadura. Ahora el cambio de armadura cosmética envuelve toda la extracción del estado de render del jugador (`EntityRenderDispatcher.extractEntity`) y la vista del jugador en el inventario (`InventoryScreen.extractRenderState`), de modo que GeckoLib ve la armadura cosmética y usa su propio modelo, tanto en el mundo como en el inventario.

## [1.1.7] - 2026-11-28

### Removed

- **Idiomas extra**: retirados `cs_cz`, `nl_nl`, `sv_se` y `tr_tr`; el mod queda con `en_us` y los 12 idiomas estándar. README y descripción de CurseForge actualizados a 13 idiomas. Sin cambios de jugabilidad.

## [1.1.6] - 2026-11-23

### Added

- **Traducciones completas**: las 15 traducciones (inglés, español, alemán, francés, italiano, neerlandés, sueco, polaco, japonés, portugués, ruso, chino, coreano, turco y checo) incluyen ahora todas las claves y se incluyen en el JAR. Las compilaciones anteriores publicadas en CurseForge no llevaban algunas de ellas o las llevaban incompletas.

### Changed

- **Sin cambios de jugabilidad**: esta versión solo incorpora las traducciones completas; no hay cambios en el comportamiento del mod.

## [1.1.5] - 2026-10-30

### Changed

- **Variables de CurseForge**: `docs/curseforge/project_vars.md` pasa a `docs/curseforge/project.env` (formato env: `PROJECT_ID`, `GAME_VERSIONS`, `RELEASE_TYPE`, `RELATIONS`). La documentación genérica se centraliza en `codex-docs/reference/CURSEFORGE.md` y los scripts de subida y consulta leen el nuevo fichero.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [1.1.4] - 2026-10-29

### Changed

- **Tokens de CurseForge**: el token de subida y la clave Core ya no se guardan en `docs/curseforge/project_vars.md`; se leen de las variables de entorno de usuario `API_MOD_UPLOAD_CURSEFORGE` y `API_MOD_GET_CURSEFORGE`. Los scripts de subida y consulta se han adaptado y la documentación se ha actualizado.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [1.1.3] - 2026-10-28

### Fix

- **Paquetes de recursos con EMF/ETF**: versión estable de `1.1.3-beta.1`, probada en juego con EMF, ETF y Fantasy 3D Armors (ver entrada de la beta).
- **Nombre del JAR**: `archivesName` incluye ahora `${neo_version}` (`armor_cosmetic-26.1.2-neoforge-26.1.2.78-1.1.3.jar`), igual que el resto de variantes NeoForge.

## [1.1.3-beta.1] - 2026-10-27

### Fix

- **Paquetes de recursos con EMF/ETF** (p. ej. Fantasy 3D Armors): la armadura colocada en las ranuras cosméticas no recibía el cambio visual del paquete porque EMF/ETF leían el NBT de la armadura real. Nuevo mixin cliente `MixinNbtPredicate` sobre `NbtPredicate.getEntityTagToCompare(Entity)` que sustituye el compuesto `equipment` de los jugadores cliente por la armadura cosmética (la armadura skin se trata como vacía). Respeta el interruptor de desactivar y no toca el servidor.
- Versión **beta**: no probada a fondo en juego.

## [1.1.2] - 2026-10-11

### Fix

- **Volver al inventario normal**: la pantalla del inventario normal se abre ahora cuando el servidor ha cerrado el contenedor cosmético (nuevo payload servidor→cliente `PayloadOpenNormalInventoryScreen`), en vez de abrirse en el cliente antes de que el servidor cierre el contenedor. La posición del ratón se conserva.

## [1.1.1] - 2026-09-29

### Fix

- **Fondos de las ranuras**: vuelven a dibujarse las siluetas de casco/peto/pantalones/botas/escudo en las ranuras vacías del inventario cosmético (armadura real, mano secundaria y ranuras cosméticas), como en 1.21.1.

## [1.1.0] - 2026-09-29

### Change

- **Interfaz igual que en 1.21.1**: textura original, botón cosmético de 10×10 con etiqueta al pasar el ratón, toggles S/A de 5×5, vista del jugador vanilla y libro de recetas opcional; eliminados el botón ✕ y la vista previa propia.
- **Configuración como en 1.21.1**: mismas claves, valores por defecto y reparto cliente/común (`CosArmorKeepThroughDeath`, `CosArmorDisableRecipeBook`, posiciones de botones); eliminadas las claves de ancho/alto.
- **Muerte**: no se sueltan los objetos cosméticos con `keepInventory`, con `CosArmorKeepThroughDeath` o con Corail Tombstone instalado; ya no se mueve la armadura real a los drops.
- **`/coshat`**: intercambia la mano principal con la ranura cosmética del casco, como en 1.21.1.

## [1.0.23] - 2026-08-04

### Arreglos
- **Datos de armadura cosmética no se guardaban al desconectarse/parar el servidor** (`IllegalStateException: Can't access registry ResourceKey[minecraft:root / minecraft:enchantment]`): `CAStacksBase.serializeNBT`/`deserializeNBT` codificaba/decodificaba el `ItemStack` con el codec `NbtOps.INSTANCE` puro en vez de usar el `HolderLookup.Provider` recibido, así que los datos del ítem que dependen de registries (p. ej. encantamientos) no se podían resolver y el guardado fallaba silenciosamente. Ahora usa `provider.createSerializationContext(NbtOps.INSTANCE)`.

## [1.0.22] - 2026-07-29

### Cambios
- **Valores por defecto de configuración**: ancho/alto del botón cosmético normal ahora `20x20` (antes `10x10`) y botón del inventario creativo visible por defecto (`CosArmorCreativeGuiButton_Hidden=false`), alineados con las estadísticas fijas de referencia.
- **Auditoría de proyecto**: eliminado `TEMPLATE_LICENSE.txt`, movidos templates a `src/main/resources/templates/`, añadido `temp/` al `.gitignore`.
- **WORKFLOW actualizado**: renombrado a `WORKFLOW_ARMOR_COSMETIC_26-1-2.md` siguiendo el formato del genérico v1.0.0.
- **Logo**: renombrado a `armor_cosmetic.png` según convención `<mod_id>.png`.
- **build.gradle**: actualizada ruta de templates a `src/main/resources/templates/`.

### Arreglos
- **Traducción es_es corrupta**: corregida codificación de caracteres especiales (`Ã³`→`ó`, `Ã©`→`é`) en `es_es.json`, que afectaba a la pantalla de configuración en español.

## [1.0.21] - 2026-07-16

### Arreglos
- Reintento de subida a CurseForge con changelog en markdown correctamente formateado.

## [1.0.20] - 2026-07-16

### Arreglos
- **Armadura real perdida al morir con Tombstone**: ahora la armadura real se añade a `LivingDropsEvent` junto a la cosmética. Tombstone captura ambas en la tumba.
- Al morir, la armadura real se vacía del jugador y se mete en `event.getDrops()`, garantizando que Tombstone la capture.

## [1.0.19] - 2026-07-14

### Cambios
- Reestructurada rama `main` (solo commit inicial) → desarrollo en `minecraft/<mc-version>/neoforge-<neo-version>/production`.
- Formato de tags actualizado a `<mc-version>-neoforge-<version>` (ej: `26.1.2-neoforge-1.0.18`).
- JAR renombrado a `<mod_id>-<minecraft_version>-<framework>-<mod_version>.jar`.
- WORKFLOW.md actualizado con ramas, convención de JAR y política de idiomas.

## [1.0.18] - 2026-07-11

### Arreglos
- Los toggles individuales (S/A) ahora ocultan la **armadura real** en lugar de la cosmética.
  - Toggle ON (verde/S) = oculta la armadura real → se ve la piel (o cosmética si equipada).
  - Toggle OFF (gris/A) = comportamiento normal (armadura real visible, cosmética encima).
  - Ahora puedes llevar armadura funcional puesta mientras muestras solo tu skin o armadura cosmética.

## [1.0.17] - 2026-07-10

### Arreglos
- Actualizados los 11 archivos de idioma: el botón "Back to Normal" ahora pone "Close" / "Cerrar".
- Tooltip actualizado: "Close Cosmetic Inventory" / "Cerrar inventario cosmético".

## [1.0.16] - 2026-07-10

### Arreglos
- Añadido `META-INF/mods.toml` junto a `neoforge.mods.toml` para que CurseForge detecte el mod como NeoForge.
- Corregido `pack.mcmeta` (tenía una variable de template sin expandir).
- Actualizadas las traducciones al inglés y español del botón/tooltip.

## [1.0.15] - 2026-07-10

### Arreglos
- **Bloqueo del inventario**: al cerrar el inventario cosmético ahora vuelve correctamente al control normal del inventario.
- **Armadura real perdida al morir**: corregido. La armadura real ahora se suelta correctamente en lugar de desaparecer.
- **Compatibilidad con Corail Tombstone**: los objetos cosméticos ahora son capturados por la tumba al morir.
- **Crash (NullPointerException) al morir**: el contenedor se cierra correctamente mediante `doCloseContainer()`.

## [1.0.11] - 2026-07-09

### Cambios
- Eliminada la opción de configuración `keepThroughDeath`. La armadura cosmética siempre se suelta al morir.

## [1.0.10] - 2026-07-09

### Changed
- Split config into COMMON + CLIENT sides for proper server death handling.

## [1.0.9] - 2026-07-08

### Changed
- Updated chestplate icon.

## [1.0.8] - 2026-07-08

### Added
- Tooltips on all buttons.
- Full translations in 11 languages (en, es, de, fr, ja, pt, ru, zh, ko, tr, cs).

## [1.0.7] - 2026-07-08

### Changed
- Chestplate icon that scales to button size.

## [1.0.6] - 2026-07-08

### Changed
- Icon scales to fit button size.
- Default button size 16x16 to fit icon.

## [1.0.1] - 2026-07-06

### Changed
- Updated default config values for better out-of-box experience
- Toggle button hidden by default, creative button hidden by default
- Recipe book and /coshat command disabled by default
- Skin armor toggle buttons repositioned and resized
- Cosmetic armor button now 10x10 (compact, like original mod)
- Removed unused icon size configuration options
- Buttons render text labels only (no sprites/icons)

## [1.0.0] - 2026-07-06

### First Stable Release
- Initial release of ArmorCosmetic for NeoForge 26.1.2.76 (Minecraft 26.1.2)
- Replica of CosmeticArmorReworked by zlainsama, ported by Stalking Dragons

### Features
- Dual armor system: wear one set for stats, another for display
- Cosmetic armor inventory GUI with 2x2 crafting grid
- Global toggle button to enable/disable cosmetic armor rendering (useful for PvP)
- Per-slot skin armor toggle buttons with configurable position and size
- Cosmetic armor data persists across sessions (per-player NBT files)
- Death drop handling for cosmetic armor (configurable)
- Hidden flags API for addon mods
- Commands: /clearcosarmor, /coshat
- Full translations in 11 languages (en, es, de, fr, ja, pt, ru, zh, ko, tr, cs)
- Fully configurable GUI button positions, sizes, and visibility
- Equipment type filtering per cosmetic armor slot
- Client-server sync for multiplayer compatibility

### Known Issues
- Player model not displayed in cosmetic inventory screen
- Item tooltip may show incorrect armor stats while in cosmetic view
- Recipe book may remain open when switching to cosmetic inventory

### Credits
- Original mod: CosmeticArmorReworked by zlainsama, dmillerw
- Ported to NeoForge 26.1.2.76 by Stalking Dragons
- Inspired by baubles (azanor)
