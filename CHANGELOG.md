# Armor Cosmetic - Changelog

## [1.0.10] - 2026-12-28

### Fixed

- **Rótulo del botón de armadura cosmética**: ahora es un tooltip normal de Minecraft, con recuadro y por encima de todo; antes era texto suelto que quedaba tapado por las ranuras que añaden otros mods. Afecta al inventario normal, al creativo y a la pantalla cosmética, en los 13 idiomas.

## [1.0.9] - 2026-12-27

### Fixed

- **Volver al inventario normal**: al salir de la pantalla cosmética con el botón, el inventario normal ignoraba los clics hasta cerrarlo y abrirlo; ahora responde.
- **Mano secundaria**: desde la pantalla cosmética ya se puede sacar el objeto con clic o mayúsculas+clic; antes solo se podía meter.
- **Armadura real**: los huecos de armadura de la pantalla cosmética admiten un solo objeto; el del casco aceptaba una pila entera.
- **Libro de recetas**: con `CosArmorDisableRecipeBook` activado ya no aparece abierto y sin botón para cerrarlo; el estado del libro en el inventario normal no cambia.
- **Validación en el servidor**: `PayloadSetHiddenFlags` se ignora si el mod indicado no está instalado, si el identificador no es válido o supera 256 caracteres, o si el jugador ya tiene 256 marcas.

### Changed

- **Menos tráfico de red**: al cambiar un cosmético solo se envían los huecos modificados, en vez de reenviar los cuatro.
- **Tecla por defecto**: abrir el inventario cosmético viene sin asignar; Alt izquierdo se activaba con Alt+Tab. Las opciones ya guardadas se conservan.

## [1.0.8] - 2026-12-26

### Fixed

- **Sincronización al entrar**: los jugadores ya conectados reciben los cosméticos y las piezas ocultas de quien entra; antes no los veían hasta que cambiaba algo.
- **Pérdida de cosméticos**: si el archivo `.cosarmor` no se puede leer entero (dañado o con objetos de un mod retirado), se guarda una copia `.cosarmor.bak-<fecha>` antes de sobrescribirlo; si la copia falla, se bloquea el guardado de ese jugador. El guardado es atómico.
- **Crafteo en el inventario cosmético**: el shift-clic sobre el resultado se comporta igual que en el inventario vanilla.
- **Shift-clic al quitar un cosmético**: el hueco notifica el cambio y se sincroniza.
- **`/coshat`**: coloca un solo objeto en la cabeza, deja el resto en la mano y devuelve el cosmético anterior al inventario.
- **Botones**: los textos de ayuda vuelven a mostrarse según el estado y el rótulo del botón del inventario es visible.

### Changed

- **Interruptor global**: solo afecta al propio jugador; antes quitaba en tu pantalla los cosméticos de todos.
- **Documentación**: README y descripción de CurseForge describen correctamente `/coshat` y el interruptor global.

## [1.0.7] - 2026-12-03

### Fixed

- **Armaduras GeckoLib en huecos cosméticos**: las armaduras de mods basados en GeckoLib (p. ej. Fantasy Armor o la armadura Royal de Thunder Relics) se mostraban con el aspecto de la armadura real (o su aspecto vanilla) al llevarlas como cosméticas. Ahora el cambio de armadura cosmética envuelve toda la extracción del estado de render del jugador (`EntityRenderDispatcher.extractEntity`) y la vista del jugador en el inventario (`InventoryScreen.extractRenderState`), de modo que GeckoLib ve la armadura cosmética y usa su propio modelo, en el mundo y en el inventario.

## [1.0.6] - 2026-11-28

### Removed

- **Idiomas extra**: retirados `cs_cz`, `nl_nl`, `sv_se` y `tr_tr`; el mod queda con `en_us` y los 12 idiomas estándar. README y descripción de CurseForge actualizados a 13 idiomas. Sin cambios de jugabilidad.

## [1.0.5] - 2026-11-23

### Added

- **Traducciones completas**: las 15 traducciones (inglés, español, alemán, francés, italiano, neerlandés, sueco, polaco, japonés, portugués, ruso, chino, coreano, turco y checo) incluyen ahora todas las claves y se incluyen en el JAR. Las compilaciones anteriores publicadas en CurseForge no llevaban algunas de ellas o las llevaban incompletas.

### Changed

- **Sin cambios de jugabilidad**: esta versión solo incorpora las traducciones completas; no hay cambios en el comportamiento del mod.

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
- **Enlace al código fuente**: `contact.sources` de `fabric.mod.json` apunta ahora al repositorio público de GitHub (`github.com/codex-skd/armor-cosmetic`) en lugar del GitLab privado.

## [1.0.0] - 2026-09-29

### Release

- **Release estable**: primera versión estable para Minecraft 26.1.2 (Fabric), sin cambios de código respecto a `0.0.0-beta.3` (probada in-game por el usuario).

## [0.0.0-beta.3] - 2026-09-29

### Fix

- **Fondos de las ranuras**: vuelven a dibujarse las siluetas de casco/peto/pantalones/botas/escudo en las ranuras vacías del inventario cosmético (armadura real, mano secundaria y ranuras cosméticas), como en 1.21.1.
- **Config antigua**: el `config/armor_cosmetic.json` lleva ahora `configVersion`; si falta o es anterior, se regenera con los valores por defecto de 1.21.1 (antes se conservaban posiciones de botones de la versión previa, p. ej. Left=76/Top=7).

## [0.0.0-beta.2] - 2026-09-29

### Change

- **Interfaz igual que en 1.21.1**: textura original, botón cosmético de 10×10 con etiqueta al pasar el ratón, toggles S/A de 5×5, vista del jugador vanilla y libro de recetas opcional; eliminados el botón ✕ y la vista previa propia.
- **Configuración como en 1.21.1**: mismas claves, valores por defecto y reparto cliente/común (`CosArmorKeepThroughDeath`, `CosArmorDisableRecipeBook`, posiciones de botones); eliminadas las claves de ancho/alto.
- **Muerte**: no se sueltan los objetos cosméticos con `keepInventory`, con `CosArmorKeepThroughDeath` o con Corail Tombstone instalado; ya no se mueve la armadura real a los drops.
- **`/coshat`**: intercambia la mano principal con la ranura cosmética del casco, como en 1.21.1.
- **Técnico**: la lectura de la posición del ratón del inventario usa un mixin accessor (`AccessorInventoryScreen`) en lugar de reflexión por nombre.

## [0.0.0-beta.1] - 2026-09-28

### Feature

- **Port a Fabric**: primera build de Fabric para Minecraft 26.1.2, a partir del port Fabric de 26.2 (código más reciente que la build NeoForge 26.1.2 1.0.23: incluye vista previa del jugador, botón ✕ y el fix de clics tras cerrar el inventario cosmético). Fabric Loader 0.19.5, Fabric API 0.155.3+26.1.2, Java 25.

### Technical

- Entrypoints `ModInitializer`/`ClientModInitializer` en lugar de `@Mod`/`@EventBusSubscriber`; menú registrado con `Registry.register(BuiltInRegistries.MENU, …)` y pantalla con `MenuScreens.register`.
- Red con Fabric Networking API (`PayloadTypeRegistry` + `ServerPlayNetworking`/`ClientPlayNetworking`); receptores cliente separados en `ModPayloadsClient` (seguro en servidor dedicado).
- Eventos: login/logout con `ServerPlayConnectionEvents`, parada con `ServerLifecycleEvents`, comandos con `CommandRegistrationCallback`; drops al morir vía mixin `Player#dropEquipment` y guardado vía mixin `PlayerDataStorage#save`.
- `CAStacksBase` autónomo (sin `ItemStackHandler` de NeoForge), mismo formato NBT.
- `CosArmorDeathDrops` pasa a `Event<Callback>` de Fabric (`allowDrops` devuelve `false` para cancelar).
- Config en JSON (Gson) `config/armor_cosmetic.json` con las mismas claves, valores por defecto y rangos; sin pantalla de config in-game.
- Sin compatibilidad con Corail Tombstone (mod exclusivo de (Neo)Forge).
- Historial de rama independiente del de NeoForge.
