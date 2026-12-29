# Changelog

## [0.0.0-beta.6] - 2026-12-29

### Fixed

- **Rótulo del botón de armadura cosmética**: ahora es un tooltip normal de Minecraft, con recuadro y por encima de todo; antes era texto suelto que quedaba tapado por las ranuras que añaden otros mods. Afecta al inventario normal, al creativo y a la pantalla cosmética, en los 13 idiomas.

### Added

- **Tooltip en los puntos**: el punto global y los cuatro de las ranuras cosméticas indican su estado actual y qué hace el clic, en los 13 idiomas.

## [0.0.0-beta.5] - 2026-12-27

### Fixed

- **Libro de recetas**: con `CosArmorDisableRecipeBook` activado ya no aparece abierto y sin botón para cerrarlo; el estado del libro en el inventario normal no cambia.
- **`/coshat`**: coloca un solo objeto en la cabeza, deja el resto en la mano y devuelve el cosmético anterior al inventario.
- **Validación en el servidor**: `PayloadSetHiddenFlags` se ignora si el identificador no es válido o supera 256 caracteres, o si el jugador ya tiene 256 marcas; `PayloadSetSkinArmor` se ignora si el hueco no existe.

## [0.0.0-beta.4] - 2026-12-27

### Fixed

- **Cierre al arrancar**: el juego no llegaba al menú principal porque al mixin de `PlayerRenderer.render` le faltaba el parámetro `int light` en `CosArmor_onPostRender`. El fallo estaba en todas las betas anteriores de Forge 1.20.1.

## [0.0.0-beta.3] - 2026-12-26

### Fixed

- **Pérdida de cosméticos**: si el archivo `.cosarmor` no se puede leer entero (dañado o con objetos de un mod retirado), se guarda una copia `.cosarmor.bak-<fecha>` antes de sobrescribirlo; si la copia falla, se bloquea el guardado de ese jugador. El guardado es atómico.

### Changed

- **Interruptor global**: solo afecta al propio jugador; antes quitaba en tu pantalla los cosméticos de todos. README y descripción de CurseForge actualizados.

## [0.0.0-beta.2] - 2026-11-28

### Removed

- **Idiomas extra**: retirados `cs_cz`, `nl_nl`, `sv_se` y `tr_tr`; el mod queda con `en_us` y los 12 idiomas estándar. README y descripción de CurseForge actualizados a 13 idiomas. Sin cambios de jugabilidad.

## [0.0.0-beta.1] - 2026-11-24

### Added

- **Port a Forge 1.20.1**: primera beta de la línea 1.20.1 para MinecraftForge 47.4.23 (Java 17), partiendo de la implementación Forge 1.21.1. Misma funcionalidad: sistema de doble armadura, inventario cosmético, GUI con botones, toggles por slot y global, flags para ocultar armadura por skin, persistencia NBT, sincronización por red, mixin de renderizado del jugador, comandos `/clearcosarmor` y `/coshat` y el evento de API `CosArmorDeathDrops`.
- **Networking con `SimpleChannel`**: se sustituyen los `CustomPacketPayload`/`StreamCodec` de 1.21 por el canal de Forge de 1.20.1 (`NetworkRegistry.newSimpleChannel`) con los mismos mensajes y semántica.
- **Mixins para 1.20.1**: annotation processor y refmap (`armor_cosmetic.refmap.json`) configurados para los nombres SRG del runtime de 1.20.1; el mixin de `PlayerRenderer.render` apunta a `m_7392_`.

### Changed

- **APIs de 1.20.1**: menú/registro con `IForgeMenuType` + `NetworkHooks`/`MenuScreens`, `ContainerCosArmor` sobre `RecipeBookMenu<CraftingContainer>`, NBT de `ItemStack` en lugar de componentes de datos, y render del preview del jugador con la firma de 1.20.1.

### Known gaps

- **No verificado en partida**: esta beta se ha validado mediante compilación; no se ha ejecutado cliente ni servidor.
- **Datos de jugador no compatibles con la línea 1.21.1**: los ficheros `.cosarmor` usan NBT de 1.20.1 (id/Count/tag) en lugar de componentes.
- **Corail Tombstone**: se mantiene solo la guarda opcional (`ModList.get().isLoaded("tombstone")`), sin integración de API ni dependencia nueva.
