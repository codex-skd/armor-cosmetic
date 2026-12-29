# Changelog

## [0.0.0-beta.4] - 2026-12-29

### Fixed

- **Rótulo del botón de armadura cosmética**: ahora es un tooltip normal de Minecraft, con recuadro y por encima de todo; antes era texto suelto que quedaba tapado por las ranuras que añaden otros mods. Afecta al inventario normal, al creativo y a la pantalla cosmética, en los 13 idiomas.

### Added

- **Tooltip en los puntos**: el punto global y los cuatro de las ranuras cosméticas indican su estado actual y qué hace el clic, en los 13 idiomas.

## [0.0.0-beta.3] - 2026-12-28

### Fixed

- **Libro de recetas**: con `CosArmorDisableRecipeBook` activado ya no aparece abierto y sin botón para cerrarlo; el estado del libro en el inventario normal no cambia.
- **`/coshat`**: coloca un solo objeto en la cabeza, deja el resto en la mano y devuelve el cosmético anterior al inventario.
- **Validación en el servidor**: `PayloadSetHiddenFlags` se ignora si el identificador no es válido o supera 256 caracteres, o si el jugador ya tiene 256 marcas; `PayloadSetSkinArmor` se ignora si el hueco no existe.

## [0.0.0-beta.2] - 2026-12-26

### Fixed

- **Pérdida de cosméticos**: si el archivo `.cosarmor` no se puede leer entero (dañado o con objetos de un mod retirado), se guarda una copia `.cosarmor.bak-<fecha>` antes de sobrescribirlo; si la copia falla, se bloquea el guardado de ese jugador. El guardado es atómico.

### Changed

- **Interruptor global**: solo afecta al propio jugador; antes quitaba en tu pantalla los cosméticos de todos. README y descripción de CurseForge actualizados.

## [0.0.0-beta.1] - 2026-12-21

### Added

- **Port a Forge 1.19.2**: primera beta de la línea 1.19.2 para MinecraftForge 43.2.3 (Java 17), partiendo de la línea Forge 1.20.1. Misma funcionalidad: doble armadura, inventario cosmético, botones y toggles, flags para ocultar armadura, persistencia NBT, red con `SimpleChannel`, comandos `/clearcosarmor` y `/coshat`, y evento de API `CosArmorDeathDrops`.

### Changed

- **APIs de 1.19.2**: GUI con `PoseStack` en lugar de `GuiGraphics`, `CraftingContainer` directo, `player.level` como campo y `sendSuccess(Component, boolean)`.

### Fixed

- **Mixin de render**: `onPostRender` declara ahora el parámetro `int light` de `PlayerRenderer.render`; sin él el mixin fallaba al aplicarse y el cliente crasheaba al cargar.

### Known gaps

- **Probado solo hasta el menú principal**: el cliente de desarrollo arranca sin errores, pero no se ha probado dentro de un mundo.
- **Solape con CosmeticArmorReworked**: el modpack objetivo incluye CosmeticArmorReworked (mod original del que este es fork); no deben usarse a la vez.
- **Corail Tombstone**: solo guarda opcional (`ModList.get().isLoaded("tombstone")`).
