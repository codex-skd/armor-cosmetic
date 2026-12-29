# Changelog

## [1.0.5] - 2026-12-29

### Fixed

- **Rótulo del botón de armadura cosmética**: ahora es un tooltip normal de Minecraft, con recuadro y por encima de todo; antes era texto suelto que quedaba tapado por las ranuras que añaden otros mods. Afecta al inventario normal, al creativo y a la pantalla cosmética, en los 13 idiomas.

### Added

- **Tooltip en los puntos**: el punto global y los cuatro de las ranuras cosméticas indican su estado actual y qué hace el clic, en los 13 idiomas.

## [1.0.4] - 2026-12-27

### Fixed

- **Libro de recetas**: con `CosArmorDisableRecipeBook` activado ya no aparece abierto y sin botón para cerrarlo; el estado del libro en el inventario normal no cambia.
- **`/coshat`**: coloca un solo objeto en la cabeza, deja el resto en la mano y devuelve el cosmético anterior al inventario.
- **Validación en el servidor**: `PayloadSetHiddenFlags` se ignora si el identificador no es válido o supera 256 caracteres, o si el jugador ya tiene 256 marcas; `PayloadSetSkinArmor` se ignora si el hueco no existe.

## [1.0.3] - 2026-12-27

### Fixed

- **Cierre al arrancar**: al mixin de `PlayerRenderer.render` le faltaba el parámetro `int light` en `CosArmor_onPostRender`, lo que impedía cargar el dibujado del jugador. El fallo estaba en todas las versiones anteriores de Forge 1.21.1.

## [1.0.2] - 2026-12-26

### Fixed

- **Pérdida de cosméticos**: si el archivo `.cosarmor` no se puede leer entero (dañado o con objetos de un mod retirado), se guarda una copia `.cosarmor.bak-<fecha>` antes de sobrescribirlo; si la copia falla, se bloquea el guardado de ese jugador. El guardado es atómico.

### Changed

- **Interruptor global**: solo afecta al propio jugador; antes quitaba en tu pantalla los cosméticos de todos. README y descripción de CurseForge actualizados.

## [1.0.1] - 2026-11-28

### Removed

- **Idiomas extra**: retirados `cs_cz`, `nl_nl`, `sv_se` y `tr_tr`; el mod queda con `en_us` y los 12 idiomas estándar. README y descripción de CurseForge actualizados a 13 idiomas. Sin cambios de jugabilidad.

## [1.0.0] - 2026-11-23

### Added

- **Traducciones completas**: las 15 traducciones (inglés, español, alemán, francés, italiano, neerlandés, sueco, polaco, japonés, portugués, ruso, chino, coreano, turco y checo) incluyen ahora todas las claves y se incluyen en el JAR. Las compilaciones anteriores publicadas en CurseForge no llevaban algunas de ellas o las llevaban incompletas.
- **Primera versión estable de las builds de Forge**: se pasa de `0.0.0-beta.3` a `1.0.0` con tipo de release `release`; es la primera subida de las builds de Forge a CurseForge.

### Changed

- **Sin cambios de jugabilidad**: esta versión solo incorpora las traducciones completas; no hay cambios en el comportamiento del mod.

## [0.0.0-beta.3] - 2026-10-30

### Changed

- **Variables de CurseForge**: `docs/curseforge/project_vars.md` pasa a `docs/curseforge/project.env` (formato env: `PROJECT_ID`, `GAME_VERSIONS`, `RELEASE_TYPE`, `RELATIONS`). La documentación genérica se centraliza en `codex-docs/reference/CURSEFORGE.md` y los scripts de subida y consulta leen el nuevo fichero.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [0.0.0-beta.2] - 2026-10-29

### Changed

- **Tokens de CurseForge**: el token de subida y la clave Core ya no se guardan en `docs/curseforge/project_vars.md`; se leen de las variables de entorno de usuario `API_MOD_UPLOAD_CURSEFORGE` y `API_MOD_GET_CURSEFORGE`. Los scripts de subida y consulta se han adaptado y la documentación se ha actualizado.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [0.0.0-beta.1] - 2026-10-12

### Release

- **Port a Forge 1.21.1**: primera beta para MinecraftForge 52.1.16 (no NeoForge), partiendo de la implementación NeoForge 1.21.1. Misma funcionalidad: sistema de doble armadura, inventario cosmético, toggles por slot, toggle global, persistencia NBT, comandos `/clearcosarmor` y `/coshat`.
