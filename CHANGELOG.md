## [1.0.8] - 2026-12-29

### Fixed

- **Rótulo del botón de armadura cosmética**: ahora es un tooltip normal de Minecraft, con recuadro y por encima de todo; antes era texto suelto que quedaba tapado por las ranuras que añaden otros mods. Afecta al inventario normal, al creativo y a la pantalla cosmética, en los 13 idiomas.

### Added

- **Tooltip en los puntos**: el punto global y los cuatro de las ranuras cosméticas indican su estado actual y qué hace el clic, en los 13 idiomas.

## [1.0.7] - 2026-12-27

### Fixed

- **Pérdida de objetos**: sacar una pieza cosmética con un clic, o tirarla con Q, la destruía; ahora se recibe. `/clearcosarmor` vuelve a contar bien los objetos retirados.
- **Cosméticos propios al entrar**: el servidor los envía al conectar; antes no se veían hasta abrir la pantalla cosmética o cambiar algo.
- **Huecos de armadura**: en la pantalla cosmética, los huecos reales y los cosméticos solo aceptan piezas de ese hueco; antes admitían cualquier objeto.
- **Libro de recetas**: con `CosArmorDisableRecipeBook` activado ya no aparece abierto y sin botón para cerrarlo; el estado del libro en el inventario normal no cambia.
- **`/coshat`**: coloca un solo objeto en la cabeza, deja el resto en la mano y devuelve el cosmético anterior al inventario.
- **Validación en el servidor**: `PayloadSetHiddenFlags` se ignora si el identificador no es válido o supera 256 caracteres, o si el jugador ya tiene 256 marcas; `PayloadSetSkinArmor` se ignora si el hueco no existe.

## [1.0.6] - 2026-12-26

### Fixed

- **Pérdida de cosméticos**: si el archivo `.cosarmor` no se puede leer entero (dañado o con objetos de un mod retirado), se guarda una copia `.cosarmor.bak-<fecha>` antes de sobrescribirlo; si la copia falla, se bloquea el guardado de ese jugador. El guardado es atómico.

### Changed

- **Interruptor global**: solo afecta al propio jugador; antes quitaba en tu pantalla los cosméticos de todos. README y descripción de CurseForge actualizados.

## [1.0.5] - 2026-11-28

### Removed

- **Idiomas extra**: retirados `cs_cz`, `nl_nl`, `sv_se` y `tr_tr`; el mod queda con `en_us` y los 12 idiomas estándar. README y descripción de CurseForge actualizados a 13 idiomas. Sin cambios de jugabilidad.

## [1.0.4] - 2026-11-23

### Added

- **Traducciones completas**: las 15 traducciones (inglés, español, alemán, francés, italiano, neerlandés, sueco, polaco, japonés, portugués, ruso, chino, coreano, turco y checo) incluyen ahora todas las claves y se incluyen en el JAR. Las compilaciones anteriores publicadas en CurseForge no llevaban algunas de ellas o las llevaban incompletas.

### Changed

- **Sin cambios de jugabilidad**: esta versión solo incorpora las traducciones completas; no hay cambios en el comportamiento del mod.

## [1.0.3] - 2026-10-30

### Changed

- **Variables de CurseForge**: `docs/curseforge/project_vars.md` pasa a `docs/curseforge/project.env` (formato env: `PROJECT_ID`, `GAME_VERSIONS`, `RELEASE_TYPE`, `RELATIONS`). La documentación genérica se centraliza en `codex-docs/reference/CURSEFORGE.md` y los scripts de subida y consulta leen el nuevo fichero.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [1.0.2] - 2026-10-29

### Changed

- **Tokens de CurseForge**: el token de subida y la clave Core ya no se guardan en `docs/curseforge/project_vars.md`; se leen de las variables de entorno de usuario `API_MOD_UPLOAD_CURSEFORGE` y `API_MOD_GET_CURSEFORGE`. Los scripts de subida y consulta se han adaptado y la documentación se ha actualizado.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [1.0.1] - 2026-10-11

### Fix

- **Volver al inventario normal**: la pantalla del inventario normal se abre ahora cuando el servidor ha cerrado el contenedor cosmético (nuevo payload servidor→cliente `PayloadOpenNormalInventoryScreen`), en vez de abrirse en el cliente antes de que el servidor cierre el contenedor. La posición del ratón se conserva.
- **Enlace al código fuente**: `contact.sources` de `fabric.mod.json` apunta ahora al repositorio público de GitHub (`github.com/codex-skd/armor-cosmetic`) en lugar del GitLab privado.
- **Traducción turca**: el botón cosmético y la tecla para abrir el inventario cosmético mostraban los textos sin traducir del mod original (`CosmeticArmor`, `OpenCosmeticArmorInventory`); ahora usan `Kozmetik Zırh` y `Kozmetik Zırh Envanterini Aç`, como en las versiones 26.x.

## [1.0.0] - 2026-09-29

### Release

- **Release estable**: primera versión estable para Minecraft 1.21.1 (Fabric), sin cambios de código respecto a `0.0.0-beta.2` (probada in-game por el usuario).

## [0.0.0-beta.2] - 2026-09-29

### Fix

- **Fix crash** al pulsar el botón para volver del inventario cosmético al normal (`NoSuchFieldException: xMouse`): la reflexión por nombre de Mojang no funciona en Fabric de producción (nombres *intermediary*). Sustituida por un mixin accessor (`AccessorInventoryScreen`), que Loom remapea.

## [0.0.0-beta.1] - 2026-09-28

### Feature

- **Port a Fabric**: primera build de Fabric para Minecraft 1.21.1, a partir de la versión NeoForge 1.21.1 (1.0.1). Fabric Loader 0.19.5, Fabric API 0.116.17+1.21.1, Java 21.

### Technical

- Entrypoints `ModInitializer`/`ClientModInitializer` en lugar de `@Mod`/`@EventBusSubscriber`; menú registrado con `Registry.register(BuiltInRegistries.MENU, …)` y pantalla con `MenuScreens.register`.
- Red con Fabric Networking API (`PayloadTypeRegistry` + `ServerPlayNetworking`/`ClientPlayNetworking`); receptores cliente separados en `ModPayloadsClient` (seguro en servidor dedicado).
- Eventos: login/logout con `ServerPlayConnectionEvents`, parada con `ServerLifecycleEvents`, comandos con `CommandRegistrationCallback`; drops al morir vía mixin `Player#dropEquipment` y guardado vía mixin `PlayerDataStorage#save`.
- `CAStacksBase` autónomo (sin `ItemStackHandler` de NeoForge), mismo formato NBT.
- `CosArmorDeathDrops` pasa a `Event<Callback>` de Fabric (`allowDrops` devuelve `false` para cancelar).
- Config en JSON (Gson) `config/armor_cosmetic.json` con las mismas claves, valores por defecto y rangos; sin pantalla de config in-game.
- Sin compatibilidad con Corail Tombstone (mod exclusivo de (Neo)Forge).
- Historial de rama independiente del de NeoForge.


## [1.0.1] - 2026-09-11

### Fixed

- Compatibilidad con Corail Tombstone: al morir con Tombstone instalado, la armadura cosmética ya no se suelta al suelo ni se transfiere a la tumba; se conserva en sus ranuras cosméticas tras revivir. Antes acababa equipada como armadura principal y las ranuras cosméticas quedaban vacías.

## [1.0.0] - 2026-08-31

### Added
- Initial stable release
- Default config values updated for better UI positioning (CosArmorGuiButton_Left=75, CosArmorGuiButton_Top=50, CosArmorToggleButton_Left=77, CosArmorToggleButton_Top=45)
- Recipe book disabled by default in cosmetic inventory
- Toggle button positioned above main button
- Config files organized in `config/armor_cosmetic/` folder (client.toml, common.toml)
- Full Configured mod integration for hot-reload config editing
- Fixed tooltip translations (English/Spanish)
- ASM dependency conflict resolution (forced to 9.10.1)

### Changed
- Bumped version from 0.0.0-beta.3 to 1.0.0

## [0.0.0-beta.2] - 2026-08-31

### Fixed

- **CurseForge gameVersions**: corregido ID de MC `16498` (26.2) → `11779` (1.21.1) para etiquetado correcto en la plataforma.

## [0.0.0-beta.1] - 2026-08-31

### Added

- Port inicial a Minecraft 1.21.1 + NeoForge 21.1.249 (NeoGradle 7.0.145 + Parchment 2024.11.17) basado en CosmeticArmorReworked 1.21.5-neoforge.
- Sistema dual de armadura, GUI cosmética, toggles por slot y global, comandos `/clearcosarmor` y `/coshat`, compatibilidad con tombstones.
- Workflow `docs/WORKFLOW_ARMOR_COSMETIC_1-21-1.md` para rama `minecraft/1.21.1/neoforge-21.1.249/production`.
