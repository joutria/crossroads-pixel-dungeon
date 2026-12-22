# Crossroads Pixel Dungeon

![Icono](desktop/src/main/assets/icons/icon_128.png)

Fork personal de [Shattered Pixel Dungeon](https://shatteredpixel.com/shatteredpd/) (SPD) para jugar en
Android con amigos. Parte del SPD oficial y le añade objetos que SPD quitó, ideas sacadas de otros forks de
Pixel Dungeon y mecánicas nuevas de elementos y de inteligencia de enemigos.

- **Base actual:** SPD v4.0.4
- **Plataformas:** Android (APK) y PC de prueba (Windows y Linux)
- **Todo lo nuevo se puede apagar** desde el botón "Contenido nuevo" del menú principal.
- **Notas de parche:** en el juego, en "Cambios". Cómo añadir una: [docs/fork/PATCH_NOTES.md](docs/fork/PATCH_NOTES.md).

> Este es un proyecto **no oficial**. No tiene relación con Shattered Pixel o su autor (Evan Debenham), ni
> cuenta con su apoyo. Parte del código de este fork se ha escrito con ayuda de IA, algo que el autor de SPD
> rechaza expresamente, así que **no le escribas para pedir ayuda sobre este fork** ni le reportes fallos de
> aquí.

## Qué cambia respecto a SPD

### Enemigos más listos
- **Evitan peligros:** los enemigos "listos" (lanzadores de hechizos, ladrones, gólems, DM, elementales,
  jefes, campeones y aliados) y alrededor de 1 de cada 5 enemigos normales "astutos" no atraviesan fuego,
  gas, escarcha ni electricidad dañina.
- **Huyen con cabeza:** si arden corren hacia el agua, y salen del gas dañino.

### Objetos recuperados
- **Varitas:** Parpadeo (Blink), Rebaño (Flock), Teletransporte y Avalancha, eliminadas en SPD 0.3.0.
- **Artefactos:** Baliza de Lloyd (solo dentro del mismo piso y nunca en la sala de un jefe) y Capa de Espinas.
- **Mochila más grande:** una fila más (25 huecos), porque el fork añade muchos objetos.

### Elementos
- **Combinaciones:** el gas tóxico explota con fuego, las manchas de aceite arden, el fuego junto al agua
  genera vapor, el agua congelada se vuelve hielo resbaladizo y aparecen barriles explosivos desde el piso 2.
- **Debilidades:** algunos enemigos reciben +50% de daño de fuego, hielo o electricidad, y cualquier cosa
  dentro del agua recibe +50% de daño eléctrico.

### Cinco regiones nuevas en el descenso
El descenso tiene ahora 51 pisos y el Amuleto está en el 51. Entre cada región de SPD hay una región
nueva de cinco pisos, y otra después de Yog:

| Pisos | Región | Jefe |
|---|---|---|
| 6-10 | Nido de arañas | Reina Araña |
| 16-20 | Profundidades de tierra | Gólem Primordial |
| 26-30 | Ruinas heladas | Guardián de Hielo |
| 36-40 | Necrópolis | Liche (y su Vasija de Almas) |
| 46-50 | Entrañas de Yog | Corazón de Yog |

- Salen siempre en partidas nuevas. Las partidas empezadas antes siguen con los 26 pisos de SPD.
- Cada una tiene 4 a 6 enemigos propios con arte original de Remixed Dungeon y la música de la región
  de SPD que va después.
- El jefe espera junto a la escalera del último piso, pero nada se cierra: puedes esquivarlo y bajar
  corriendo. Si lo vences, deja oro, reliquias y te deja elegir una varita, un anillo o un artefacto.
- Cada región da sus propios pergaminos de mejora, pociones de fuerza y estiletes, como las de SPD.
- **Sin tope de nivel.** A cambio, los enemigos que ya no te dan experiencia se vuelven más duros
  (hasta +60%), con interruptor propio.
- Cada región tiene su propio ambiente: telarañas en las esquinas del nido, polvo en las profundidades,
  nieve en las ruinas, niebla en la necrópolis y sangre en las entrañas.
- Más enemigos por región y un enemigo de rango medio cada doce, más o menos: cazadora roja, elemental
  de magma, espectro de escarcha, sombra y los puños de Yog.
- **Tiendas temáticas** en el primer piso de cada región nueva (pisos 6, 16, 26, 36 y 46), además de
  las de SPD (11, 21 y 31). Además de lo normal venden cosas pensadas para esa región.
- **Rescate del tendero:** en una región por partida, el tendero ha sido secuestrado. La tienda está
  vacía y él está atado en otro lugar del piso, vigilado. Si lo liberas, abre la tienda con un 20% de
  descuento.
- La **domadora** tiene su propia habitación, con un animal de cada especie en exhibición: háblale a
  uno para ver lo que hace y comprarlo.

### Clases nuevas
Cuatro clases jugables de otros forks, con su arte original y dos subclases cada una:
- **Hechicera** (Darkest PD): destila semillas en pociones con su matraz y envenena. Astróloga o Bruja.
- **Exiliado** (Darkest PD): lanza de alcance 2 y una calabaza que cura y emborracha. Lancero o Borracho.
- **Nigromante** (Remixed PD): levanta esqueletos aliados con su grimorio. Liche o Señor de los huesos.
- **Elfo** (Remixed PD): arco élfico y paso libre por la hierba. Explorador o Chamán.

Cada una tiene tres habilidades de armadura propias, y la subclase que elijas transforma cada habilidad en
algo distinto (por ejemplo, la Lluvia de estrellas de la Hechicera se vuelve una constelación para la
Astróloga y una lluvia ácida para la Bruja). Todos sus talentos, también los de las subclases, son propios.

### Menú de desarrollo
Un botón "Dev menu" en el menú de partida para probar cosas: crear objetos y enemigos, colocar gases y
elementos, modo dios, curar, subir de nivel, revelar el mapa, teletransportarse y saltar a cualquier piso.
Viene activado en las versiones de prueba (debug) y desactivado en las versiones finales (release).

La lista completa y técnica de cambios está en [docs/fork/CHANGES.md](docs/fork/CHANGES.md).

## Instalar en Android

1. Descarga la última versión desde el móvil:
   [crossroads-pixel-dungeon.apk](https://github.com/joutria/crossroads-pixel-dungeon/releases/latest/download/crossroads-pixel-dungeon.apk).
2. Permite "Instalar apps desconocidas" para tu navegador o gestor de archivos y ábrela.

Después el propio juego descarga las versiones nuevas y te deja elegir cuándo instalarlas.

Se instala **al lado** del SPD oficial (paquete `com.shatteredpixel.shatteredpixeldungeon.indev`), con
partidas guardadas separadas, así que no pierdes nada del juego original.

## Jugar en PC (versión de prueba)

1. Entra en la pestaña **Actions** y abre la ejecución más reciente de **Build PC version** que esté en verde.
2. Descarga el artefacto de tu sistema:
   - **Windows:** `crossroads-windows-x64-...`. Descomprímelo y abre `Crossroads Pixel Dungeon.exe`.
   - **Linux:** `crossroads-linux-x64-...`. Descomprime el zip y luego el `.tar.gz`
     (`tar -xzf crossroads-linux-x64.tar.gz`) y ejecuta `"Crossroads Pixel Dungeon/bin/Crossroads Pixel Dungeon"`.
3. No hace falta instalar Java: cada versión lleva el suyo.

Es una versión de prueba como el APK: trae el menú de desarrollo activado y todos los héroes desbloqueados.
Guarda las partidas en una carpeta propia ("Shattered Pixel Dungeon INDEV", el nombre antiguo, para no perder ninguna), separada del SPD oficial.

## Para desarrolladores

- **Organización del código:** todo lo del fork vive en
  `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/fork/`. Los archivos de SPD solo llevan
  enganches de una línea marcados con `//fork:`, para que las actualizaciones de SPD den pocos conflictos.
  Los interruptores de cada función están en `fork/ForkSettings.java`, los textos en
  `core/src/main/assets/messages/custom/` y los sprites en `core/src/main/assets/custom/`.
- **Actualizar a una nueva versión de SPD:** se fusionan las etiquetas de versión oficiales (`v4.1.0`, ...)
  con `tools/sync-upstream.sh`. Pasos en [docs/fork/UPDATING.md](docs/fork/UPDATING.md).
- **Compilar:** cada push genera un APK y la versión de PC con GitHub Actions (`.github/workflows/build-apk.yml`
  y `build-desktop.yml`). En local, `./gradlew -Pindev desktop:jpackageImage` crea la versión de PC de prueba. Para
  compilar en tu ordenador sirven las guías originales de SPD:
  [Primeros pasos](docs/getting-started.md),
  [Android](docs/compiling-for-android.md),
  [Escritorio](docs/compiling-for-desktop.md).
- Más guías de SPD en `docs/`: [mensajes](docs/working-with-messages.md),
  [sprites](docs/working-with-sprites.md) y
  [cambios recomendados para versiones propias](docs/recommended-changes.md).

## Créditos y licencia

- [Shattered Pixel Dungeon](https://github.com/00-Evan/shattered-pixel-dungeon), de Evan Debenham
  (Shattered Pixel). Si te gusta el juego, compra o apoya la
  [versión oficial](https://shatteredpixel.com/shatteredpd/).
- Basado a su vez en [Pixel Dungeon](https://github.com/00-Evan/pixel-dungeon-gradle), de
  [Watabou](https://watabou.itch.io/).
- Ideas tomadas de otros forks de Pixel Dungeon (Darkest Pixel Dungeon, YAPD, Experienced Pixel Dungeon,
  Skillful Pixel Dungeon, Remixed Dungeon), reescritas para la base actual de SPD.
- Sprites de [Darkest Pixel Dungeon](https://github.com/egoal/darkest-pixel-dungeon) y
  [Remixed Dungeon](https://github.com/NYRDS/remixed-dungeon) (ambos GPL-3.0).

Licencia GPL-3.0, igual que SPD. Ver [LICENSE.txt](LICENSE.txt).
