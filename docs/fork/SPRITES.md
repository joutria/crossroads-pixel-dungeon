# Guía de estilo de sprites (para arte nuevo del fork)

Patrones medidos en los sprites de SPD v4.0.4 (`core/src/main/assets/sprites/`), para que el arte
nuevo o los recolores encajen con el juego.

## Tamaño y hoja
- Cada enemigo es una hoja PNG con fotogramas del mismo tamaño en fila, que el código corta con
  `TextureFilm(texture, ancho, alto)`.
- Tamaños más usados: humanoides **12×15** (gnoll, esqueleto, brujo), **12×16** (bruto, guardia),
  **12×14** (ghoul); bestias y criaturas anchas **16×16** (cangrejo) o **16×15** (rata);
  monje 15×14, golem 17×19. Los jefes van de 20 a 40 px.
- Las hojas tienen 256 px de ancho; caben unos 21 fotogramas de 12 px por fila.
- **Una fila por variante**: el gnoll tiene 3 filas (gnoll, exiliado, embaucador), el bruto 2
  (bruto, acorazado), el monje 2 (monje, veterano). Las variantes reutilizan el mismo orden de fotogramas.

## Orden de fotogramas (humanoides típicos)
| Fotogramas | Animación | Velocidad |
|---|---|---|
| 0-1 | reposo (`idle`, 0 0 0 1 0 0 1 1) | 2 fps, en bucle |
| 2-3 (+0) | ataque | 12-15 fps |
| 4-7 | correr | 12-15 fps, en bucle |
| 8-10 | muerte | 12 fps |

Hay extras según el enemigo (lanzar hechizo, patada del monje, ataque a distancia).

## Color y contorno
- **Sin contorno negro general.** El borde usa el tono más oscuro del propio material (pelo marrón
  oscuro en el gnoll, gris oscuro en el guardia). Algunos no tienen contorno oscuro (esqueleto,
  cangrejo, escorpión): el borde es el color claro del cuerpo.
- **Pocos colores por fotograma**: de 4 (murciélago) a unos 24 (chamán); lo normal es 7-20.
  Cada material tiene 2-4 tonos (luz, base, sombra, borde).
- **Transparencia de 1 bit**: los píxeles son opacos o totalmente transparentes, nunca semitransparentes.
- Los sprites miran a la derecha; el juego los voltea al ir a la izquierda.
- Detalles de color muy saturado y pequeños (ojos rojos, sangre, gemas) para leer al enemigo de un vistazo.

## Iconos de objetos (16×16)
- SPD no usa contorno sólido en los objetos: el dibujo ocupa hasta 14×14 y lo rodea un anillo de **negro al 40%**
  (`00000066`). Un contorno opaco hace que el icono desentone con el resto.
- De 3 a 5 tonos por material, con la luz arriba a la izquierda. Las armas van en diagonal, con la punta arriba a la derecha.
- Las cinco gemas comparten talla y solo cambian de color; la gema al azar es la misma en gris.

## Cómo hace el fork sus variantes
- Primero arte original (SPD antiguo, Darkest PD). Si no hay, **recolor horneado en PNG** de la hoja
  completa de SPD (`assets/custom/fork_*.png`), nunca `tint()` en tiempo de ejecución.
- El recolor cambia solo el material que identifica a la variante (pelo, túnica, casco, huesos) y
  conserva sombras y contorno: se mueve el tono y se ajusta saturación/brillo de los píxeles de ese
  material.
- La clase del sprite hereda el de SPD y solo llama a `texture("custom/fork_x.png")`, así las
  animaciones siguen siendo las de SPD.

## Si toca dibujar desde cero
- Partir de la silueta y el tamaño del enemigo más parecido de SPD, con su mismo orden de fotogramas.
- Paleta limitada sacada de sprites de la misma región (cloacas, prisión, cuevas, ciudad, salas).
- Comprobar a 1× y a 4× junto a sprites de SPD antes de darlo por bueno.
