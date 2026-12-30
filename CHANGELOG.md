# Changelog

## [1.0.5] - 2026-12-28

### Fixed

- **Rótulo del botón de armadura cosmética**: ahora es un tooltip normal de Minecraft, con recuadro y por encima de todo; antes era texto suelto que quedaba tapado por las ranuras que añaden otros mods. Afecta al inventario normal, al creativo y a la pantalla cosmética, en los 13 idiomas.

## [1.0.4] - 2026-12-27

### Fixed

- **Volver al inventario normal**: al salir de la pantalla cosmética con el botón, el inventario normal ignoraba los clics hasta cerrarlo y abrirlo; ahora responde.
- **Mano secundaria**: desde la pantalla cosmética ya se puede sacar el objeto con clic o mayúsculas+clic; antes solo se podía meter.
- **Armadura real**: los huecos de armadura de la pantalla cosmética admiten un solo objeto; el del casco aceptaba una pila entera.
- **Libro de recetas**: con `CosArmorDisableRecipeBook` activado ya no aparece abierto y sin botón para cerrarlo; el estado del libro en el inventario normal no cambia.
- **Validación en el servidor**: `PayloadSetHiddenFlags` se ignora si el mod indicado no está instalado, si el identificador no es válido o supera 256 caracteres, o si el jugador ya tiene 256 marcas.

### Changed

- **Menos tráfico de red**: al cambiar un cosmético solo se envían los huecos modificados, en vez de reenviar los cuatro.
- **Tecla por defecto**: abrir el inventario cosmético viene sin asignar; Alt izquierdo se activaba con Alt+Tab. Las opciones ya guardadas se conservan.

## [1.0.3] - 2026-12-26

### Fixed

- **Cosméticos en pantalla**: el cambio de armadura al dibujar al jugador usaba los huecos de la barra rápida en vez de los de la armadura, así que ni los cosméticos ni los puntos de ocultar tenían efecto visible.
- **Sincronización al entrar**: los jugadores ya conectados reciben los cosméticos y las piezas ocultas de quien entra; antes no los veían hasta que cambiaba algo.
- **Pérdida de cosméticos**: si el archivo `.cosarmor` no se puede leer entero (dañado o con objetos de un mod retirado), se guarda una copia `.cosarmor.bak-<fecha>` antes de sobrescribirlo; si la copia falla, se bloquea el guardado de ese jugador. El guardado es atómico.
- **Crafteo en el inventario cosmético**: el shift-clic sobre el resultado se comporta igual que en el inventario vanilla.
- **Shift-clic al quitar un cosmético**: el hueco notifica el cambio y se sincroniza.
- **`/coshat`**: coloca un solo objeto en la cabeza, deja el resto en la mano y devuelve el cosmético anterior al inventario.
- **Botones**: los textos de ayuda vuelven a mostrarse según el estado y el rótulo del botón del inventario es visible.

### Changed

- **Interruptor global**: solo afecta al propio jugador; antes quitaba en tu pantalla los cosméticos de todos.
- **Documentación**: README y descripción de CurseForge describen correctamente `/coshat` y el interruptor global.

## [1.0.2] - 2026-12-03

### Fixed

- **Armaduras GeckoLib en huecos cosméticos**: las armaduras de mods basados en GeckoLib (p. ej. Fantasy Armor o la armadura Royal de Thunder Relics) se mostraban con el aspecto de la armadura real (o su aspecto vanilla) al llevarlas como cosméticas. Ahora el cambio de armadura cosmética envuelve toda la extracción del estado de render del jugador (`EntityRenderDispatcher.extractEntity`) y la vista del jugador en el inventario (`InventoryScreen.extractRenderState`), de modo que GeckoLib ve la armadura cosmética y usa su propio modelo, en el mundo y en el inventario.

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

- **Port a Forge 26.3**: primera beta para MinecraftForge 66.0.11 (no NeoForge), partiendo de la implementación NeoForge 26.3. Misma funcionalidad: sistema de doble armadura, inventario cosmético, toggles por slot, toggle global, persistencia NBT, comandos `/clearcosarmor` y `/coshat`.
