## [0.0.0-beta.5] - 2026-12-29

### Fixed

- **Rótulo del botón de armadura cosmética**: ahora es un tooltip normal de Minecraft, con recuadro y por encima de todo; antes era texto suelto que quedaba tapado por las ranuras que añaden otros mods. Afecta al inventario normal, al creativo y a la pantalla cosmética, en los 13 idiomas.

### Added

- **Tooltip en los puntos**: el punto global y los cuatro de las ranuras cosméticas indican su estado actual y qué hace el clic, en los 13 idiomas.

## [0.0.0-beta.4] - 2026-12-27

### Fixed

- **Pérdida de objetos**: sacar una pieza cosmética con un clic, o tirarla con Q, la destruía; ahora se recibe. `/clearcosarmor` vuelve a contar bien los objetos retirados.
- **Cosméticos propios al entrar**: el servidor los envía al conectar; antes no se veían hasta abrir la pantalla cosmética o cambiar algo.
- **Huecos de armadura**: en la pantalla cosmética, los huecos reales y los cosméticos solo aceptan piezas de ese hueco; antes admitían cualquier objeto.
- **Libro de recetas**: con `CosArmorDisableRecipeBook` activado ya no aparece abierto y sin botón para cerrarlo; el estado del libro en el inventario normal no cambia.
- **`/coshat`**: coloca un solo objeto en la cabeza, deja el resto en la mano y devuelve el cosmético anterior al inventario.
- **Validación en el servidor**: `PayloadSetHiddenFlags` se ignora si el identificador no es válido o supera 256 caracteres, o si el jugador ya tiene 256 marcas; `PayloadSetSkinArmor` se ignora si el hueco no existe.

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

- **Port a Minecraft 1.20.1 (Fabric)**: nueva línea del mod para Minecraft 1.20.1 (Fabric Loader 0.19.5, Fabric API 0.92.6+1.20.1, Java 17) con las mismas funciones que la línea de 1.21.1: inventario cosmético con botones en el inventario normal y el creativo, toggles por ranura y global, tecla de atajo, comandos `/clearcosarmor` y `/coshat`, drops al morir (evento `CosArmorDeathDrops`), configuración JSON y sincronización por red.

### Changed

- **Persistencia en NBT**: los componentes de datos (`data components`) de 1.21.1 se sustituyen por NBT (`id`/`Count`/`tag`) para guardar el inventario cosmético en 1.20.1.
- **Red**: se pasa de `CustomPacketPayload`/`StreamCodec` a la API de red cruda de Fabric para 1.20.1 (`ServerPlayNetworking`/`ClientPlayNetworking.registerGlobalReceiver` con `ResourceLocation` y `FriendlyByteBuf`).

### Known gaps

- **Corail Tombstone**: sin integración (no hay API de Fabric 1.20.1 sin añadir una dependencia externa).
- **Sin probar in-game**: el port compila, pero no se ha lanzado el juego en esta tarea; falta validar la inyección del mixin de render y la red en un cliente y servidor reales.
