<p align="center">
  <img src="docs/guia/portada.png" alt="Crossroads Pixel Dungeon: el título del juego sobre unas ruinas, con sus diecisiete héroes delante" width="100%">
</p>

<p align="center">
  Un roguelike de mazmorras basado en <a href="https://shatteredpixel.com/shatteredpd/">Shattered Pixel Dungeon</a>:<br>
  <b>17 héroes, 11 regiones, 5 caminos alternos y un Abismo sin fondo.</b>
</p>

<p align="center">
  <a href="https://github.com/joutria/crossroads-pixel-dungeon/releases/latest/download/crossroads-pixel-dungeon.apk"><b>Descargar para Android</b></a> ·
  <a href="#jugar-en-pc-versión-de-prueba"><b>Jugar en PC</b></a> ·
  <a href="#guía-del-juego"><b>Guía del juego</b></a> ·
  <a href="#para-desarrolladores"><b>Código</b></a>
</p>

<p align="center">
  <img src="docs/guia/pantallas/title.png" alt="Menú principal" width="23%">
  <img src="docs/guia/pantallas/select.png" alt="Selección de héroe, con la Hechicera elegida" width="23%">
  <img src="docs/guia/pantallas/play.png" alt="Una partida en el Nido de arañas, con dos mascotas" width="23%">
  <img src="docs/guia/pantallas/bag.png" alt="La mochila, con casco, escudo, gemas y bastones" width="23%">
</p>

Bajas a una mazmorra que cambia en cada partida, buscas el Amuleto de Yendor en el piso 51 y, si mueres, empiezas
de nuevo. Crossroads parte del Shattered Pixel Dungeon (SPD) oficial, recupera objetos que SPD quitó, reúne ideas de
otros forks y añade sistemas propios. **Casi todo lo nuevo se puede apagar** con el botón "Contenido nuevo" del menú
principal, donde está ordenado por temas: héroes, equipo, magia, enemigos, pisos...

Para no ir opción por opción hay cinco **perfiles**: *Completo* (tal como viene), *Sencillo* (contenido nuevo sin los
sistemas que cuesta aprender), *Relajado* (enemigos más suaves), *Difícil* (sin las ayudas) y *Clásico* (lo más parecido
a SPD). Sirven también en una partida empezada, y después puedes cambiar cualquier opción a mano.

- **Base actual:** SPD v4.0.4
- **Plataformas:** Android (APK) y PC de prueba (Windows y Linux)
- **Idiomas de lo nuevo:** español e inglés

> Este es un proyecto **no oficial**. No tiene relación con Shattered Pixel o su autor (Evan Debenham), ni
> cuenta con su apoyo. Parte del código de este fork se ha escrito con ayuda de IA, algo que el autor de SPD
> rechaza expresamente, así que **no le escribas para pedir ayuda sobre este fork** ni le reportes fallos de
> aquí.

---

# Guía del juego

| Sección | Qué cuenta |
|---|---|
| [Primeros pasos](#primeros-pasos) | Controles y consejos para no morir en el piso 3 |
| [Héroes](#héroes) | Los 17 héroes y sus subclases |
| [El descenso](#el-descenso) | Las 11 regiones, sus enemigos y sus jefes |
| [Caminos alternos](#caminos-alternos) | Cinco zonas opcionales y cómo abrirlas, el templo de acertijos, los rivales, el reto de jefes y el taller de Papá Noel |
| [El Abismo](#el-abismo) | Lo que hay detrás del Amuleto |
| [Equipo y objetos](#equipo-y-objetos) | Mochila, gemas, cascos, escudos, libros, bastones, varitas, objetos únicos, objetos que se unen, guiños a juegos famosos y recetas de alquimia |
| [Mascotas y aliados](#mascotas-y-aliados) | Órdenes, habilidades, dragones y mercenarios |
| [Personajes](#personajes) | A quién encontrarás y qué quiere |
| [Historia y misiones personales](#historia-y-misiones-personales) | Qué busca cada héroe, los encargos, la voz del Amuleto y los finales |
| [Una mazmorra viva](#una-mazmorra-viva) | Elementos, clima, presión, juramentos y maestrías |

## Primeros pasos

**¿Primera vez? Juega el tutorial.** Son dos pisos cortos en los que cada sala enseña una sola cosa. El primero, lo
básico; el segundo, lo que solo tiene este juego: el ataque especial, las gemas, los aliados y sus órdenes, la olla y el
terreno. Si ya conoces Pixel Dungeon puedes ir directo al segundo. Aquí no se muere de verdad: vuelves al inicio de la
sala. No cuenta como partida, y al terminar ganas la medalla _Recién llegado_. El juego te lo ofrece la primera vez que
lo abres, y después está en la pantalla de héroes, en el engranaje.

<img src="docs/guia/pantallas/tutorial.png" alt="Sala del tutorial que enseña el ataque especial" width="30%">

- **Moverte y atacar:** toca una casilla para ir, y un enemigo para atacarlo. El juego va por turnos: nadie se mueve
  si tú no te mueves.
- **Examinar:** mantén pulsado (o usa la lupa) sobre un enemigo, un objeto o el suelo. Verás su vida, qué está haciendo
  y a qué es débil.
- **Ataca por sorpresa.** Si un enemigo no te ha visto, tu golpe no falla. Espera detrás de una puerta y deja que
  venga.
- **Pelea en los pasillos.** Contra varios enemigos, que solo uno pueda tocarte.
- **Mejora pocas cosas.** Los pergaminos de mejora son contados. Ponlos en un arma o una armadura que vayas a llevar
  toda la partida.
- **Mira la fuerza.** Cada arma y armadura pide una cantidad. Si te falta, fallas más y vas más lento.
- **Mira el suelo.** El agua apaga el fuego, pero conduce la electricidad. El aceite y la hierba arden.
- **La guía también está en el juego:** en el diario, en la pestaña de guía. Los botones de arriba
  separan lo básico, tu héroe y compañeros, el equipo y la mazmorra.

### A tu gusto

En _Opciones → Interfaz → Estilo_ eliges el aspecto de ventanas, botones, barras y casillas: _Piedra_ (el de siempre),
_Darkest_, _Mármol_, _Madera_, _Real_, _Arcano_, _Infernal_, _Plano_ y _Contraste_, este último pensado para leer mejor.
Cambia al momento y todo sigue en su sitio.

Desde esa misma ventana eliges el **fondo del menú principal**: la superficie o cualquiera de las diez regiones, con capas
que se mueven, criaturas que pasan y día y noche según la hora de tu móvil. _Cambiante_ enseña un lugar distinto cada vez y
_Clásico_ es el de SPD.

<p>
  <img src="docs/guia/pantallas/styles.png" alt="La ventana para elegir el estilo de la interfaz" width="30%">
  <img src="docs/guia/pantallas/backgrounds.png" alt="La ventana para elegir el fondo del menú" width="30%">
</p>

## Héroes

Los seis de SPD, cuatro de ellos con una tercera subclase, y nueve que vienen de otros forks. Cada uno tiene sus
talentos y tres habilidades de armadura. La subclase se elige tras vencer al jefe de la Prisión.

### Los clásicos

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/heroes/warrior.gif" alt="Guerrero" width="80"><b>Guerrero</b><br>Aguanta más que nadie: su sello roto le da un escudo cuando la vida baja de la mitad.<br><img src="docs/guia/objetos/SUB_BERSERKER.png" alt="" width="18"> Frenético &nbsp;<img src="docs/guia/objetos/SUB_GLADIATOR.png" alt="" width="18"> Gladiador &nbsp;<img src="docs/guia/objetos/SUB_KNIGHT.png" alt="" width="18"> Caballero</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/heroes/mage.gif" alt="Mago" width="80"><b>Mago</b><br>Lleva un bastón al que puede pasarle el poder de cualquier varita.<br><img src="docs/guia/objetos/SUB_BATTLEMAGE.png" alt="" width="18"> Mago de batalla &nbsp;<img src="docs/guia/objetos/SUB_WARLOCK.png" alt="" width="18"> Brujo &nbsp;<img src="docs/guia/objetos/SUB_SCRIBE.png" alt="" width="18"> Escriba</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/heroes/rogue.gif" alt="Pícaro" width="80"><b>Pícaro</b><br>Se vuelve invisible con su manto de sombras y descubre trampas desde más lejos.<br><img src="docs/guia/objetos/SUB_ASSASSIN.png" alt="" width="18"> Asesino &nbsp;<img src="docs/guia/objetos/SUB_FREERUNNER.png" alt="" width="18"> Acróbata &nbsp;<img src="docs/guia/objetos/SUB_CRAWLER.png" alt="" width="18"> Furtivo</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/heroes/huntress.gif" alt="Cazadora" width="80"><b>Cazadora</b><br>Dispara un arco de flechas infinitas y cruza la hierba sin pisarla.<br><img src="docs/guia/objetos/SUB_SNIPER.png" alt="" width="18"> Francotiradora &nbsp;<img src="docs/guia/objetos/SUB_WARDEN.png" alt="" width="18"> Guardabosques &nbsp;<img src="docs/guia/objetos/SUB_CHASER.png" alt="" width="18"> Perseguidora</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/heroes/duelist.gif" alt="Duelista" width="80"><b>Duelista</b><br>Saca una habilidad especial distinta de cada arma del juego. La Campeona lleva dos armas y las usa a la vez en su golpe doble.<br><img src="docs/guia/objetos/SUB_CHAMPION.png" alt="" width="18"> Campeona &nbsp;<img src="docs/guia/objetos/SUB_MONK.png" alt="" width="18"> Monje</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/heroes/cleric.gif" alt="Clérigo" width="80"><b>Clérigo</b><br>Lanza hechizos con su tomo sagrado y aprende más con sus talentos.<br><img src="docs/guia/objetos/SUB_PRIEST.png" alt="" width="18"> Sacerdote &nbsp;<img src="docs/guia/objetos/SUB_PALADIN.png" alt="" width="18"> Paladín</td>
</tr>
</table>

### Los que llegaron por la encrucijada

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/heroes/sorceress.gif" alt="Hechicera" width="80"><b>Hechicera</b><br>Destila semillas en pociones con su matraz y envenena con su bastón. <i>Darkest PD.</i><br><img src="docs/guia/objetos/SUB_ASTROLOGER.png" alt="" width="18"> Astróloga &nbsp;<img src="docs/guia/objetos/SUB_WITCH.png" alt="" width="18"> Bruja</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/heroes/exile.gif" alt="Exiliado" width="80"><b>Exiliado</b><br>Lucha con lanza a dos casillas. Su calabaza cura y emborracha: pega más fuerte, apunta peor. <i>Darkest PD.</i><br><img src="docs/guia/objetos/SUB_LANCER.png" alt="" width="18"> Lancero &nbsp;<img src="docs/guia/objetos/SUB_DRUNKARD.png" alt="" width="18"> Borracho</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/heroes/necromancer.gif" alt="Nigromante" width="80"><b>Nigromante</b><br>Levanta esqueletos con su grimorio, que se recarga con cada muerte. <i>Remixed.</i><br><img src="docs/guia/objetos/SUB_LICH.png" alt="" width="18"> Liche &nbsp;<img src="docs/guia/objetos/SUB_BONELORD.png" alt="" width="18"> Señor de los huesos</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/heroes/elf.gif" alt="Elfo" width="80"><b>Elfo</b><br>Arco élfico, puntería y paso libre entre la hierba. <i>Remixed.</i><br><img src="docs/guia/objetos/SUB_SCOUT.png" alt="" width="18"> Explorador &nbsp;<img src="docs/guia/objetos/SUB_SHAMAN.png" alt="" width="18"> Chamán</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/heroes/gnoll.gif" alt="Gnoll" width="80"><b>Gnoll</b><br>Sin armadura: piel gruesa, un tomahawk y un cuerno que asusta y enfurece. <i>Remixed.</i><br><img src="docs/guia/objetos/SUB_GUARDIAN.png" alt="" width="18"> Guardián &nbsp;<img src="docs/guia/objetos/SUB_WITCHDOCTOR.png" alt="" width="18"> Chamán gnoll</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/heroes/doctor.gif" alt="Doctor" width="80"><b>Doctor</b><br>Con su maletín cura, quita venenos o duerme a un enemigo. <i>Remixed.</i><br><img src="docs/guia/objetos/SUB_SURGEON.png" alt="" width="18"> Cirujano &nbsp;<img src="docs/guia/objetos/SUB_PLAGUE_DOCTOR.png" alt="" width="18"> Doctor de la peste</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/heroes/high_priest.gif" alt="Sacerdote" width="80"><b>Sacerdote</b><br>Su relicario lo bendice y quema a muertos vivientes y demonios. <i>Remixed.</i><br><img src="docs/guia/objetos/SUB_EXORCIST.png" alt="" width="18"> Exorcista &nbsp;<img src="docs/guia/objetos/SUB_ORACLE.png" alt="" width="18"> Oráculo</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/heroes/conjurer.gif" alt="Conjurador" width="80"><b>Conjurador</b><br>Deja que peleen otros: más invocaciones y mejores bastones para llamarlas. <i>Summoning PD.</i><br><img src="docs/guia/objetos/SUB_REAVER.png" alt="" width="18"> Saqueador de almas &nbsp;<img src="docs/guia/objetos/SUB_OCCULTIST.png" alt="" width="18"> Ocultista</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/heroes/rat_king.gif" alt="Rey Rata" width="80"><b>Rey Rata</b><br>El modo fácil: juega con las seis clases originales a la vez. <i>RKPD2.</i><br><img src="docs/guia/objetos/SUB_KING.png" alt="" width="18"> Corona</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/heroes/time_shifter.gif" alt="Cronomante" width="80"><b>Cronomante</b><br>Un relojero que frena y rebobina el tiempo. Las armas se deshacen en sus manos y le dejan arena. <i>Inspirado en Wakfu.</i><br><img src="docs/guia/objetos/SUB_TIMEBINDER.png" alt="" width="18"> Atatiempos &nbsp;<img src="docs/guia/objetos/SUB_SWIFTHAND.png" alt="" width="18"> Segundero</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/heroes/devourer.gif" alt="Devorador" width="80"><b>Devorador</b><br>Se come a los enemigos que derrota, gana salud y domina sus poderes. Empieza débil y crece sin límite.<br><img src="docs/guia/objetos/SUB_CHIMERA.png" alt="" width="18"> Quimera &nbsp;<img src="docs/guia/objetos/SUB_GLUTTON.png" alt="" width="18"> Glotón</td>
<td width="50%"></td>
</tr>
</table>

**Cómo jugar con el Devorador**

- Los enemigos dejan <img src="docs/guia/objetos/Remains.png" alt="" width="18"> **restos** durante 10 turnos. Písalos para comer: tarda 2 turnos.
  Los invocados y los que caen al vacío no dejan nada, y los restos de los jefes no se pudren.
- Cada **especie nueva** da 2 de salud máxima, y repetirla da cada vez menos (1/2, 1/3, 1/4...). Un jefe da 5. A cambio empieza con 15
  de salud y gana 4 por nivel en vez de 5.
- Cada familia de enemigos tiene un **rasgo**, y una sola comida no basta: despierta con **2 comidas**, crece con **4** y se domina con
  **7**. Las de minijefes cuentan doble. El cangrejo bloquea daño, el murciélago cura al golpear, el ladrón roba, los elementales de fuego te
  hacen inmune a las llamas... Son 28. Todos funcionan **solos**, sin botones: solo los jefes enseñan
  poderes que se usan.
- El rasgo del **gnoll** es el oído: un anillo marca los pasos de los enemigos que no ves, a 5, 8 y 12 casillas según su nivel. No dice quién
  es, y los que vuelan o están quietos no hacen ruido.
- Solo funcionan **4 rasgos** a la vez. Cuando uno despierta o crece y no cabe, eliges cuál le deja el sitio. Las comidas nunca se olvidan. Toca
  tu **estómago** para ver cuántas le faltan a cada uno.
- Cada **jefe** que te comes te enseña un poder para siempre, con su descanso: la descarga del DM-300, los esqueletos del Rey Enano, el rayo
  de Yog... Son 14.
- Los restos verdes <img src="docs/guia/objetos/RemainsBad.png" alt="" width="18"> están **malos** y te envenenan, pero también cuentan.
- Le da hambre un 50 % más rápido y la comida normal le llena la mitad: necesita cazar.
- La **Quimera** tiene 6 rasgos a la vez y diez parejas se mezclan: murciélago y fuego, por ejemplo, curan un 75 % más al golpear a enemigos en llamas.
  El **Glotón** solo tiene 3, pero cuando un golpe deja a un enemigo con un 25 % de salud o menos se lo traga vivo él solo, una vez cada 30 turnos,
  y crece con cada comida: hasta un 30 % más de daño.

**Cómo jugar con el Cronomante**

- Su **Minutero** no se gasta nunca y alterna un golpe flojo (tic, 75 %) y uno fuerte (tac, 150 %). Si el próximo es un tac, el
  acero oscuro del Minutero se enciende en azul y el reloj de tus efectos se pone dorado.
- El Minutero **no sube de grado con tu nivel**: con «Adelantar» renuncias a mejoras para subirlo (+2 para el grado 2, +3 para el 3, +4 para
  el 4 y +5 para el 5). Conserva su encantamiento, y la ventana te enseña el daño antes y después.
- El número junto al reloj azul de tus efectos son las **horas** que te quedan. También sale en Lentitud, en los accesos rápidos.
- Cualquier otra arma pega un 25 % más fuerte, pero dura unos 40 golpes y no se repara. Al deshacerse deja **arena**, y mucha más si
  tenía mejoras. Romperla antes de tiempo da la mitad.
- Al **lanzar** un arma atraviesas a los enemigos en línea y apareces donde se detiene, hasta a 6 casillas: te
  deshaces en arena dorada y te vuelves a formar allí. El arma se gasta mucho; con el Minutero cuesta 2 horas. Con «Solo lanzar» se lanza sin seguirla.
- **Nunca da golpes críticos**, con ningún arma: no cree en la suerte, se labra su propia hora. Sí puede atacar por sorpresa. La
  _Hacha de Thonoth_ y el último rango de la maestría de puños no le dan su golpe extra.
- **Lentitud** cuesta 3 horas y **Rebobinar**, 8: vuelves adonde estabas hace 5 turnos, con hasta media vida recuperada
  y la arena corriendo hacia atrás.
- La arena devuelve horas, da cuerda al Minutero (+1 cada vez, por 8, 12, 16… granos) y llena o mejora el reloj de arena del tiempo. Si la mazmorra no
  te da ninguno, puedes construirlo. Mientras el tiempo está parado, tus golpes no lo ponen en marcha y todos son tacs.

### Estilos de combate

Cada clase tiene un ataque especial. Prepáralo con el botón que está sobre la barra de objetos y lo usará tu siguiente
ataque normal, flecha o hechizo. Después se recarga: el número del botón dice cuántos turnos faltan. Si fallas o no se
cumple lo que pide, no se gasta. Mantén pulsado el botón para ver el tuyo o para que se prepare solo.

| Clase | Estilo | Qué hace | Recarga |
|---|---|---|---|
| Guerrero | Golpe cargado | Gasta un turno en prepararse; el golpe hace 175 % y empuja 2 casillas | 15 |
| Mago | Sobrecarga | El hechizo gasta una carga más y es cerca de un 50 % más fuerte | 15 |
| Pícaro | Golpe y retirada | Golpea al 70 % y retrocede una casilla en el mismo turno | 10 |
| Cazadora | Disparo doble | Una segunda flecha al 50 % contra otro enemigo cercano | 10 |
| Duelista | Golpe doble | Un segundo golpe al 30 %; el de la Campeona es con su otra arma, al 50 % | 6 |
| Clérigo | Golpe consagrado | Golpea al 75 % y cura al más herido entre él y sus aliados | 15 |
| Hechicera | Estallido de veneno | Golpea al 75 % y el veneno del enemigo hace de golpe el daño que le quedaba | 12 |
| Exiliado | Barrido | Golpea al 80 %, y al 50 % a todos los demás a su alcance | 12 |
| Nigromante | Golpe de huesos | Golpea al 160 %, pero un esqueleto suyo pierde un 25 % de vida | 12 |
| Elfo | Flecha perforante | La flecha sigue y hace 60 % a los que estén detrás en línea | 10 |
| Gnoll | Golpe temerario | Golpea al 150 %, pero recibe un 33 % más de daño durante 3 turnos | 12 |
| Doctor | Corte preciso | Golpea al 75 % y debilita al enemigo 5 turnos | 12 |
| Sacerdote | Golpe deslumbrante | Golpea al 75 % y aturde al enemigo y a los que tenga al lado | 15 |
| Conjurador | Golpe de mando | Golpea al 75 % y dos aliados junto al enemigo lo golpean también | 15 |
| Cronomante | Segundo robado | Un golpe normal que no gasta tiempo | 10 |
| Devorador | Gran mordisco | 25 % menos de daño, te cura un poco y te quita algo de hambre | 12 |
| Rey Rata | El que elija | Uno de los seis primeros; se cambia manteniendo pulsado el botón | |

Al empezar, un paquete en la mochila te deja elegir uno de tres objetos pensados para tu héroe.

## El descenso

Son 51 pisos. Entre cada región de SPD hay una nueva, con sus enemigos, su tienda y su jefe. Los jefes de las regiones
nuevas no cierran la sala: puedes esquivarlos y bajar corriendo, pero te pierdes su premio, que es elegir una varita, un
anillo o un artefacto.

| Pisos | Región | Jefe | Vida |
|:---:|---|---|:---:|
| 1-5 | [Alcantarillas](#alcantarillas) | <img src="docs/guia/enemigos/Goo.gif" alt="Gú" width="48"> Gú | 100 |
| 6-10 | [Nido de arañas](#nido-de-arañas) · <b>nueva</b> | <img src="docs/guia/enemigos/SpiderQueen.gif" alt="Reina Araña" width="48"> Reina Araña | 240 |
| 11-15 | [Prisión](#prisión) | <img src="docs/guia/enemigos/Tengu.gif" alt="Tengu" width="48"> Tengu | 270 |
| 16-20 | [Profundidades de tierra](#profundidades-de-tierra) · <b>nueva</b> | <img src="docs/guia/enemigos/PrimalGolem.gif" alt="Gólem Primordial" width="48"> Gólem Primordial | 525 |
| 21-25 | [Cuevas](#cuevas) | <img src="docs/guia/enemigos/DM300.gif" alt="DM-300" width="48"> DM-300 | 390 |
| 26-30 | [Ruinas heladas](#ruinas-heladas) · <b>nueva</b> | <img src="docs/guia/enemigos/IceGuardian.gif" alt="Guardián de Hielo" width="48"> Guardián de Hielo | 868 |
| 31-35 | [Ciudad enana](#ciudad-enana) | <img src="docs/guia/enemigos/DwarfKing.gif" alt="Rey de los Enanos" width="48"> Rey de los Enanos | 420 |
| 36-40 | [Necrópolis](#necrópolis) · <b>nueva</b> | <img src="docs/guia/enemigos/Lich.gif" alt="Liche" width="48"> Liche | 988 |
| 41-45 | [Salas demoníacas](#salas-demoníacas) | <img src="docs/guia/enemigos/YogDzewa.gif" alt="Yog-Dzewa" width="48"> Yog-Dzewa | 1500 |
| 46-50 | [Entrañas de Yog](#entrañas-de-yog) · <b>nueva</b> | <img src="docs/guia/enemigos/YogsHeart.gif" alt="Corazón de Yog" width="48"> Corazón de Yog | 1650 |
| 51 | El Amuleto de Yendor | <img src="docs/guia/objetos/Amulet.png" alt="Amuleto" width="48"> | |
| 52 en adelante | [El Abismo](#el-abismo) · <b>nueva</b> | <img src="docs/guia/enemigos/AbyssNightmare.gif" alt="Pesadilla abisal" width="48"> Pesadilla abisal, cada 5 pisos | 520 o más |

Desde el piso 11, los enemigos comunes tienen entre un 25 % y un 70 % más de vida, daño, precisión, evasión y armadura
según la región, porque tú también llegas mucho mejor equipado. La vida que ves en las tablas de enemigos es la básica,
sin ese aumento. Los jefes y los rivales también son más fuertes desde ese piso, entre un 10 % y un 50 %, y su vida ya lo
incluye.

No hay tope de nivel, pero los enemigos que se te quedan pequeños se endurecen, hasta un 60 %. Las partidas empezadas
antes de que existieran las regiones nuevas siguen con los 26 pisos de SPD.

### Excavados en la roca

Los pisos parecen estar bajo tierra, y cada región tiene sus propias paredes: ladrillo gastado en las alcantarillas, raíces y
capullos en el Nido de arañas, roca apuntalada con tablones en las cuevas, vigas y yeso en la ciudad enana. Aquí y allá una pared tiene un hueco con una roca musgosa, una estatua o un pozo por el
que puedes saltar al piso siguiente, una cascada fina cae a un charco y el musgo crece al pie de los muros. Nada de esto
cierra el paso. Se apaga en "Contenido nuevo", en Pisos.

<table>
<tr>
<td width="50%" valign="top"><img src="docs/guia/regiones/nest.png" alt="Un nido de las cuevas, con una cascada" width="100%"><br><b>Nidos</b><br>En las cuevas, a veces hay una sala redonda con un cuenco de huesos rodeado de paja alta.</td>
<td width="50%" valign="top"><img src="docs/guia/regiones/citadel.png" alt="Una fortaleza de la ciudad enana, con su foso y sus puentes" width="100%"><br><b>Fortalezas</b><br>En la ciudad enana, a veces hay un patio con foso, puentes y un salón. En medio hay una <a href="#objetos-que-se-unen">cámara sellada con escarcha</a>.</td>
</tr>
</table>

### Alcantarillas

<sub>Pisos 1-5 · Jefe: Gú</sub>

<img src="docs/guia/regiones/sewers.gif" alt="Alcantarillas: el héroe rodeado de los enemigos de la región" width="100%">

Agua, hierba y bichos que todavía perdonan errores. Buen sitio para conocer a la Domadora y conseguir una mascota.

<details>
<summary><b>Enemigos de alcantarillas</b></summary>
<br>

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Rat.gif" alt="Rata marsupial" width="72"><b>Rata marsupial</b> · 8 de vida<br>Débil sola, molesta en grupo.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Snake.gif" alt="Serpiente" width="72"><b>Serpiente</b> · 4 de vida<br>Esquiva casi todo. Atácala por sorpresa o con magia. Débil al frío.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Gnoll.gif" alt="Gnoll explorador" width="72"><b>Gnoll explorador</b> · 12 de vida<br>El soldado raso de la tribu.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Swarm.gif" alt="Enjambre de moscas" width="72"><b>Enjambre de moscas</b> · 50 de vida<br>Se divide con cada golpe. Pelea en un pasillo o quémalo.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Crab.gif" alt="Cangrejo" width="72"><b>Cangrejo</b> · 15 de vida<br>Rápido y con caparazón duro. Débil a la electricidad.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Slime.gif" alt="Slime" width="72"><b>Slime</b> · 20 de vida<br>Los golpes muy fuertes le hacen poco. Débil al fuego.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/MudSlug.gif" alt="Babosa de lodo" width="72"><b>Babosa de lodo</b> · 16 de vida<br>Deja un rastro de lodo que te frena. Débil al fuego.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Leech.gif" alt="Sanguijuela" width="72"><b>Sanguijuela</b> · 12 de vida<br>Si te muerde en el agua, se queda pegada. Sal del agua.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/GnollSlinger.gif" alt="Gnoll hondero" width="72"><b>Gnoll hondero</b> · 12 de vida<br>Lanza piedras desde lejos. Acércate mientras recarga.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Goo.gif" alt="Gú" width="72"><b>Gú</b> · 100 de vida<br>Cuando se hincha, aléjate: el golpe siguiente es enorme. Se cura en el agua. Débil al fuego.</td>
</tr>
</table>

</details>

### Nido de arañas

<sub>Pisos 6-10 · región nueva · Jefe: Reina Araña</sub>

<img src="docs/guia/regiones/spiders.gif" alt="Nido de arañas: el héroe rodeado de los enemigos de la región" width="100%">

Todo es veneno y telaraña. Las telas se queman, y las arañas no se quedan pegadas en ellas.

<details>
<summary><b>Enemigos de nido de arañas</b></summary>
<br>

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/SpiderServant.gif" alt="Araña del nido" width="72"><b>Araña del nido</b> · 24 de vida<br>Rápida, y su mordisco puede envenenar.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/SpiderEgg.gif" alt="Saco de huevos" width="72"><b>Saco de huevos</b> · 14 de vida<br>Rómpelo pronto: van naciendo arañas mientras estés cerca.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/SpiderGuard.gif" alt="Guardiana del nido" width="72"><b>Guardiana del nido</b> · 34 de vida<br>Como la obrera, con más caparazón.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/SpiderBomber.gif" alt="Araña hinchada" width="72"><b>Araña hinchada</b> · 8 de vida<br>Corre hacia ti y revienta en veneno. Mátala de lejos.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/SpiderMind.gif" alt="Tejedora" width="72"><b>Tejedora</b> · 16 de vida<br>Guarda distancia y escupe telas que te inmovilizan.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/SpiderElite.gif" alt="Cazadora roja" width="72"><b>Cazadora roja</b> · 50 de vida<br>Poco común y muy peligrosa: tela, y luego veneno fuerte.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/SpiderQueen.gif" alt="Reina Araña" width="72"><b>Reina Araña</b> · 240 de vida<br>Pone huevos sin parar. Rompe los sacos o la sala se llena.</td>
</tr>
</table>

</details>

### Prisión

<sub>Pisos 11-15 · Jefe: Tengu</sub>

<img src="docs/guia/regiones/prison.gif" alt="Prisión: el héroe rodeado de los enemigos de la región" width="100%">

Presos, guardias y experimentos. Aquí empiezan los ataques a distancia.

<details>
<summary><b>Enemigos de prisión</b></summary>
<br>

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Skeleton.gif" alt="Esqueleto" width="72"><b>Esqueleto</b> · 25 de vida<br>Sus huesos estallan al morir. No lo remates con poca vida.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Thief.gif" alt="Ladrón loco" width="72"><b>Ladrón loco</b> · 20 de vida<br>Te roba y huye. Córtale el paso.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/DM100.gif" alt="DM-100" width="72"><b>DM-100</b> · 20 de vida<br>Dispara rayos. No lo esperes metido en el agua.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Guard.gif" alt="Guardia de prisión" width="72"><b>Guardia de prisión</b> · 40 de vida<br>Te atrae con cadenas. Débil a la electricidad.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Necromancer.gif" alt="Nigromante" width="72"><b>Nigromante</b> · 40 de vida<br>Mata al mago y su esqueleto cae con él.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/MadAlchemist.gif" alt="Alquimista loco" width="72"><b>Alquimista loco</b> · 30 de vida<br>Lanza frascos de gas. El fuego hace estallar los que lleva.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/GuardDog.gif" alt="Perro guardián" width="72"><b>Perro guardián</b> · 30 de vida<br>Sigue tu olor y su ladrido despierta a todos. Débil al gas.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/SkeletonArcher.gif" alt="Esqueleto arquero" width="72"><b>Esqueleto arquero</b> · 25 de vida<br>Dispara cada cuatro turnos y espera quieto entre flechas.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Tengu.gif" alt="Tengu" width="72"><b>Tengu</b> · 200 de vida<br>Se teletransporta y llena la sala de trampas. Muévete siempre.</td>
</tr>
</table>

</details>

### Profundidades de tierra

<sub>Pisos 16-20 · región nueva · Jefe: Gólem Primordial</sub>

<img src="docs/guia/regiones/earth.gif" alt="Profundidades de tierra: el héroe rodeado de los enemigos de la región" width="100%">

Roca viva, lenta y muy dura. Casi todo aquí aguanta mucho y corre poco.

<details>
<summary><b>Enemigos de profundidades de tierra</b></summary>
<br>

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/RockSnail.gif" alt="Caracol de roca" width="72"><b>Caracol de roca</b> · 34 de vida<br>Cuesta herirlo, pero puedes irte andando.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/EarthSpirit.gif" alt="Espíritu de tierra" width="72"><b>Espíritu de tierra</b> · 42 de vida<br>Sus golpes pueden dejarte lisiado.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/DeepSnail.gif" alt="Caracol profundo" width="72"><b>Caracol profundo</b> · 40 de vida<br>Otra concha durísima, con mordisco que lisia.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/CrystalSentry.gif" alt="Centinela de cristal" width="72"><b>Centinela de cristal</b> · 22 de vida<br>No se mueve, pero dispara a todo lo que ve. Rodéala.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/BurrowWorm.gif" alt="Gusano excavador" width="72"><b>Gusano excavador</b> · 48 de vida<br>Si te alejas, sale del suelo a tu lado.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/MagmaElemental.gif" alt="Elemental de magma" width="72"><b>Elemental de magma</b> · 110 de vida<br>Poco común. Te prende fuego y estalla en llamas al morir.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/PrimalGolem.gif" alt="Gólem Primordial" width="72"><b>Gólem Primordial</b> · 420 de vida<br>Lento y acorazado. Su pisotón lisia, y herido llama refuerzos.</td>
</tr>
</table>

</details>

### Cuevas

<sub>Pisos 21-25 · Jefe: DM-300</sub>

<img src="docs/guia/regiones/caves.gif" alt="Cuevas: el héroe rodeado de los enemigos de la región" width="100%">

Gnolls, máquinas enanas y abismos. El herrero troll trabaja por aquí.

<details>
<summary><b>Enemigos de cuevas</b></summary>
<br>

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Bat.gif" alt="Murciélago vampiro" width="72"><b>Murciélago vampiro</b> · 30 de vida<br>Rápido, y se cura con cada mordisco.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Brute.gif" alt="Gnoll fiero" width="72"><b>Gnoll fiero</b> · 40 de vida<br>Al borde de la muerte entra en furia. Aléjate y espera.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Shaman_RedShaman.gif" alt="Gnoll chamán" width="72"><b>Gnoll chamán</b> · 35 de vida<br>El color de la máscara dice qué maldición lanza.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Spinner.gif" alt="Rueda cuevas" width="72"><b>Rueda cuevas</b> · 50 de vida<br>Te atrapa con telaraña y espera a que el veneno trabaje. Débil al fuego.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/DM200.gif" alt="DM-200" width="72"><b>DM-200</b> · 80 de vida<br>Lento y pesado, suelta gas tóxico. Débil a la electricidad.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/MinerMole.gif" alt="Topo minero" width="72"><b>Topo minero</b> · 42 de vida<br>Cava a través de la roca. Débil al gas.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/BruteThrower.gif" alt="Bruto con boleadoras" width="72"><b>Bruto con boleadoras</b> · 40 de vida<br>Te enreda las piernas desde lejos y luego carga.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/DM300.gif" alt="DM-300" width="72"><b>DM-300</b> · 300 de vida<br>Suelta gas y derrumba el techo. Débil a la electricidad.</td>
</tr>
</table>

</details>

### Ruinas heladas

<sub>Pisos 26-30 · región nueva · Jefe: Guardián de Hielo</sub>

<img src="docs/guia/regiones/ice.gif" alt="Ruinas heladas: el héroe rodeado de los enemigos de la región" width="100%">

El frío te hace lento y el hielo te hace resbalar. Lleva fuego.

<details>
<summary><b>Enemigos de las ruinas heladas</b></summary>
<br>

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/FrostKobold.gif" alt="Kóbold de escarcha" width="72"><b>Kóbold de escarcha</b> · 68 de vida<br>Su lanza te enfría con cada golpe.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/ColdSpirit.gif" alt="Espíritu del frío" width="72"><b>Espíritu del frío</b> · 50 de vida<br>Vuela y es rápido. El fuego lo destroza.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/BlizzardSpirit.gif" alt="Espíritu de ventisca" width="72"><b>Espíritu de ventisca</b> · 40 de vida<br>Te empuja hacia atrás y te enfría. Cae pronto.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/KoboldIcemancer.gif" alt="Kóbold criomante" width="72"><b>Kóbold criomante</b> · 55 de vida<br>Lanza esquirlas de hielo. Rompe la línea de visión.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/IceElemental.gif" alt="Elemental de hielo" width="72"><b>Elemental de hielo</b> · 95 de vida<br>Pega fuerte y puede congelarte del todo.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/IceGuardian.gif" alt="Guardián de Hielo" width="72"><b>Guardián de Hielo</b> · 620 de vida<br>Lanza oleadas de escarcha y alza elementales al debilitarse.</td>
</tr>
</table>

</details>

### Ciudad enana

<sub>Pisos 31-35 · Jefe: Rey de los Enanos</sub>

<img src="docs/guia/regiones/city.gif" alt="Ciudad enana: el héroe rodeado de los enemigos de la región" width="100%">

Magia enana en cada esquina. Hay enemigos que parecen estatuas y estatuas que solo son estatuas.

<details>
<summary><b>Enemigos de ciudad enana</b></summary>
<br>

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Ghoul.gif" alt="Enano necrófago" width="72"><b>Enano necrófago</b> · 45 de vida<br>Van en parejas: si dejas uno en pie, levanta al otro.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Elemental_FireElemental.gif" alt="Elemental de fuego" width="72"><b>Elemental de fuego</b> · 60 de vida<br>Te prende fuego. Débil al frío; el agua te salva.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Warlock.gif" alt="Enano brujo" width="72"><b>Enano brujo</b> · 70 de vida<br>Sus rayos degradan tu equipo un rato.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Monk.gif" alt="Enano monje" width="72"><b>Enano monje</b> · 70 de vida<br>Golpea muy rápido y a veces para todos tus golpes.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Golem.gif" alt="Golem" width="72"><b>Golem</b> · 120 de vida<br>Duro como un jefe pequeño. Débil a la electricidad.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Gargoyle.gif" alt="Gárgola" width="72"><b>Gárgola</b> · 75 de vida<br>Es piedra hasta que te acercas, y vuelve a serlo para curarse.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/CourtMage.gif" alt="Mago de la corte" width="72"><b>Mago de la corte</b> · 60 de vida<br>Protege a los demás con escudos. Ve primero a por él.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/MonkShuriken.gif" alt="Monje de shuriken" width="72"><b>Monje de shuriken</b> · 70 de vida<br>Lanza estrellas mientras se acerca.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/DwarfKing.gif" alt="Rey de los Enanos" width="72"><b>Rey de los Enanos</b> · 300 de vida<br>Pelea por fases y llama a su ejército desde los pedestales.</td>
</tr>
</table>

</details>

### Necrópolis

<sub>Pisos 36-40 · región nueva · Jefe: Liche</sub>

<img src="docs/guia/regiones/necro.gif" alt="Necrópolis: el héroe rodeado de los enemigos de la región" width="100%">

Los muertos no se quedan muertos. El fuego sí los detiene.

<details>
<summary><b>Enemigos de necrópolis</b></summary>
<br>

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Zombie.gif" alt="Enano zombi" width="72"><b>Enano zombi</b> · 90 de vida<br>Se levanta una vez más si no lo quemas.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/EnslavedSoul.gif" alt="Alma atada" width="72"><b>Alma atada</b> · 60 de vida<br>Su contacto te maldice.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/SkeletonWarrior.gif" alt="Guerrero esqueleto" width="72"><b>Guerrero esqueleto</b> · 80 de vida<br>Pega fuerte y cuesta romperlo.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Deathling.gif" alt="Almita" width="72"><b>Almita</b> · 30 de vida<br>Débil y rápida. Nunca viene sola.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/ExplodingSkull.gif" alt="Calavera maldita" width="72"><b>Calavera maldita</b> · 20 de vida<br>Vuela hacia ti y revienta.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/DeathKnight.gif" alt="Caballero de la muerte" width="72"><b>Caballero de la muerte</b> · 105 de vida<br>Se cura con las heridas que te hace.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/ZombieGnoll.gif" alt="Gnoll putrefacto" width="72"><b>Gnoll putrefacto</b> · 125 de vida<br>Te debilita, y también se levanta si no lo quemas.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Lich.gif" alt="Liche" width="72"><b>Liche</b> · 760 de vida<br>No muere mientras su Vasija de Almas siga en pie.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/JarOfSouls.gif" alt="Vasija de Almas" width="72"><b>Vasija de Almas</b> · 140 de vida<br>Escondida en el mismo piso. Rómpela antes de pelear con el Liche.</td>
</tr>
</table>

</details>

### Salas demoníacas

<sub>Pisos 41-45 · Jefe: Yog-Dzewa</sub>

<img src="docs/guia/regiones/halls.gif" alt="Salas demoníacas: el héroe rodeado de los enemigos de la región" width="100%">

Lava, hongos y demonios. Prepárate antes de entrar: hay poca comida y todo pega fuerte.

<details>
<summary><b>Enemigos de salas demoníacas</b></summary>
<br>

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Succubus.gif" alt="Súcubo" width="72"><b>Súcubo</b> · 80 de vida<br>Te encanta para que no puedas atacarla.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Eye.gif" alt="Ojo del mal" width="72"><b>Ojo del mal</b> · 100 de vida<br>Carga un rayo mortal. Sal de su línea cuando brille.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Scorpio.gif" alt="Escorpión" width="72"><b>Escorpión</b> · 110 de vida<br>Dispara desde muy lejos. Acércate por esquinas. Débil al frío.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/RipperDemon.gif" alt="Demonio destripador" width="72"><b>Demonio destripador</b> · 60 de vida<br>Salta sobre ti desde lejos y golpea rápido.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/SoulEater.gif" alt="Devorador de almas" width="72"><b>Devorador de almas</b> · 70 de vida<br>Se traga objetos y almas, y crece con cada una.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/YogDzewa.gif" alt="Yog-Dzewa" width="72"><b>Yog-Dzewa</b> · 1000 de vida<br>Un dios antiguo. No recibe daño mientras vivan sus puños.</td>
</tr>
</table>

</details>

### Entrañas de Yog

<sub>Pisos 46-50 · región nueva · Jefe: Corazón de Yog</sub>

<img src="docs/guia/regiones/guts.gif" alt="Entrañas de Yog: el héroe rodeado de los enemigos de la región" width="100%">

Has matado al dios, pero sigues dentro de él.

<details>
<summary><b>Enemigos de entrañas de Yog</b></summary>
<br>

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/YogsTeeth.gif" alt="Fauces voraces" width="72"><b>Fauces voraces</b> · 160 de vida<br>Sus mordiscos te hacen sangrar.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Nightmare.gif" alt="Pesadilla" width="72"><b>Pesadilla</b> · 135 de vida<br>A veces su golpe te llena de terror.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/SpiritOfPain.gif" alt="Espíritu del dolor" width="72"><b>Espíritu del dolor</b> · 95 de vida<br>Se cura con cada golpe que acierta.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/GutWraith.gif" alt="Espectro devorado" width="72"><b>Espectro devorado</b> · 70 de vida<br>Parpadea y es muy difícil de golpear.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/DreadKnight.gif" alt="Caballero del terror" width="72"><b>Caballero del terror</b> · 150 de vida<br>Rompe tu defensa a golpes.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/YogsBrain.gif" alt="Cerebro flotante" width="72"><b>Cerebro flotante</b> · 110 de vida<br>Sus descargas te aturden.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/YogsEye.gif" alt="Ojo de carne" width="72"><b>Ojo de carne</b> · 120 de vida<br>No se mueve, pero quema desde lejos.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/RottingFist.gif" alt="Puño podrido" width="72"><b>Puño podrido</b> · 260 de vida<br>Poco común. Se cura deprisa y te cubre de limo cáustico.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/BurningFist.gif" alt="Puño ardiente" width="72"><b>Puño ardiente</b> · 220 de vida<br>Poco común. Lanza fuego desde lejos.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/YogsHeart.gif" alt="Corazón de Yog" width="72"><b>Corazón de Yog</b> · 1500 de vida<br>No se mueve, pero cada latido daña lo que tiene cerca.</td>
</tr>
</table>

</details>

De noche sale además el gusano luminoso, que envenena y revienta en gas. En algunos pisos hay guardias de varitas:
no se mueven, y disparan a quien se acerque.

## Caminos alternos

En el segundo piso de cada región de SPD hay una entrada cerrada. Si la abres, bajas por dos pisos distintos y más
difíciles, y sales en el piso del jefe. Cada zona tiene su minijefe y su propia misión, y siempre puedes volver atrás y
seguir por el camino normal.

<table>
<tr><td width="52%"><img src="docs/guia/caminos/cisterns.png" alt="Cisternas inundadas" width="100%"></td><td valign="top"><b>Cisternas inundadas</b><br><b>Entrada:</b> Piso 2. Un enemigo dorado del piso lleva la llave.<br><b>Dentro:</b> Corrientes que te frenan y anguilas que electrifican el agua. El glifo de flujo anula las corrientes; el de potencial, el agua electrificada.<br><img src="docs/guia/enemigos/EelMother.gif" alt="Anguila madre" width="48"> <b>Anguila madre</b>, 110 de vida</td></tr>
<tr><td width="52%"><img src="docs/guia/caminos/quarantine.png" alt="Pabellón de cuarentena" width="100%"></td><td valign="top"><b>Pabellón de cuarentena</b><br><b>Entrada:</b> Piso 12. Quema la barricada, o vuélala.<br><b>Dentro:</b> Respiraderos de gas y pacientes que sueltan gas al morir. En cada piso, un panel vigilado cierra los respiraderos para siempre.<br><img src="docs/guia/enemigos/GasKeeper.gif" alt="Guardián de los controles" width="48"> <b>Guardián de los controles</b>, 68 de vida en el piso 13. Cuando el suelo sisee, apártate.<br><img src="docs/guia/enemigos/PlagueDoctor.gif" alt="Médico de la peste" width="48"> <b>Médico de la peste</b>, 150 de vida</td></tr>
<tr><td width="52%"><img src="docs/guia/caminos/volcanic.png" alt="Grietas volcánicas" width="100%"></td><td valign="top"><b>Grietas volcánicas</b><br><b>Entrada:</b> Piso 22. No usa llave: dos explosiones junto al rastrillo, de bomba o de barril. Si gastaste las bombas del piso, aparecen cargas de derribo a tu lado.<br><b>Dentro:</b> Lava, salamandras y murciélagos que te empujan hacia ella. Con inmunidad al fuego, tú y tus aliados caminan sobre la lava. Si no te ha salido el glifo de azufre, la lava no destruye objetos y cada piso te da un elixir para cruzarla.<br><img src="docs/guia/enemigos/MagmaColossus.gif" alt="Coloso de magma" width="48"> <b>Coloso de magma</b>, 220 de vida</td></tr>
<tr><td width="52%"><img src="docs/guia/caminos/cold.png" alt="Cámaras frigoríficas" width="100%"></td><td valign="top"><b>Cámaras frigoríficas</b><br><b>Entrada:</b> Piso 32. Un altar pide el 30 % de tu vida máxima.<br><b>Dentro:</b> Suelo de hielo que te hace resbalar y espectros helados. Con el glifo de flujo no resbalas.<br><img src="docs/guia/enemigos/FrostGuardian.gif" alt="Guardián del frío" width="48"> <b>Guardián del frío</b>, 280 de vida</td></tr>
<tr><td width="52%"><img src="docs/guia/caminos/veil.png" alt="El Velo" width="100%"></td><td valign="top"><b>El Velo</b><br><b>Entrada:</b> Piso 42. Un altar pide un objeto maldito o tres reliquias.<br><b>Dentro:</b> Casi a oscuras. Los braseros son lo único que te protege.<br><img src="docs/guia/enemigos/ShadowLord.gif" alt="Señor de las sombras" width="48"> <b>Señor de las sombras</b>, 320 de vida</td></tr>
</table>

### Templo de acertijos

<img src="docs/guia/pantallas/temple1.png" alt="Una cámara del templo de acertijos" width="200" align="right">

Dos veces por partida, unas escaleras de piedra blanca bajan a un templo opcional con seis cámaras, elegidas entre trece:
laberintos, minas, centinelas, pirañas, tormentas, bloques de piedra y más. Al final eliges una recompensa. **Nunca te
quedas encerrado**: el hilo del templo te lleva a la entrada cuando quieras.

- En las minas, el suelo quemado es seguro.
- En la tormenta, espera sobre una losa seca cuando salten chispas.
- Los centinelas vuelven a cargar si te escondes tras una estatua.
- Si un bloque se atasca, tira del hilo y volverán todos a su sitio.

<br clear="both">

### Rivales

En el piso anterior a cuatro de los jefes de SPD hay una grieta oscura que brilla en rojo: lleva a la guarida de un rival.
Tócala para saber cuál, o búscala en el mapa de rutas. Es opcional y da una recompensa a elegir. Las casillas rojas
avisan de sus ataques fuertes: apártate ese turno.

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/CrivusFruit.gif" alt="Fruto Crivus" width="72"><b>Fruto Crivus</b> · 100 de vida<br>Nada atraviesa su cáscara. Corta sus tentáculos, mejor con fuego.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/DiamondKnight.gif" alt="Caballero Diamante" width="72"><b>Caballero Diamante</b> · 390 de vida<br>Rompe los cristales que lo curan y, al final, su portal.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/DwarfGeneral.gif" alt="General Enano" width="72"><b>General Enano</b> · 490 de vida<br>Mientras su estandarte siga en pie, nada lo hiere. Derríbalo.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Cerberus.gif" alt="Cerbero" width="72"><b>Cerbero</b> · 750 de vida<br>Más rápido que tú. El agua te salva de su fuego.</td>
</tr>
</table>

### Reto de jefes

En la pantalla de héroes, toca el engranaje y luego la calavera para empezar una partida aparte con solo jefes: diecinueve, uno tras otro. Antes
de cada combate hay un campamento con un pozo que cura, una olla y botín, y al ganar eliges una recompensa. Después del
último vuelven más fuertes, hasta que caigas.

### Más desafíos

Desde que ganas una vez, la ventana de desafíos de la pantalla de héroes tiene, bajo los nueve de Shattered, el botón
**Más desafíos**: 23 reglas más, en cuatro grupos (enemigos, combate, objetos, pisos y trampas). Algunos ejemplos: _Horda_
(el doble de enemigos), _Coliseo_ (todos son campeones), _Hidra_ (cada muerte trae dos más), _Techo bajo_ (nada pasa de +3)
o _Regalos de despedida_ (cada enemigo deja una trampa donde muere). Cada uno suma un 10 % a la puntuación y no cuentan para
las medallas de ganar con desafíos. Son ideas de Too Cruel Pixel Dungeon Trials, escritas de nuevo para este juego.

### Cronómetro de speedrun

En _Contenido nuevo_, _Interfaz_, enciende el **cronómetro de speedrun** antes de empezar una partida (viene apagado). Bajo
el menú verás el tiempo real de la partida, con los menús incluidos y sin contar el tiempo con el juego en segundo plano.
Las partidas que ganas así van a su propia tabla, **Victorias más rápidas**, que se abre con el botón amarillo de la pantalla de
clasificación: ahí solo cuenta el tiempo, no los puntos.

### El taller de Papá Noel

Krampus ha encerrado a Papá Noel en su taller y quiere juzgar él a todo el mundo. Es una expedición de _cinco pisos_ con
partida propia, desde el nivel 1 y con el héroe que quieras: en la pantalla de héroes, toca el engranaje y luego la campana.
Del 15 al 31 de diciembre está abierta para todos, y el resto del año desde que vences una vez al jefe de las alcantarillas.

<p>
<img src="docs/guia/pantallas/taller-menu.png" alt="La ventana del taller, con lo que desbloquea" width="24%">
<img src="docs/guia/pantallas/taller-fabrica.png" alt="Las cintas de la fábrica llevan regalos y bombas" width="24%">
<img src="docs/guia/pantallas/taller-krampus.png" alt="Krampus marca la línea por la que lanzará su cadena" width="24%">
<img src="docs/guia/pantallas/aspectos.png" alt="Los aspectos de héroe" width="24%">
</p>

1. **El bosque nevado.** El hielo te hace resbalar y los enemigos dejan huellas en la nieve.
2. **La sala del correo.** Cada montón de cartas te habla de un enemigo, y desde entonces le haces un 20% más de daño.
3. **La fábrica de juguetes.** Las cintas llevan regalos, y bombas que estallan un turno después de que te acerques.
4. **La carbonera.** Está a oscuras: enciende las estufas para ver.
5. **La sala de la campana.** Krampus, que lucha en tres partes.

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Workshop_Snowman.gif" alt="Muñeco de nieve" width="72"><b>Muñeco de nieve</b><br>Se parte en dos al caer. El fuego lo derrite entero.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Workshop_Wolf.gif" alt="Lobo gris" width="72"><b>Lobo gris</b><br>Muerde más fuerte por cada otro lobo a tu lado.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Workshop_Biter.gif" alt="Regalo mordedor" width="72"><b>Regalo mordedor</b><br>Parece un regalo. Si el papel se mueve, desconfía.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Workshop_PaperBird.gif" alt="Pájaro de papel" width="72"><b>Pájaro de papel</b><br>Te roba un pergamino y huye. Arde a la primera.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Workshop_TinSoldier.gif" alt="Soldado de plomo" width="72"><b>Soldado de plomo</b><br>Dispara solo en línea recta o en diagonal.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Workshop_WindUp.gif" alt="Juguete de cuerda" width="72"><b>Juguete de cuerda</b><br>Estalla ocho turnos después de verte.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Workshop_CoalImp.gif" alt="Diablillo de carbón" width="72"><b>Diablillo de carbón</b><br>Te prende fuego. El agua le hace daño.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/Workshop_Helper.gif" alt="Ayudante de Krampus" width="72"><b>Ayudante de Krampus</b><br>Lanza una cadena y te arrastra a su lado.</td>
</tr>
</table>

<img align="left" hspace="8" src="docs/guia/enemigos/Workshop_Krampus.gif" alt="Krampus" width="96">

**Krampus** · 190 de vida<br>
Cuando levante la cadena, sal de la línea roja. A dos tercios de su vida toca la campana, que llama juguetes hasta que la
rompas. Al final te mete en su cesto y camina hacia el fuego: tres golpes abren una salida.

<br clear="left">

**Lo que se desbloquea** se guarda aunque mueras:

- **Aspecto de duende**, para el Elfo: libera a los _seis elfos_ encerrados en los cuatro primeros pisos. Romper el candado hace ruido.
- <img src="docs/guia/enemigos/Workshop_Grumbler.gif" alt="" width="32"> **Aspecto del Gruñón**, para el Pícaro: atrápalo _tres veces_. En cada piso huye con un regalo, y basta un golpe.
- **La Noche de Krampus**, el mismo taller más difícil: vence una vez a Krampus.

Los aspectos se eligen junto al dibujo del Pícaro o del Elfo en la pantalla de héroes, o en la pantalla _Aspectos de héroe_, que se abre desde el engranaje: una barra dice cuánto te falta para cada uno. Solo cambian el dibujo, y valen para partidas ya empezadas.
Papá Noel y Krampus serán héroes en otra actualización, y si ya has cumplido su objetivo te contará.

### La Noche de los Faroles

En la última noche del año, Nian, la bestia que viene a por el final del año, ha apagado la calle de los faroles y ha
encerrado a los doce animales del calendario en faroles de papel. Es una partida aparte de cinco pisos, desde el nivel 1
y con el héroe que quieras: en la pantalla de héroes, toca el engranaje y luego el farol rojo. Está abierta para todos
desde cuatro días antes del Año Nuevo Lunar hasta la Fiesta de los Faroles (en 2027, del 2 al 20 de febrero), y el resto
del año desde que vences una vez al jefe de las alcantarillas. Aquí se prueban mecánicas que no hay en la mazmorra:

- **La oscuridad.** Ves 2 casillas, y 4 mientras arde el farol de papel de Lin, que gasta aceite (puedes apagarlo para
  ahorrar). Acércate a un farol rojo con él encendido para encenderlo: su luz te deja ver, y Nian no la pisa.
- **Sobres rojos.** Cada uno muestra tres bendiciones; la que elijas dura toda la partida.
- **Tu animal.** Cada animal que liberas camina contigo, de uno en uno, y cada uno tiene su poder: la Rata encuentra
  puertas ocultas, el Conejo te cura, el Dragón echa fuego, el Caballo te muestra las escaleras...
- **Cocina.** Con harina y un relleno, en un fogón, haces empanadillas, pescado al vapor o bolitas dulces de arroz.
- **El animal del año.** Una regla para todo el evento, distinta cada año. En 2027, el año de la Cabra, los platos hacen el doble.

1. **La calle de los faroles.** Cabezas de león sin bailarines y fuegos fríos que se beben tu aceite.
2. **La cocina del reencuentro.** Espíritus de vapor y empanadillas fugitivas, de tres en tres.
3. **El patio de los fuegos.** Diablillos de chispas, y petardos por todas partes.
4. **Las doce puertas.** Guardianes de piedra que duermen hasta que te acercas.
5. **La guarida de Nian.** Su piel aguanta la mitad de cada golpe hasta que lo asustas: con un petardo cerca, con
   fuego o con luz roja. Marca la línea por la que saltará: apártate. Al rugir apaga los faroles y llama a sus cachorros.

**Lo que se desbloquea** se guarda aunque mueras: el aspecto de **bailarín del león** para el Guerrero (libera a los doce
animales) y la **túnica de año nuevo** para la Maga (echa a Nian), además de la **Noche de Nian**, el mismo evento más difícil.

### Mapa de rutas

Toca el número de piso, junto al diario, para ver el camino que has tomado, los caminos alternos y los pisos que te
quedan por explorar. Cada región tiene su color, y junto a cada piso salen los personajes que encontraste, los jefes que
venciste (o su silueta, si siguen vivos) y las ollas de alquimia. La marca dorada avisa de una misión o una llave
pendiente. Si tocas un piso ya visitado, puedes viajar a él gastando un pergamino de teletransporte, un
pergamino de pasaje o una baliza de retorno.

<p align="center">
  <img src="docs/guia/pantallas/route.png" alt="Mapa de rutas con los personajes, los jefes vencidos y el color de cada región" width="40%">
  <img src="docs/guia/pantallas/travel.png" alt="Elegir con qué pergamino viajar al piso 3" width="40%">
</p>

## El Abismo

<img src="docs/guia/regiones/abyss.gif" alt="Un piso del Abismo, sin paredes, sobre el vacío" width="100%">

Detrás del Amuleto hay unas escaleras que bajan sin fin. Cada piso hace a los enemigos un 4 % más fuertes, y cada cinco
pisos una pesadilla vigila la bajada. Si la vences, eliges uno de tres premios y el piso siguiente tiene tienda. Puedes
volver a subir cuando quieras y terminar la aventura.

<details>
<summary><b>Enemigos del Abismo</b></summary>
<br>

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/AbyssMobs_SpectralRat.gif" alt="Rata espectral" width="72"><b>Rata espectral</b> · 110 de vida<br>Muy rápida. Su mordisco te debilita.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/AbyssMobs_Phantom.gif" alt="Fantasma del abismo" width="72"><b>Fantasma del abismo</b> · 95 de vida<br>Uno de cada cuatro golpes lo atraviesa sin tocarlo.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/AbyssMobs_DarkElf.gif" alt="Elfo oscuro" width="72"><b>Elfo oscuro</b> · 120 de vida<br>Sus rayos embrujan, ralentizan o te dejan vulnerable.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/AbyssMobs_Blinker.gif" alt="Asesino parpadeante" width="72"><b>Asesino parpadeante</b> · 90 de vida<br>Lanza cuchillas y desaparece cuando te acercas.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/AbyssMobs_Drake.gif" alt="Draco abisal" width="72"><b>Draco abisal</b> · 170 de vida<br>Su aliento atraviesa a todos los que estén en línea.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/AbyssSpawner.gif" alt="Grieta de sombras" width="72"><b>Grieta de sombras</b> · 220 de vida<br>Suelta sombras hasta que la cierras.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/enemigos/AbyssNightmare.gif" alt="Pesadilla abisal" width="72"><b>Pesadilla abisal</b> · 520 de vida<br>Se cura en la oscuridad. Lleva una antorcha encendida.</td>
</tr>
</table>

</details>

## Equipo y objetos

### La mochila

La mochila tiene **40 huecos**. Los primeros 25 son gratis; los demás llevan una línea de color y tienen un precio:

| Objetos | Vas | Evasión | Hambre | Velocidad |
|---|---|---|---|---|
| Hasta 25 | Ligero | Normal | Normal | Normal |
| 26 a 30 | Cargado | -10 % | +15 % | Normal |
| 31 a 35 | Sobrecargado | -20 % | +30 % | -10 % |
| 36 a 40 | Al límite | -35 % | +50 % | -25 % |

Solo pesa la mochila principal: lo que llevas puesto y lo que va dentro de otros bolsos no cuenta. Si vas muy lleno,
vende, compra bolsos o reparte objetos entre tus aliados. Los bolsos (pociones, pergaminos, semillas, varitas y tokens)
crecen igual que la mochila: también tienen **40 huecos**, y no pesan.

<img src="docs/guia/objetos/TokenPouch.png" alt="Bolso de tokens" width="48" align="left" hspace="8">

**Bolso de tokens:** lo llevas desde el principio. Guarda reliquias, gemas, runas de encantamiento, fragmentos de eco,
oro oscuro y tokens de enano, que así no ocupan sitio ni pesan.

<br clear="left">

### Gemas y engarces

<img src="docs/guia/pantallas/gems.png" alt="Una espada larga con tres gemas engarzadas" width="28%" hspace="8" align="right">

Las armas y armaduras tienen huecos para gemas: **1** en los tier 1 y 2, **2** en los tier 3 y 4, y **3** en el tier 5. Los objetos únicos tienen uno más.
Engarzar no quita ni el encantamiento ni las mejoras.

<table>
<tr><th align="left">Gema</th><th align="left">En un arma</th><th align="left">En una armadura</th></tr>
<tr><td><img src="docs/guia/objetos/Ruby.png" alt="Rubí" width="40"> <b>Rubí</b></td><td>Prende fuego</td><td>Menos daño de fuego</td></tr>
<tr><td><img src="docs/guia/objetos/Sapphire.png" alt="Zafiro" width="40"> <b>Zafiro</b></td><td>Enfría</td><td>Menos daño de frío</td></tr>
<tr><td><img src="docs/guia/objetos/Emerald.png" alt="Esmeralda" width="40"> <b>Esmeralda</b></td><td>Envenena</td><td>Menos daño de gas y veneno</td></tr>
<tr><td><img src="docs/guia/objetos/Topaz.png" alt="Topacio" width="40"> <b>Topacio</b></td><td>Descarga eléctrica</td><td>Menos daño eléctrico</td></tr>
<tr><td><img src="docs/guia/objetos/Amethyst.png" alt="Amatista" width="40"> <b>Amatista</b></td><td>Te cura</td><td>Cada golpe duele un poco menos</td></tr>
</table>

- **Resonancia:** dos o más gemas iguales en la misma pieza refuerzan su efecto.
- **Fundir:** tres gemas iguales del mismo grado dan una del siguiente (tallada, pulida, perfecta).
- **Sacarlas:** a mano, la gema baja un grado o se rompe. El herrero troll las saca intactas y puede abrir un hueco más. Fundir
  la pieza en la olla de alquimia también las devuelve intactas.
- **Sacarlas por oro:** al herrero también puedes pagarle con oro, una gema o todas: 100 por cada tallada, 200 por cada pulida y
  400 por cada perfecta. No gasta favor. Lo ofrece desde que aceptas su misión, y sigue ahí cuando se te acaba el favor.
- **Mover un encantamiento:** el herrero troll lo pasa de una pieza a otra del mismo tipo por 750 de favor. También vale
  para los glifos.

<img align="left" hspace="8" src="docs/guia/objetos/Gauntlet.png" alt="Guantelete del infinitivo" width="60"><b>Guantelete del infinitivo</b><br>
Un artefacto que fabricas con cinco anillos y que lleva una gema de cada clase. Cada gema actúa a la vez en tus golpes y contra
el daño que recibes, con la mitad de su fuerza normal (toda, si el guantelete llega a +10).

- **Fabricarlo:** funde 5 anillos en la olla de alquimia. Pueden ser repetidos, pero deben estar
  identificados y sin maldición. El guantelete empieza con la suma de sus mejoras, hasta +10.
- **Chasquear:** con las cinco gemas, cae la mitad de los enemigos que ves, elegidos al azar. Los jefes y minijefes solo pierden
  un 10 % de su vida máxima. Te cuesta la mitad de tu vida y tarda en recargarse de 600 a 300 turnos, según su nivel.

<br clear="right">

### Cascos, escudos y conjuntos

Hay dos huecos de equipo más. Cada pieza tiene su efecto, que crece al mejorarla, y las que combinan entre sí forman un
conjunto con ventajas a las 2, 3 y 4 piezas.

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/GuardHelm.png" alt="Yelmo de guardia" width="48"><b>Yelmo de guardia</b><br>Absorbe más daño que otros cascos.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/RoyalShield.png" alt="Escudo real" width="48"><b>Escudo real</b><br>Bloquea más a menudo, y cada bloqueo te protege.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/HornedHelm.png" alt="Yelmo con cuernos" width="48"><b>Yelmo con cuernos</b><br>Más daño con menos de la mitad de la vida.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/BracedShield.png" alt="Escudo reforzado" width="48"><b>Escudo reforzado</b><br>El que más daño absorbe.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/HunterHood.png" alt="Capucha de cazador" width="48"><b>Capucha de cazador</b><br>Más daño con flechas y armas arrojadizas.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/RuneShield.png" alt="Escudo rúnico" width="48"><b>Escudo rúnico</b><br>Bloquea magia y recarga tus varitas.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/SageHat.png" alt="Sombrero de sabio" width="48"><b>Sombrero de sabio</b><br>Tus varitas se recargan más rápido.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/ChaosShield.png" alt="Escudo del caos" width="48"><b>Escudo del caos</b><br>Cada bloqueo puede quemar, enfriar, cegar o lisiar.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/FeatherHeaddress.png" alt="Tocado de plumas" width="48"><b>Tocado de plumas</b><br>Te cura poco a poco si no pasas hambre.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/Buckler.png" alt="Rodela" width="48"><b>Rodela</b><br>Ligera: da evasión.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/EmeraldCirclet.png" alt="Diadema de esmeralda" width="48"><b>Diadema de esmeralda</b><br>Menos daño de la magia.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/HolyCoif.png" alt="Cofia sagrada" width="48"><b>Cofia sagrada</b><br>Menos daño de muertos vivientes y demonios.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/DwarvenCrown.png" alt="Corona enana" width="48"><b>Corona enana</b><br>Tus aliados hacen más daño.</td>
</tr>
</table>

**Parar:** los escudos tienen un botón para levantarlos justo antes de un golpe, y siguen en alto hasta tu siguiente acción. Si aciertas el turno, detienes tres cuartos del
daño y respondes con otro golpe. Después el brazo descansa cinco turnos. Hay ocho escudos más, pensados para jugar así:

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/ThornShield.png" alt="Escudo de zarzas" width="48"><b>Escudo de zarzas</b><br>Quien te golpea sangra.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/MidasShield.png" alt="Escudo de Midas" width="48"><b>Escudo de Midas</b><br>Los enemigos vencidos pueden dejar oro.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/MirrorShield.png" alt="Escudo espejo" width="48"><b>Escudo espejo</b><br>Detiene la magia y la devuelve.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/PlagueShield.png" alt="Escudo pestilente" width="48"><b>Escudo pestilente</b><br>Envenena al bloquear.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/SorcererShield.png" alt="Escudo de hechicero" width="48"><b>Escudo de hechicero</b><br>Recarga tus varitas al bloquear.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/PanicShield.png" alt="Escudo del pánico" width="48"><b>Escudo del pánico</b><br>Detiene un golpe que casi te mataría.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/TitanShield.png" alt="Escudo de titán" width="48"><b>Escudo de titán</b><br>Bloquea mucho, pero caminas más despacio.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/ParryingDagger.png" alt="Daga de parada" width="48"><b>Daga de parada</b><br>Paras más a menudo y respondes más fuerte.</td>
</tr>
</table>

| Conjunto | Piezas | Con las cuatro |
|---|---|---|
| **Centinela** | Yelmo de guardia, escudo real o reforzado, armadura pesada, espada o arma de escudo | Más armadura y bloqueo, y 10 % menos de daño de todo |
| **Señor de la guerra** | Yelmo con cuernos, rodela o escudo reforzado, armadura pesada, hacha, martillo, garrote o puños | +20 % de daño cuerpo a cuerpo, y cada muerte te cura |
| **Cazador** | Capucha de cazador o tocado de plumas, rodela, armadura ligera, filo ligero, lanza, látigo o ballesta | Más evasión, daño a distancia y velocidad |
| **Archimago** | Sombrero de sabio o diadema, escudo rúnico, armadura ligera, bastón, espada rúnica, hoz o guadaña | Varitas un 35 % más rápidas y menos daño mágico |
| **Cruzado** | Cofia sagrada o corona enana, cualquier escudo salvo la rodela, armadura pesada, maza, espada, guandao o brandistock | +30 % de daño a muertos vivientes y demonios |
| **Invocador** | Corona enana o tocado de plumas, escudo rúnico o rodela, armadura ligera, bastón de invocación | Aliados más fuertes, más duros y uno más a la vez |

### Objetos únicos

Diecisiete armas y armaduras con nombre propio. Cada una sale como mucho una vez por partida, casi siempre de un jefe o
minijefe.

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/RatFang.png" alt="Colmillo del Rey Rata" width="48"><b>Colmillo del Rey Rata</b><br>Te cura un 15 % del daño que haces.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/WinterSpear.png" alt="Lanza del Invierno" width="48"><b>Lanza del Invierno</b><br>+50 % de daño a enemigos con menos del 30 % de vida.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/DawnBlade.png" alt="Hoja del Alba" width="48"><b>Hoja del Alba</b><br>+30 % de daño a jefes y minijefes.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/Bonebreaker.png" alt="Rompehuesos" width="48"><b>Rompehuesos</b><br>Hasta +40 % de daño cuanta menos vida te queda.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/Whisper.png" alt="Susurro" width="48"><b>Susurro</b><br>Te cura un 15 % del daño que haces.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/Reaper.png" alt="La Segadora" width="48"><b>La Segadora</b><br>+50 % de daño a enemigos con menos del 30 % de vida.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/KingsHammer.png" alt="Martillo del Rey Enano" width="48"><b>Martillo del Rey Enano</b><br>+30 % de daño a jefes y minijefes.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/YogsEdge.png" alt="Filo de Yog" width="48"><b>Filo de Yog</b><br>Hasta +40 % de daño cuanta menos vida te queda.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/ThiefCloak.png" alt="Capa del Ladrón" width="48"><b>Capa del Ladrón</b><br>Cada golpe que recibes hace 2 de daño menos.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/ThornMail.png" alt="Malla de espinas" width="48"><b>Malla de espinas</b><br>Devuelve un 25 % del daño cuerpo a cuerpo.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/DragonScales.png" alt="Escamas de dragón" width="48"><b>Escamas de dragón</b><br>25 % menos de daño con menos de media vida.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/DwarvenWall.png" alt="Muralla enana" width="48"><b>Muralla enana</b><br>Cada golpe que recibes hace 2 de daño menos.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/ThonothsAxe.png" alt="Hacha de Thonoth" width="48"><b>Hacha de Thonoth</b><br>Uno de cada cinco golpes hace el doble de daño, salvo en manos del Cronomante.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/LorsionsGreataxe.png" alt="Gran hacha de Lorsion" width="48"><b>Gran hacha de Lorsion</b><br>Cada golpe que recibes hace más fuerte el siguiente tuyo.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/MaracarsBlades.png" alt="Hojas de Maracar" width="48"><b>Hojas de Maracar</b><br>+30 % de daño a enemigos en llamas.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NeptunesTrident.png" alt="Tridente de Neptuno" width="48"><b>Tridente de Neptuno</b><br>+35 % de daño a enemigos en el agua.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NahusSword.png" alt="Espada de Nahu" width="48"><b>Espada de Nahu</b><br>Cada cinco golpes atrae a los enemigos cercanos.</td>
</tr>
</table>

### Libros de hechizos y otros artilugios

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/SpellBook.png" alt="Libros de hechizos" width="48"><b>Libros de hechizos</b><br>Trece, uno por varita. No se gastan, pero cada lectura tiene un precio (vida, fuerza, defensa o comida) y tu mente descansa 100 turnos antes de la siguiente.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/VineRope.png" alt="Cuerda de liana" width="48"><b>Cuerda de liana</b><br>Te lleva junto a una pared o trae a un enemigo hasta ti.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/MagicalCompass.png" alt="Quince ornamentos más" width="48"><b>Quince ornamentos más</b><br>Los ofrece el catalizador mágico, como esta brújula que señala las escaleras.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/GemNecklace.png" alt="Collar engarzado" width="48"><b>Collar engarzado</b><br>Guarda un anillo y te da su efecto sin ocupar un hueco.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/CupOfSuffering.png" alt="Copa del sufrimiento" width="48"><b>Copa del sufrimiento</b><br>Se llena con el daño que haces y te cura al beberla.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/GarbOfRetribution.png" alt="Manto de venganza" width="48"><b>Manto de venganza</b><br>Guarda los golpes que recibes y los devuelve todos a la vez.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/TomeOfGreed.png" alt="Tomo de la avaricia" width="48"><b>Tomo de la avaricia</b><br>Pone precio a un enemigo, que suelta oro al caer.</td>
</tr>
</table>

### Objetos que se unen

Algunos objetos hacen algo más si los llevas juntos. Casi siempre tiene un precio, y la descripción de cada uno te lo cuenta.

<table>
<tr><td width="36%" valign="top"><img src="docs/guia/objetos/HandOfMidas.png" alt="Mano de Midas" width="40"> <img src="docs/guia/objetos/MidasShield.png" alt="Escudo de Midas" width="40"> <img src="docs/guia/objetos/GoldPlatedStatue.png" alt="Estatua chapada en oro" width="40"> <img src="docs/guia/objetos/CrackedCoin.png" alt="Moneda agrietada" width="40"><br><b>El juego de Midas</b></td><td valign="top">Lleva dos o más de las cuatro piezas. El oro de la mano va a la estatua, la moneda y la estatua gastan primero ese oro, y el escudo deja más cuanto más rica es la estatua. Con las cuatro, cada enemigo que muere deja oro.<br><b>A cambio:</b> la comida que recoges se vuelve oro.</td></tr>
<tr><td width="36%" valign="top"><img src="docs/guia/objetos/HandOfElder.png" alt="Mano del Anciano" width="40"> <img src="docs/guia/objetos/EyesOfElder.png" alt="Ojos del Anciano" width="40"><br><b>El Anciano, entero</b></td><td valign="top">Fusiona los dos ojos y lleva también la mano. A quien miren los ojos, la mano lo enraíza y lo maldice.<br><b>A cambio:</b> a veces el Anciano mira por su cuenta a la criatura más cercana, amiga o enemiga.</td></tr>
<tr><td width="36%" valign="top"><img src="docs/guia/objetos/DriedRose.png" alt="Rosa marchita" width="40"> <img src="docs/guia/objetos/HandleOfAbyss.png" alt="Empuñadura del abismo" width="40"> <img src="docs/guia/objetos/HollowRose.png" alt="Rosa hueca" width="40"><br><b>La rosa hueca</b></td><td valign="top">Tras la misión del fantasma triste, funde la rosa con la empuñadura. El fantasma y el guerrero del abismo pasan a ser un solo ser, que golpea más fuerte y lleva el equipo de la rosa.<br><b>A cambio:</b> no recuerda a nadie y olvida una orden de cada tres. No se puede deshacer.</td></tr>
<tr><td width="36%" valign="top"><img src="docs/guia/objetos/CloakOfSheep.png" alt="Capa de ovejas" width="40"> <img src="docs/guia/objetos/CloakOfShadows.png" alt="Manto de sombras" width="40"><br><b>Un lobo con piel de oveja</b></td><td valign="top">Con las dos puestas, agita la capa siendo invisible. Quien te cazaba va a por la oveja, y tu primer golpe desde el escondite hace un 50 % más de daño.<br><b>A cambio:</b> a las bestias no las engañas y vienen a por ti.</td></tr>
<tr><td width="36%" valign="top"><img src="docs/guia/objetos/CupOfSuffering.png" alt="Copa del sufrimiento" width="40"> <img src="docs/guia/objetos/ChaliceOfBlood.png" alt="Cáliz de sangre" width="40"><br><b>Verter la copa</b></td><td valign="top">Con el cáliz puesto, vierte la copa en él. Su sangre paga la siguiente mejora del cáliz, y tu vida solo pone lo que falte.<br><b>A cambio:</b> el cáliz ya no se puede quitar, y la copa solo se llena con tus propias heridas.</td></tr>
<tr><td width="36%" valign="top"><img src="docs/guia/objetos/BrokenShackle.png" alt="Grillete roto" width="40"> <img src="docs/guia/objetos/EtherealChains.png" alt="Cadenas etéreas" width="40"><br><b>El grillete del prisionero</b></td><td valign="top">Lo deja el prisionero encadenado cuando lo liberas. Fórjalo en las cadenas y traer a un amigo o a un cautivo no gasta carga, y lo libra de raíces y telarañas.<br><b>A cambio:</b> las cadenas ya no tiran de ti.</td></tr>
<tr><td width="36%" valign="top"><img src="docs/guia/objetos/SpellBook.png" alt="Libro de hechizos" width="40"> <img src="docs/guia/objetos/UnstableSpellbook.png" alt="Libro de hechizos inestable" width="40"><br><b>Un libro de hechizos prestados</b></td><td valign="top">Con el libro inestable puesto, dale libros de hechizos distintos. Por cada uno, un 10 % más de sus lecturas (hasta la mitad) lanza uno de esos hechizos gratis en vez de un pergamino.<br><b>A cambio:</b> pierdes cada libro, y tras un hechizo prestado tu mente descansa la mitad más.</td></tr>
<tr><td width="36%" valign="top"><img src="docs/guia/objetos/CrystalBall.png" alt="Bola de cristal" width="40"> <img src="docs/guia/objetos/TalismanOfForesight.png" alt="Talismán de previsión" width="40"><br><b>Ver y ser visto</b></td><td valign="top">En cada piso nuevo ves lo que espera junto a la escalera de bajada.<br><b>A cambio:</b> sube tu <a href="#presión">Presión</a> y la voz del Amuleto llega antes.</td></tr>
<tr><td width="36%" valign="top"><img src="docs/guia/objetos/IlsaCompass.png" alt="Brújula de Ilsa" width="40"> <img src="docs/guia/objetos/MagicalCompass.png" alt="Brújula mágica" width="40"><br><b>La brújula de Ilsa</b></td><td valign="top">La vende el mercader de reliquias, una vez por partida, por 3 reliquias. En cada piso nuevo señala la página más cercana o, si no hay, una puerta oculta. Con la brújula mágica, además, siempre ves la salida.<br><b>A cambio:</b> cada piso que exploras casi entero sube tu <a href="#presión">Presión</a>, y la cartógrafa no te vende nada mientras la lleves.</td></tr>
<tr><td width="36%" valign="top"><img src="docs/guia/objetos/SuspiciousKey.png" alt="Llave sospechosa" width="40"><br><b>La cámara de la fortaleza</b></td><td valign="top">Este ornamento abre la cámara helada de las <a href="#excavados-en-la-roca">fortalezas enanas</a>. Dentro hay un enano del éxodo. Ayúdalo a salir y luchará contigo tres pisos antes de dejarte su tesoro, un anillo +2.<br><b>O bien:</b> llévate el anillo en el acto y déjalo en el hielo. Si lo liberas y muere, el tesoro se pierde.</td></tr>
</table>

### Forja de ornamentos

<img align="left" hspace="8" src="docs/guia/personajes/TrinketForge.gif" alt="Forja de ornamentos" width="72">Los ornamentos del catalizador
mágico llegan a +3, y varios traen una desventaja: el cubo de sal frena tu regeneración, el ojo de tritón te acorta la vista...
En la ciudad enana (pisos 31 a 34) o en las salas demoníacas (41 a 44) hay una forja que **quita esa desventaja para siempre**, si el ornamento está a +3
(ya es una [habilidad](#habilidades-aprendidas), y lo eliges de una lista).
El precio es el **30% de tu vida máxima**, también para siempre. Antes de aceptar ves cómo quedará el ornamento y cuánta vida
tendrás. Puedes repetir con otro ornamento, por el 30% de lo que te quede.
<br clear="left">

### Guiños a juegos famosos

Veintiséis objetos que te sonarán de algo. Cada uno tiene su propio reto, y cuanto mejor es el premio, más difícil es
ganarlo. En cada partida salen ocho de los cuatro primeros grupos y siempre las cuatro leyendas. Al llegar a su piso, un
mensaje te da una pista, y el diario guarda lo que debes hacer. Puedes irte de cualquier reto cuando quieras.

**Fáciles**

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodMushroom.png" alt="Champiñón Colorado" width="48"><b>Champiñón Colorado</b><br>Creces 30 turnos: 20% más de daño y un escudo, pero es más fácil darte. Golpea los tres bloques curiosos de un piso.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodWallChicken.png" alt="Pollo de pared" width="48"><b>Pollo de pared</b><br>Cura el 30% de tu salud y quita hambre. Está tras un muro agrietado: una bomba, un arma de nivel 4 o 16 de fuerza lo abren de una vez.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodCola.png" alt="Nuca-Cola" width="48"><b>Nuca-Cola</b><br>Alimenta, te acelera 10 turnos y brillas. Cuesta tres chapas en las máquinas junto a las tiendas; las chapas salen de los barriles explosivos.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodMonsterBall.png" alt="Bola de Bolsimonstruo" width="48"><b>Bola de Bolsimonstruo</b><br>Atrapa a un enemigo con menos del 25% de su salud, que pelea por ti en ese piso. La venden las tiendas.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodKneeArrow.png" alt="Flecha para la rodilla" width="48"><b>Flecha para la rodilla</b><br>Lisia durante 15 turnos. Un guardia retirado cambia tres por algo de comer.</td>
</tr>
</table>

**Medios**

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodCardboardBox.png" alt="Caja de cartón sólido" width="48"><b>Caja de cartón sólido</b><br>Nadie te ve mientras no te muevas ni ataques. Está al fondo de una sala con dos vigías dormidos: no los despiertes.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodCrowbar.png" alt="Palanca del doctor Frijman" width="48"><b>Palanca del doctor Frijman</b><br>Golpea rápido y una vez por piso abre una barricada o un cofre cerrado. La deja el último de tres cangrejos que respiran gas.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodLongPiece.png" alt="Pieza terca" width="48"><b>Pieza terca</b><br>Tres usos: cae sobre toda una fila, golpea y aturde. Empuja los bloques naranjas a los huecos de la última fila.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodDotPill.png" alt="Píldora comecocos" width="48"><b>Píldora comecocos</b><br>Por 12 turnos los enemigos huyen y te comes a los más débiles. Recoge las cuatro bolitas de un laberinto con fantasmas.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodCompanionCube.png" alt="Cubo de compañía-ñía" width="48"><b>Cubo de compañía-ñía</b><br>Los enemigos lo golpean a él, y en la mochila se repara solo. Resuelve la sala de bloques del templo de acertijos sin usar el hilo.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodImpostorPass.png" alt="Pase de impostor" width="48"><b>Pase de impostor</b><br>Una vez por piso, los enemigos te toman por uno de los suyos 15 turnos. Descubre cuál de tres viajeros miente.</td>
</tr>
</table>

**Difíciles**

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodFlask.png" alt="Frasco de Estás" width="48"><b>Frasco de Estás</b><br>Tres tragos que curan 20% cada uno y se rellenan en una hoguera por región. La primera la guarda un caballero hueco.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodHoneyCake.png" alt="Pastel de mantecaramelo" width="48"><b>Pastel de mantecaramelo</b><br>Cura toda tu salud, quita los males y llena. Explora el 80% del piso de la señora cabra sin que muera nadie.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodDiamondPick.png" alt="Pico de Diamantino" width="48"><b>Pico de Diamantino</b><br>Un arma que también cava cinco muros por piso. Saca tres vetas azules mientras te persiguen siseadores que explotan.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodWarCry.png" alt="Grito Fus Ro Ya" width="48"><b>Grito Fus Ro Ya</b><br>Una habilidad, no un objeto: empuja y aturde a los enemigos que tengas delante. Lee tres palabras en tres pisos, cada una con su guardián.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodVampireWhip.png" alt="Látigo vampicida" width="48"><b>Látigo vampicida</b><br>Alcanza a 3 casillas y hace 40% más de daño a muertos vivientes y demonios. Lo guarda el conde Dráculo, que odia las antorchas.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodRabbitHat.png" alt="Gorro de Rabanón" width="48"><b>Gorro de Rabanón</b><br>Un casco que da 25% más de daño a tus varitas. Lo lleva un mago al que casi solo le duele la magia.</td>
</tr>
</table>

**Muy difíciles**

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodDongfus.png" alt="Dongfus esmeralda" width="48"><b>Dongfus esmeralda</b><br>12% más de salud y un escudo por cada enemigo que tengas al lado. Lo cuida uno de los cerdos dragón: hay uno por región.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodAlmostSword.png" alt="Espada casi maestra" width="48"><b>Espada casi maestra</b><br>Con toda la salud, su filo es un rayo que alcanza a 5 casillas. Sacarla de la piedra cuesta media vida y despierta a dos guardianes.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodBusterSword.png" alt="Espadón del exsoldado" width="48"><b>Espadón del exsoldado</b><br>Tiene lugar para cinco gemas. Se lo quitas a un exsoldado que alcanza a dos casillas.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodCannon.png" alt="Cañón Megamango" width="48"><b>Cañón Megamango</b><br>Tres disparos mágicos que se recargan solos y copian el truco del último jefe caído. Vence a dos rivales en sus guaridas.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodGfb.png" alt="GFB de 9 Mil" width="48"><b>GFB de 9 Mil</b><br>Golpea muy fuerte a todos los enemigos que veas; se recarga con 25 enemigos derrotados. Aguanta tres oleadas en un sello rojo.</td>
</tr>
</table>

**Leyendas (en todas las partidas)**

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodRope.png" alt="Tricuerda" width="48"><b>Tricuerda</b><br>Tres cuerdas, una por virtud: vence a un rival sin curarte, completa el templo y termina un camino alterno.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodCacao.png" alt="Esmeraldas del cacao" width="48"><b>Esmeraldas del cacao</b><br>Siete carreras contra el reloj de arena: sigue los puntos verdes hasta la esmeralda, y si fallas, vuelve a girarlo. Juntas dan una forma dorada: el doble de velocidad y 90% menos de daño.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodOchre.png" alt="Dongfus ocre" width="48"><b>Dongfus ocre</b><br>Una de cada seis acciones no te cuesta tiempo. Derrota a decenas de especies distintas en la misma partida.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/NodZenith.png" alt="Espada senil" width="48"><b>Espada senil</b><br>Cada golpe lanza copias de las tres armas únicas que fundes en la olla para forjarla.</td>
</tr>
</table>

### Habilidades aprendidas

<img align="right" hspace="8" src="docs/guia/pantallas/abilities.png" alt="El menú de habilidades, con las que se usan, las que se activan y las que siempre funcionan" width="26%">

Lo que completas o aprendes para siempre no va en la mochila: es una **habilidad**. No ocupa sitio, no pesa y no se puede
tirar ni perder. Toca el botón del **sol dorado**, al borde de la pantalla (tecla B en ordenador), para verlas todas:

- **Se usan:** las órdenes a tus aliados, el grito Fus Ro Ya, el cañón Megamango, el GFB de 9 Mil, el Frasco de Estás, el
  pase de impostor, la daga ceremonial, la corona del Rey Rata, la forma dorada del cacao y las tres del Cronomante. Muchas
  descansan después.
- **Se activan y se apagan:** la linterna, el Dragón de Cinco Cabezotas y los ornamentos +3 que tienen desventaja. Siguen
  activadas hasta que las apagues.
- **Siempre funcionan:** la tricuerda, las esmeraldas del cacao, los dos Dongfus, tu recuerdo de casa y los demás ornamentos +3.

**Ornamentos +3:** al llegar a +3, un ornamento sale de la mochila y pasa a ser una habilidad. Si tiene desventaja puedes
apagarlo, y también se va lo bueno. Cada cambio cuesta un turno y luego hay que esperar 100 para volver a cambiarlo. La
[forja](#forja-de-ornamentos) le quita la desventaja, y desde entonces funciona siempre. El collar engarzado tiene un botón para
cambiar su anillo.

Las que se usan o se activan caben en un acceso rápido. Toca el icono de una para leer qué hace. En una partida empezada, lo
que llevabas en la mochila se convierte solo.

<br clear="right">

### Bastones de invocación

Se empuñan como un arma y gastan cargas para llamar a una criatura que lucha por ti. Hay quince, uno por criatura.

<p><img src="docs/guia/objetos/Staffs_Rat.png" alt="Bastón de ratas" width="48">
<img src="docs/guia/objetos/Staffs_Crab.png" alt="Bastón de cangrejo" width="48">
<img src="docs/guia/objetos/Staffs_Slime.png" alt="Bastón de limo" width="48">
<img src="docs/guia/objetos/Staffs_Sheep.png" alt="Bastón de lana" width="48">
<img src="docs/guia/objetos/Staffs_Skeleton.png" alt="Bastón de hueso" width="48">
<img src="docs/guia/objetos/Staffs_Gnoll.png" alt="Bastón de gnoll" width="48">
<img src="docs/guia/objetos/Staffs_Chicken.png" alt="Bastón de gallina" width="48">
<img src="docs/guia/objetos/Staffs_Sentry.png" alt="Bastón de centinela" width="48">
<img src="docs/guia/objetos/Staffs_Wizard.png" alt="Bastón de mago cornudo" width="48">
<img src="docs/guia/objetos/Staffs_Rose.png" alt="Bastón de rosa oscura" width="48">
<img src="docs/guia/objetos/Staffs_Robot.png" alt="Bastón de DM" width="48">
<img src="docs/guia/objetos/Staffs_Frost.png" alt="Bastón de escarcha" width="48">
<img src="docs/guia/objetos/Staffs_Goo.png" alt="Bastón de goo" width="48">
<img src="docs/guia/objetos/Staffs_Imp.png" alt="Bastón de reina diablesa" width="48">
<img src="docs/guia/objetos/Staffs_Storm.png" alt="Bastón de tormenta" width="48"></p>

<details>
<summary><b>Varitas y bombas</b></summary>
<br>

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/WandOfBlink.png" alt="Parpadeo" width="48"><b>Parpadeo</b> · recuperada<br>Te teletransporta en la dirección en que apuntes.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/WandOfFlock.png" alt="Rebaño" width="48"><b>Rebaño</b> · recuperada<br>Ovejas mágicas que cortan el paso.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/WandOfTeleportation.png" alt="Teletransporte" width="48"><b>Teletransporte</b> · recuperada<br>Manda al enemigo a otro lugar del piso.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/WandOfAvalanche.png" alt="Avalancha" width="48"><b>Avalancha</b> · recuperada<br>Rocas que dañan y aturden en área.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/WandOfStars.png" alt="Estrellas" width="48"><b>Estrellas</b><br>Cuelga estrellas en el aire. Dispara a una y estallan todas.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/WandOfConjuration.png" alt="Conjuración" width="48"><b>Conjuración</b><br>Conjura espadas voladoras que luchan por ti.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/WandOfReflection.png" alt="Rayos rebotantes" width="48"><b>Rayos rebotantes</b><br>Un rayo que atraviesa enemigos y rebota en las paredes.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/WandOfCrystal.png" alt="Cristal" width="48"><b>Cristal</b><br>El cristal se rompe y sus esquirlas buscan más enemigos.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/WandOfStench.png" alt="Hedor" width="48"><b>Hedor</b><br>Una nube que daña y lisia solo a tus enemigos.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/WebBomb.png" alt="Bomba de telaraña" width="48"><b>Bomba de telaraña</b><br>No hace daño: lo llena todo de telarañas.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/DizzyBomb.png" alt="Bomba de mareo" width="48"><b>Bomba de mareo</b><br>Explota y suelta gas de confusión.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/ShockBomb.png" alt="Bomba eléctrica" width="48"><b>Bomba eléctrica</b><br>Explota y deja el suelo electrificado.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/DemolitionBomb.png" alt="Bomba de demolición" width="48"><b>Bomba de demolición</b><br>La más fuerte: golpea dos veces a lo más cercano.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/WandOfAcid.png" alt="Ácido" width="48"><b>Ácido</b><br>Deja charcos que queman y vuelven vulnerable.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/WandOfLifeDrain.png" alt="Drenar vida" width="48"><b>Drenar vida</b><br>Te cura parte del daño.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/WandOfBonds.png" alt="Vínculos" width="48"><b>Vínculos</b><br>Tu enemigo recibe la mitad de lo que te hagan.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/WandOfVoltage.png" alt="Voltaje" width="48"><b>Voltaje</b><br>El rayo salta entre los enemigos cargados.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/WandOfThornvine.png" alt="Zarza" width="48"><b>Zarza</b><br>Planta una zarza que lucha por ti.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/WandOfChaos.png" alt="Caos" width="48"><b>Caos</b><br>Cada disparo es de una varita distinta.</td>
</tr>
</table>

</details>

<details>
<summary><b>Las 19 armas nuevas</b></summary>
<br>

<table>
<tr><td align="center" width="25%"><img src="docs/guia/objetos/Broquel.png" alt="Broquel" width="48"><br><b>Broquel</b><br>tier 2</td><td align="center" width="25%"><img src="docs/guia/objetos/Chain.png" alt="Cadena" width="48"><br><b>Cadena</b><br>tier 2</td><td align="center" width="25%"><img src="docs/guia/objetos/SpikedKnuckles.png" alt="Nudilleras con púas" width="48"><br><b>Nudilleras con púas</b><br>tier 2</td><td align="center" width="25%"><img src="docs/guia/objetos/Cutlass.png" alt="Alfanje" width="48"><br><b>Alfanje</b><br>tier 2</td></tr>
<tr><td align="center" width="25%"><img src="docs/guia/objetos/Brandistock.png" alt="Brandistock" width="48"><br><b>Brandistock</b><br>tier 2</td><td align="center" width="25%"><img src="docs/guia/objetos/Stiletto.png" alt="Estilete" width="48"><br><b>Estilete</b><br>tier 3</td><td align="center" width="25%"><img src="docs/guia/objetos/BeardedAxe.png" alt="Hacha barbada" width="48"><br><b>Hacha barbada</b><br>tier 3</td><td align="center" width="25%"><img src="docs/guia/objetos/Pike.png" alt="Pica" width="48"><br><b>Pica</b><br>tier 3</td></tr>
<tr><td align="center" width="25%"><img src="docs/guia/objetos/HandCrossbow.png" alt="Ballesta de mano" width="48"><br><b>Ballesta de mano</b><br>tier 3</td><td align="center" width="25%"><img src="docs/guia/objetos/Club.png" alt="Garrote" width="48"><br><b>Garrote</b><br>tier 3</td><td align="center" width="25%"><img src="docs/guia/objetos/KiteShield.png" alt="Escudo de cometa" width="48"><br><b>Escudo de cometa</b><br>tier 4</td><td align="center" width="25%"><img src="docs/guia/objetos/Halberd.png" alt="Alabarda" width="48"><br><b>Alabarda</b><br>tier 4</td></tr>
<tr><td align="center" width="25%"><img src="docs/guia/objetos/Claws.png" alt="Garras" width="48"><br><b>Garras</b><br>tier 4</td><td align="center" width="25%"><img src="docs/guia/objetos/DwarvenAxe.png" alt="Hacha enana" width="48"><br><b>Hacha enana</b><br>tier 4</td><td align="center" width="25%"><img src="docs/guia/objetos/Falx.png" alt="Falx" width="48"><br><b>Falx</b><br>tier 4</td><td align="center" width="25%"><img src="docs/guia/objetos/RitualDagger.png" alt="Daga ritual" width="48"><br><b>Daga ritual</b><br>tier 5</td></tr>
<tr><td align="center" width="25%"><img src="docs/guia/objetos/BarbedWhip.png" alt="Látigo de púas" width="48"><br><b>Látigo de púas</b><br>tier 5</td><td align="center" width="25%"><img src="docs/guia/objetos/Arbalest.png" alt="Arbalesta" width="48"><br><b>Arbalesta</b><br>tier 5</td><td align="center" width="25%"><img src="docs/guia/objetos/Guandao.png" alt="Guandao" width="48"><br><b>Guandao</b><br>tier 5</td></tr>
</table>

</details>

<details>
<summary><b>Artefactos recuperados y de Darkest PD</b></summary>
<br>

<table>
<tr><td align="center" width="25%" valign="top"><img src="docs/guia/objetos/FloorBeacon.png" alt="Baliza de Lloyd" width="48"><br><b>Baliza de Lloyd</b><br>Marca un lugar y vuelve a él dentro del mismo piso.</td><td align="center" width="25%" valign="top"><img src="docs/guia/objetos/CapeOfThorns.png" alt="Capa de Espinas" width="48"><br><b>Capa de Espinas</b><br>Se carga con el daño que recibes. Luego lo reduce y devuelve parte.</td><td align="center" width="25%" valign="top"><img src="docs/guia/objetos/CloakOfSheep.png" alt="Capa de ovejas" width="48"><br><b>Capa de ovejas</b><br>Desapareces y queda una oveja en tu lugar.</td><td align="center" width="25%" valign="top"><img src="docs/guia/objetos/CrackedCoin.png" alt="Moneda agrietada" width="48"><br><b>Moneda agrietada</b><br>Gasta oro para lanzar rayos o protegerte.</td></tr>
<tr><td align="center" width="25%" valign="top"><img src="docs/guia/objetos/EyeOfElderLeft.png" alt="Ojo izquierdo del Anciano" width="48"><br><b>Ojo izquierdo del Anciano</b><br>Un rayo de muerte que atraviesa la fila.</td><td align="center" width="25%" valign="top"><img src="docs/guia/objetos/EyeOfElderRight.png" alt="Ojo derecho del Anciano" width="48"><br><b>Ojo derecho del Anciano</b><br>Deja vulnerable y débil. Junta los dos ojos. Con el ojo de tritón, sigues percibiendo a quien alcanzan.</td><td align="center" width="25%" valign="top"><img src="docs/guia/objetos/GoldPlatedStatue.png" alt="Estatua chapada en oro" width="48"><br><b>Estatua chapada en oro</b><br>Más oro en cada montón que recoges.</td><td align="center" width="25%" valign="top"><img src="docs/guia/objetos/HandOfElder.png" alt="Mano del Anciano" width="48"><br><b>Mano del Anciano</b><br>Inmoviliza a quien señala. Aprende maldiciones de tus anillos.</td></tr>
<tr><td align="center" width="25%" valign="top"><img src="docs/guia/objetos/HandleOfAbyss.png" alt="Empuñadura del abismo" width="48"><br><b>Empuñadura del abismo</b><br>Llama a un guerrero de sombra.</td><td align="center" width="25%" valign="top"><img src="docs/guia/objetos/HeartOfSatan.png" alt="Corazón de Satán" width="48"><br><b>Corazón de Satán</b><br>Te cura poco a poco. Crece con tu sangre.</td><td align="center" width="25%" valign="top"><img src="docs/guia/objetos/ManifoldShield.png" alt="Escudo de variedad de Riemann" width="48"><br><b>Escudo de variedad de Riemann</b><br>Cada cierto tiempo anula un golpe entero.</td><td align="center" width="25%" valign="top"><img src="docs/guia/objetos/HandOfMidas.png" alt="Mano de Midas" width="48"><br><b>Mano de Midas</b><br>Convierte objetos en oro.</td></tr>
</table>

</details>

También vuelven la poción de poder, el pergamino de infusión mágica y varios encantamientos antiguos.

### Reliquias

<img src="docs/guia/objetos/Relic.png" alt="Reliquia" width="48">

Los monstruos dejan una de vez en cuando. La Hermana Ceniza las usa para bendecir un arma o armadura: +1 cada vez y
hasta tres veces por objeto. Cuestan 1, 2 y 3 reliquias, y nunca quitan el encantamiento ni el glifo.

También puede **dar descanso al dueño de una reliquia**: a cambio de una, ganas fama y +1 de vida máxima, hasta 25 por partida.

### Recetas de alquimia

Además de las recetas de SPD, la olla de alquimia tiene otras que usan lo que ya encuentras en la mazmorra. Las tienes
en la última página de la guía de alquimia, en el diario.

La olla tiene **cinco ranuras**. Desde la olla, abre la guía y **toca una receta**: las ranuras se llenan con lo que tengas y, si
falta algo, te dice qué. Mantén pulsado un objeto de la receta para ver qué es.

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/FisherStew.png" alt="Guiso de pescador" width="48"><b>Guiso de pescador</b><br><i>2 peces + 1 semilla.</i> Llena como una ración y baja la presión.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/CampFeast.png" alt="Banquete de campamento" width="48"><b>Banquete de campamento</b><br><i>Ración + pez + carne.</i> Llena el doble, baja la presión y cura a tus aliados cercanos.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/CalmTea.png" alt="Tisana de calma" width="48"><b>Tisana de calma</b><br><i>Semillas de magoreal y hierbasol.</i> Baja la presión y no la deja subir durante 100 turnos.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/SpeciesTreat.png" alt="Golosina de especie" width="48"><b>Golosina de especie</b><br><i>3 peces raros iguales.</i> Tu mascota se queda para siempre con la forma de ese pez.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/PoisonedBait.png" alt="Cebo envenenado" width="48"><b>Cebo envenenado</b><br><i>Carne misteriosa + semilla de musgopena.</i> Dos cebos: las bestias van a comerlo y se envenenan.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/OilFlask.png" alt="Frasco de aceite" width="48"><b>Frasco de aceite</b><br><i>Carne misteriosa + semilla de florígnea.</i> Tres frascos. El charco arde de golpe con cualquier llama.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/PortableBarrel.png" alt="Barril portátil" width="48"><b>Barril portátil</b><br><i>Bomba + frasco de aceite.</i> Se coloca, se recoge y abre paredes agrietadas al explotar.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/RandomGem.png" alt="Gema al azar" width="48"><b>Gema al azar</b><br><i>3 gemas distintas del mismo grado.</i> Una gema de un grado más.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/PactSap.png" alt="Savia de pacto" width="48"><b>Savia de pacto</b><br><i>Un bastón de invocación.</i> Refuerza otro bastón hasta +3.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/BladeOil.png" alt="Aceite de filo" width="48"><b>Aceite de filo</b><br><i>Gema tallada + gota de Gú.</i> Dos aceites: 50 golpes con el efecto de esa gema, sin gastar un engarce.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/HolyWater.png" alt="Agua bendita" width="48"><b>Agua bendita</b><br><i>Reliquia + poción de pureza.</i> Tres frascos: queman a muertos vivientes y demonios, y te quitan los efectos dañinos.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/WeatherBottle.png" alt="Botella de clima" width="48"><b>Botella de clima</b><br><i>Poción de nubes de tormenta + semilla.</i> Cambia el clima del piso durante 120 turnos.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/GemCollar.png" alt="Collar engarzado" width="48"><b>Collar engarzado</b><br><i>Collar de colmillos + gema.</i> Los golpes de tu aliado tienen el efecto de la gema.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/MeltGear.png" alt="Metal líquido" width="48"><b>Metal líquido</b><br><i>Un casco o un escudo.</i> Repara tus armas arrojadizas.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/Gauntlet.png" alt="Guantelete del infinitivo" width="48"><b>Guantelete del infinitivo</b><br><i>5 anillos.</i> Lleva una gema de cada clase y sabe <a href="#gemas-y-engarces">chasquear</a>.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/objetos/RadiantAnkh.png" alt="Ankh radiante" width="48"><b>Ankh radiante</b><br><i>2 ankhs + semilla de hierbasol.</i> Si vas a morir, vuelves con toda la vida y ciega a los enemigos que ves.</td>
</tr>
</table>

- **Fundir equipo:** un arma o armadura te devuelve sus gemas y metal líquido, y su encantamiento o glifo queda en una runa
  para ponérselo a otra pieza. Las mejoras se pierden. Nada se puede fundir si lo llevas puesto ni si está o puede estar
  maldito.
- **Clima:** la semilla decide el resultado. La de hongohielo da humedad, la de florígnea aire seco y la de ciegahierba niebla.

## Mascotas y aliados

<p align="center">
  <img src="docs/guia/pantallas/petshop.png" alt="La tienda de mascotas de la Domadora" width="23%">
  <img src="docs/guia/pantallas/orders.png" alt="Las órdenes que puedes dar a una mascota" width="23%">
  <img src="docs/guia/pantallas/tree.png" alt="El árbol de habilidades de una mascota" width="23%">
  <img src="docs/guia/pantallas/recruiter.png" alt="El reclutador y sus mercenarios" width="23%">
</p>

La Domadora, en los pisos 2 a 4, te regala una rata y vende otros animales. Puedes llevar dos. Van vestidos y con un aro
azul en el suelo para que no los confundas con los salvajes.

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/PetSprites_Rat.gif" alt="Rata" width="72"><b>Rata</b><br>La primera, y es gratis.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/PetSprites_Crab.gif" alt="Cangrejo" width="72"><b>Cangrejo</b><br>Más vida y mucha más armadura.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/PetSprites_Bat.gif" alt="Murciélago" width="72"><b>Murciélago</b><br>Vuela, es muy rápido y se cura al morder.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/PetSprites_Spider.gif" alt="Araña" width="72"><b>Araña</b><br>Sus mordiscos dejan lisiado.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/PetSprites_Snake.gif" alt="Serpiente" width="72"><b>Serpiente</b><br>Muy difícil de golpear, y envenena.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/PetSprites_Salamander.gif" alt="Salamandra" width="72"><b>Salamandra</b><br>Inmune al fuego, y lo reparte.</td>
</tr>
</table>

<img align="right" hspace="8" src="docs/guia/pantallas/ally-bag.png" alt="La carga de una mascota y tu mochila en la misma ventana" width="26%">

- **Órdenes:** mantén pulsado a un aliado, o usa la habilidad Órdenes, para que te siga, espere, ataque, explore o se retire. No
  gasta turnos.
- **Niveles:** ganan experiencia hasta el nivel 10 y eligen habilidades en un árbol. Desde el 3 siempre ves dónde están y
  lo que tienen alrededor. Desde el 5 cargan objetos, y las
  mascotas huyen en vez de morir. En el 10, si les mandas explorar, te traen el botín que encuentran. Si uno cae, lo que
  cargaba aparece a tus pies.
- **Equipo y carga:** cada aliado tiene su pestaña en tu mochila, con sus cosas y las tuyas en la misma ventana. Toca un
  objeto para pasarlo al otro lado.
- **Peces:** pesca con la caña y dales de comer. Los comunes curan, los raros las transforman un tiempo y el dorado las
  deja así para siempre.
- **Cautivos:** en algunos pisos hay monstruos encadenados. Libéralos y pelearán contigo.
- **Mercenarios:** en los pisos 3, 13, 23, 33 y 43 un reclutador ofrece espadachín, arquera, mago de hielo y sanador. Los
  mejores solo siguen a héroes con fama.

<br clear="right">

### Dragones

Cinco colgantes llaman a un pequeño dragón que crece contigo, obedece órdenes y tiene su propio árbol de habilidades. Aparecen
desde el piso 5, y a veces los guarda un jefe. Si el dragón cae, su colgante lo llama de nuevo tras 250 turnos.
Con los cinco fusionados, el dragón pasa a ser una habilidad que activas y apagas: si cae, vuelve solo al descansar.
Cada colgante que encuentras hace más probable el siguiente.

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/DragonFire.gif" alt="Dragón de fuego" width="72"><b>Dragón de fuego</b><br>Prende fuego a cuatro casillas.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/DragonWater.gif" alt="Dragón de agua" width="72"><b>Dragón de agua</b><br>Empuja, frena y apaga llamas.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/DragonPoison.gif" alt="Dragón venenoso" width="72"><b>Dragón venenoso</b><br>Envenena de lejos.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/DragonIce.gif" alt="Dragón de hielo" width="72"><b>Dragón de hielo</b><br>Enfría y frena.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/DragonShadow.gif" alt="Dragón de sombra" width="72"><b>Dragón de sombra</b><br>Ciega y debilita.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/DragonFive.gif" alt="Dragón de Cinco Cabezotas" width="128"><b>Dragón de Cinco Cabezotas</b><br>Reúne los cinco colgantes y fusiónalos. Sus cabezas se turnan para echar los cinco alientos y tiene el doble de vida.</td>
</tr>
</table>

## Personajes

No salen todos en cada partida. Los reconoces por el **círculo verde** bajo sus pies: puedes hablar o comerciar con ellos.

<table>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/Tamer.gif" alt="Domadora" width="72"><b>Domadora</b><br>Regala una mascota, y vende animales y peces.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/SisterAsh.gif" alt="Hermana Ceniza" width="72"><b>Hermana Ceniza</b><br>Bendice tu equipo a cambio de reliquias, da descanso a sus dueños y te pide que defiendas sus santuarios.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/Hunter.gif" alt="El Cazador" width="72"><b>El Cazador</b><br>Paga por matar a la bestia que marque, o a la que se esconde y hay que rastrear.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/Chronicler.gif" alt="El Cronista" width="72"><b>El Cronista</b><br>Abre espejos a los jefes antiguos. Con sus cinco fragmentos hay un gran premio.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/Cartographer.gif" alt="Cartógrafa" width="72"><b>Cartógrafa</b><br>Vende mapas, sabe dónde se abren los caminos alternos y busca la bitácora de su bisabuelo.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/Bard.gif" alt="Bardo" width="72"><b>Bardo</b><br>Tres canciones por partida. La primera es gratis.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/WanderingAlchemist.gif" alt="Alquimista errante" width="72"><b>Alquimista errante</b><br>Brebajes por reliquias, y recetas que la mazmorra olvidó.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/RelicTrader.gif" alt="Mercader de reliquias" width="72"><b>Mercader de reliquias</b><br>Cambia reliquias por oro, gemas, varitas o artefactos, y vende la <a href="#objetos-que-se-unen">brújula de Ilsa</a>.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/Prisoner.gif" alt="Prisionero encadenado" width="72"><b>Prisionero encadenado</b><br>Vence a sus guardias y peleará a tu lado. Te deja su <a href="#objetos-que-se-unen">grillete roto</a>.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/LostAdventurer.gif" alt="Aventurero perdido" width="72"><b>Aventurero perdido</b><br>Llévalo vivo hasta la escalera.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/Rival.gif" alt="Tu rival" width="72"><b>Tu rival</b><br>Baja a la vez que tú. Cómprale, contrátalo o pelea con él.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/FallenEcho.gif" alt="Eco de un héroe caído" width="72"><b>Eco de un héroe caído</b><br>Tu héroe anterior pide venganza.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/Recruiter.gif" alt="Reclutador" width="72"><b>Reclutador</b><br>Mercenarios a cambio de oro.</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/TwinAltar.gif" alt="Altares gemelos" width="72"><b>Altares gemelos</b><br>Intercambian las mejoras de dos objetos, una vez.</td>
</tr>
<tr>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/Gambler.gif" alt="Apostador" width="72"><b>Apostador</b><br>Dados y bolsas misteriosas. Viene apagado: actívalo en "Contenido nuevo".</td>
<td width="50%" valign="top"><img align="left" hspace="8" src="docs/guia/personajes/TrinketForge.gif" alt="Forja de ornamentos" width="72"><b>Forja de ornamentos</b><br>En la ciudad enana o en las salas demoníacas. Le quita la <a href="#forja-de-ornamentos">desventaja</a> a un ornamento +3 a cambio del 30% de tu vida máxima.</td>
</tr>
</table>

<p align="center"><img src="docs/guia/personajes/espejos-del-eco.gif" alt="Espejos del eco: Goo, Tengu, DM-300, Rey enano, Yog-Dzewa y uno roto" width="396"></p>

**Espejos del eco:** cada espejo del Cronista muestra al jefe antiguo que espera dentro. Entra en él para pelear y ganar
su fragmento. Cuando lo vences, el espejo se rompe.

Siguen el fantasma triste, el artesano de varitas, el herrero troll, el diablillo y los tenderos de SPD. En una región nueva
por partida han secuestrado al tendero: si lo liberas, te hace un 20 % de descuento.

Si mueres, tu siguiente héroe encuentra en el piso 1 el mejor objeto del anterior.

## Historia y misiones personales

El Amuleto llama a la gente en sueños y promete a cada uno lo que más le falta. Por eso bajaron casi todos los que
encuentras: hablan de ello, y lo que dicen cambia en cada visita, según a quién has ayudado y qué jefe has vencido.

<p align="center">
  <img src="docs/guia/pantallas/farewell.png" alt="Los suyos despiden al Exiliado en una cueva" width="23%">
  <img src="docs/guia/pantallas/mission.png" alt="Los pasos de una misión personal en el diario" width="23%">
  <img src="docs/guia/pantallas/dream.png" alt="Elegir si aceptar o rechazar el sueño del Amuleto" width="23%">
  <img src="docs/guia/pantallas/scene.png" alt="Una escena: la gente a la que ayudaste sale contigo a la superficie" width="23%">
</p>

- **La despedida:** con el tutorial completado, cada partida empieza en un lugar pequeño donde los suyos despiden al
  héroe. Toca a cada uno para escucharlo, o baja directamente por la escalera.
- **El encargo:** uno de ellos te pide algo, salvo al Conjurador. Si aceptas y lo cumples, abres el paquete que te dio y
  te quedas con una de tres cosas.
- **La misión personal:** cada uno de los 17 héroes tiene la suya, en tres etapas que empiezan a partir de los pisos 2, 11 y
  22. No va de matar: hay que encontrar cosas, compartir comida, aguantar, llegar a tiempo o responder a preguntas.
  Lo que averiguas queda escrito en el diario.
- **El recuerdo de casa:** un objeto que ayuda más con cada etapa. Es una habilidad: funciona sola y no ocupa hueco.
- **El sueño:** al terminar la tercera etapa, el Amuleto te ofrece cumplir tu deseo. Si lo rechazas, el recuerdo llega a su
  máxima fuerza. Si lo aceptas, se rompe y te da 2 pergaminos de mejora.
- **Dos finales:** usar el Amuleto abajo cumple tu deseo, a su manera. Subirlo a la superficie apaga el sueño, y cuenta
  qué fue de quienes ayudaste, qué fue de quienes quedaron abajo y qué te espera en casa.
- **Las escenas:** el sueño de cada héroe antes de partir, el final de varias misiones, el de tu misión personal y los dos
  finales se cuentan con escenas animadas. Avanzan con un toque y se pueden saltar. Para volver a verlas, abre el diario, en
  notas de aventura, pestaña "Historia": ahí están las de todo lo que ya has vivido, también en partidas empezadas. Se
  apagan en "Contenido nuevo".
- **La bitácora del agrimensor:** hace tres generaciones la ciudad mandó una expedición a dibujar la mazmorra. En las cinco regiones
  nuevas quedan 15 páginas de su bitácora: las de Bram Ren, que se volvió en el hielo, y las de Ilsa, la dibujante, que siguió
  bajando sola. Encuentras una por región y partida, y se quedan en el diario, en la pestaña "Historia", para siempre.
  Llévaselas a la Cartógrafa, su bisnieta: las lee y te dibuja el piso gratis.

Si subes con el Amuleto en la mochila, cada personaje que encuentres te dice algo de él.

Si pasas de largo de algo de tu misión, vuelve a aparecer unos pisos más abajo. La despedida, las misiones y la bitácora se
apagan por separado en "Contenido nuevo", en "NPC y misiones".

### Notas de aventura

El diario separa las **misiones**, los **pisos** y **tus notas**. Cada misión dice qué toca hacer y a qué piso ir. Al
tocarla ves todos sus pasos, el premio que da y un botón para encontrarla en el mapa de rutas. En los retos ya ganados dice
también dónde quedó el premio: las habilidades no van a la mochila, sino al botón de habilidades.

<p align="center">
  <img src="docs/guia/pantallas/notes.png" alt="La lista de misiones del diario, con lo que toca hacer en cada una" width="30%">
</p>

### Historial de mensajes

¿Se fue un mensaje antes de que lo leyeras? El botón "Historial de mensajes" del menú de partida guarda los últimos 2500, con
sus colores, el piso y el turno. Se abre por el más reciente.

### Medallas

<p align="center">
  <img src="docs/guia/pantallas/badges.png" alt="Todas las constelaciones de medallas" width="30%">
  <img src="docs/guia/pantallas/badges-sword.png" alt="La constelación de la Espada, con cuatro medallas ganadas" width="30%">
</p>

En el diario, tus medallas forman un cielo de **14 constelaciones**: la Espada para el combate, la Corona para los jefes,
el Lobo para los aliados, la Encrucijada para los caminos alternos, el Corazón para la gente y la historia... Cada medalla
enciende su estrella y te enseña qué piden las de alrededor. Las uniones son una guía: puedes ganarlas en cualquier orden.

Arrastra para moverte, pellizca para acercarte o alejarte y toca la **lupa** para ver el cielo entero. Las flechas pasan de
una constelación a otra.

## Una mazmorra viva

<p align="center">
  <img src="docs/guia/pantallas/oath.png" alt="Un altar de juramento con tres opciones" width="23%">
  <img src="docs/guia/pantallas/legacy.png" alt="Elegir cómo cambia la región siguiente" width="23%">
  <img src="docs/guia/pantallas/details.png" alt="Los detalles del héroe: fama, combate y conjuntos" width="23%">
  <img src="docs/guia/pantallas/guide.png" alt="La guía dentro del diario" width="23%">
</p>

### Los elementos se combinan

| Si juntas | Pasa esto |
|---|---|
| Fuego y gas tóxico | Explota |
| Fuego y aceite | Arde toda la mancha |
| Fuego junto al agua o al hielo | Sale vapor que quema |
| Poción de fuego sobre el agua, con una barricada al lado | El agua apaga las llamas, pero la barricada se quema |
| Frío y agua | Hielo: quien lo pisa puede resbalar |
| Electricidad y agua | +50 % de daño a todo lo que esté dentro, tú incluido |
| Un golpe o una chispa y un barril | Explota |

Muchos enemigos reciben un 50 % más de daño de un elemento. Los más listos evitan el fuego y el gas, corren al agua si
arden y usan el terreno si sus poderes se lo permiten. Las bestias malheridas pueden pedir ayuda una vez por piso.

Si un piso tiene respiraderos tóxicos que nunca se cierran, también tiene una **sala de control**. Vence a su guardián,
más duro cuanto más hondo estés, y el panel los cierra para siempre.

### Pozos mágicos

Cada pozo se reconoce por lo que lo rodea, y al examinarlo te dice cómo se usa:

| Alrededor del pozo | Qué hace |
|---|---|
| Flores | Cura al beber de él |
| Velas | Identifica lo que llevas |
| Círculo ritual violeta | Transmuta un objeto: al pisarlo se abre tu mochila para elegir cuál. Una gema sube un grado y hasta tres pociones o pergaminos iguales se vuelven exóticos |

### El piso cambia mientras lo recorres

- **Clima:** a ratos hay humedad, aire seco o niebla.
- **Día y noche:** de noche ves menos. La linterna, una habilidad que se activa y se apaga, ayuda, pero te delata. Con el reloj de arena del tiempo lleno puedes gastar
  toda su carga en traer el amanecer, que quema a los no muertos a la vista y despierta a todos, o el anochecer. Da hambre.
- **Sucesos:** una manada de paso, un nido de plaga o un asalto a la tienda.
- **Luz:** las antorchas y los rayos de sol te delatan y debilitan a los muertos vivientes. Las llamas iluminan la sala y todo proyecta
  sombra, y quien sale del agua deja huellas que se secan y la hierba se dobla al pasar; en Contenido nuevo > Interfaz > Gráficos eliges cuánta (alto, bajo, apagado o automático).
- **Jefes:** cuando muere uno, eliges cómo cambia la región siguiente: invierno, ríos de sangre o sol muerto.
- **Facciones:** gnolls, enanos y muertos vivientes recuerdan a quién matas, y pueden ofrecerte una tregua.
- **Cebo:** lanza carne o pescado, y las bestias dejan de perseguirte para comer.

### Festividades

Veintiséis fiestas de todo el mundo cambian la mazmorra en sus fechas, según el reloj de tu móvil y sin internet. La mayoría
deja un objeto en los pisos que aún no has visitado, y cada objeto cuenta la tradición de la que viene. Si te pierdes una,
abre _Contenido nuevo, Mochila y objetos, Calendario de fiestas_ y déjala puesta el tiempo que quieras.

<img src="docs/guia/pantallas/calendario.png" alt="El calendario de fiestas" width="300">

| | |
|---|---|
| <img src="docs/guia/objetos/FEST_SETSUBUN.png" alt="" width="32"> **Setsubun**<br>Granos de la fortuna: los enemigos cercanos huyen. | <img src="docs/guia/objetos/FEST_LUNAR.png" alt="" width="32"> **Año Nuevo Lunar**<br>Petardos: atraen a los enemigos y ciegan a los que están cerca. |
| <img src="docs/guia/objetos/FEST_CARNIVAL.png" alt="" width="32"> **Carnaval de Barranquilla**<br>Bolsa de maicena: ciega a quienes tienes al lado. Además, una comparsa cruza un piso. | <img src="docs/guia/objetos/FEST_EID.png" alt="" width="32"> **Eid al-Fitr**<br>Galletas de dátil: alimentan, el doble si tienes hambre, y bendicen a tus aliados. |
| <img src="docs/guia/objetos/FEST_NOWRUZ.png" alt="" width="32"> **Nowruz**<br>Brotes de año nuevo: junto al agua, se llevan una maldición. | <img src="docs/guia/objetos/FEST_HOLI.png" alt="" width="32"> **Holi**<br>Polvo de colores: siempre ves dónde están los enemigos teñidos. |
| <img src="docs/guia/objetos/FEST_EASTER.png" alt="" width="32"> **Pascua**<br>Huevo pintado: con tres nace un pollito que te trae semillas. | <img src="docs/guia/objetos/FEST_SONGKRAN.png" alt="" width="32"> **Songkran**<br>Cuenco de agua perfumada: apaga el fuego y te lava. |
| <img src="docs/guia/objetos/FEST_MIDSUMMER.png" alt="" width="32"> **Fiesta del solsticio**<br>Siete flores: duermes y ves a todas las criaturas del piso. | <img src="docs/guia/objetos/FEST_MATARIKI.png" alt="" width="32"> **Matariki**<br>Cometa de pájaro: te enseña el piso desde arriba. |
| <img src="docs/guia/objetos/FEST_ENKUTATASH.png" alt="" width="32"> **Enkutatash**<br>Margaritas amarillas: regálalas y recibes algo a cambio. | <img src="docs/guia/objetos/FEST_FRIENDSHIP.png" alt="" width="32"> **Amor y Amistad**<br>Dulce: un amigo secreto te deja uno por piso. |
| <img src="docs/guia/objetos/FEST_MID_AUTUMN.png" alt="" width="32"> **Medio Otoño**<br>Pastel de luna: te cura a ti y a tus aliados. | <img src="docs/guia/objetos/FEST_DIWALI.png" alt="" width="32"> **Diwali**<br>Lámpara de aceite: enseña puertas y trampas ocultas. |
| <img src="docs/guia/objetos/FEST_HALLOWEEN.png" alt="" width="32"> **Halloween**<br>Máscara de calabaza: los enemigos de una clase te toman por uno de los suyos. | <img src="docs/guia/objetos/FEST_DAY_OF_DEAD.png" alt="" width="32"> **Día de Muertos**<br>Pétalos de cempasúchil: marcan el camino a la escalera. |
| <img src="docs/guia/objetos/FEST_CANDLES.png" alt="" width="32"> **Día de las Velitas**<br>Velita: iluminan y alejan a las sombras. | <img src="docs/guia/objetos/FEST_HANUKKAH.png" alt="" width="32"> **Janucá**<br>Perinola de Janucá: cuatro letras deciden cuánto oro ganas. |
| <img src="docs/guia/objetos/FEST_CHRISTMAS.png" alt="" width="32"> **Navidad**<br>Regalo envuelto: mejor si lo abres cuando caiga el jefe de la región. | <img src="docs/guia/objetos/FEST_NEW_YEAR.png" alt="" width="32"> **Año Nuevo**<br>Muñeco de año viejo: rellénalo, quémalo y explota. |

En _Reyes Magos_, Melchor, Gaspar y Baltasar te ofrecen tres regalos y eliges uno. En la _Independencia de Colombia_ hay
una cancha de tejo en cada región, con tres tiros. Quien roba en una tienda en Navidad encuentra carbón en su regalo.

### Presión

La barra violeta bajo tu vida sube con los sustos, los golpes fuertes, el hambre y la oscuridad. Baja al matar, comer,
descansar y con luz. Desde 70 apuntas y esquivas un 10 % peor. En 100 pierdes vida poco a poco.

### Juramentos

En los pisos 1, 11, 21, 31 y 41 un altar te ofrece tres reglas, como no comer, no usar varitas o no leer pergaminos. Si
cumples la que elijas hasta que caiga el jefe, te llevas una ventaja para el resto de la partida. Puedes juntar cinco.

### Fama y maestrías

- **Fama:** la dan los jefes, los campeones, las misiones y los pisos nuevos. Cada rango suma un 2 % de vida máxima y
  baja los precios un 2 %.
- **Maestrías:** cada tipo de arma mejora al vencer 8, 25 y 50 enemigos con ella: precisión, daño y un efecto propio. Cada
  arma única tiene además su propio nivel: +1 a los 10, 25 y 50 enemigos vencidos con ella. Las armaduras únicas suben
  igual, con los enemigos que caen mientras las llevas puestas.
- **Bestiario:** cuantos más enemigos de un tipo mates, más sabrás de él: datos a los 5, debilidades a los 15 y qué suelta
  a los 30.

---

# El proyecto

Cada versión trae sus **notas de parche** dentro del juego, en "Cambios". La lista técnica completa está en
[docs/fork/CHANGES.md](docs/fork/CHANGES.md). ¿Un fallo? El juego tiene un botón "Reportar un bug" en el menú.

El menú también tiene un "Registro de partida" con lo que te hizo daño y lo que te curó en cada piso. Compártelo si quieres
ayudar a equilibrar el juego: no dice quién eres. También puede enviarse solo al terminar cada partida, si
aceptas cuando el juego te lo pregunte.

## Instalar en Android

1. Descarga la última versión desde el móvil:
   [crossroads-pixel-dungeon.apk](https://github.com/joutria/crossroads-pixel-dungeon/releases/latest/download/crossroads-pixel-dungeon.apk).
2. Permite "Instalar apps desconocidas" para tu navegador o gestor de archivos y ábrela.

Después el propio juego descarga las versiones nuevas y te deja elegir cuándo instalarlas. Mientras baja una, el menú
principal y el de la partida tienen un botón con el porcentaje; tócalo para ver el tamaño, la velocidad y lo que falta.

Se instala **al lado** del SPD oficial (paquete `com.shatteredpixel.shatteredpixeldungeon.indev`), con
partidas guardadas separadas, así que no pierdes nada del juego original.

Este APK es la **versión beta**: recibe antes cada versión nueva, para quienes la prueban. Cuando el juego esté en
Google Play, esa será la versión para todos. Las dos se instalan juntas y cada una guarda sus partidas; para pasar tu
progreso de una a otra usa _Ajustes, Datos, Respaldar y Restaurar_ (los pasos están en
[docs/fork/PLAY_STORE.md](docs/fork/PLAY_STORE.md)).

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

### Menú de desarrollo
Un botón "Dev menu" en el menú de partida para probar cosas: crear objetos y enemigos, colocar gases y
elementos, modo dios, curar, subir de nivel, revelar el mapa, teletransportarse y saltar a cualquier piso.
Su buscador encuentra cualquier cosa por nombre, tema o tipo: "contra veneno", "varita hielo", "enemigos inmunes al fuego".
Viene activado en la versión de PC y para quien ya jugaba en Android antes de la v1.10.8. En instalaciones nuevas está
apagado: se activa en "Contenido nuevo", en el menú principal.

### El código

- **Organización del código:** en capas. `core/` es Shattered, `addons/` lo que viene de cada una de las otras versiones y
  `crossroads/` lo nuestro, que decide qué piezas entran y en qué orden ([docs/fork/LAYERS.md](docs/fork/LAYERS.md)). Los archivos de SPD solo llevan
  enganches de una línea marcados con `//fork:`, para que las actualizaciones de SPD den pocos conflictos.
  Las llamadas de SPD a lo que cambiamos (el Rey Rata, los ornamentos, los pisos de nuestras regiones) van a lo nuestro al
  compilar, aunque SPD las escriba de nuevo: es nuestro `!important` ([docs/fork/REDIRECTS.md](docs/fork/REDIRECTS.md)).
  Los interruptores de cada función están en `fork/ForkSettings.java`, los textos en
  `core/src/main/assets/messages/custom/` y los sprites en `core/src/main/assets/custom/`.
- **Firma del APK:** la versión de GitHub y la de Google Play, y la clave de cada una, en [docs/fork/SIGNING.md](docs/fork/SIGNING.md).
- **Actualizar a una nueva versión de SPD:** se fusionan las etiquetas de versión oficiales (`v4.1.0`, ...)
  con `tools/sync-upstream.sh`. Pasos en [docs/fork/UPDATING.md](docs/fork/UPDATING.md).
- **Compilar:** cada push genera un APK y la versión de PC con GitHub Actions (`.github/workflows/build-apk.yml`
  y `build-desktop.yml`). En local, `./gradlew -Pindev desktop:jpackageImage` crea la versión de PC de prueba. Para
  compilar en tu ordenador sirven las guías originales de SPD:
  [Primeros pasos](docs/getting-started.md),
  [Android](docs/compiling-for-android.md),
  [Escritorio](docs/compiling-for-desktop.md).
- **Esta guía:** cuándo y cómo ponerla al día, en [docs/fork/GUIDE.md](docs/fork/GUIDE.md). Las imágenes están en
  `docs/guia/` y salen del propio juego.
- **Notas de parche:** cómo añadir una, en [docs/fork/PATCH_NOTES.md](docs/fork/PATCH_NOTES.md).
- Más guías de SPD en `docs/`: [mensajes](docs/working-with-messages.md),
  [sprites](docs/working-with-sprites.md) y
  [cambios recomendados para versiones propias](docs/recommended-changes.md).

## Créditos y licencia

- [Shattered Pixel Dungeon](https://github.com/00-Evan/shattered-pixel-dungeon), de Evan Debenham
  (Shattered Pixel). Si te gusta el juego, compra o apoya la
  [versión oficial](https://shatteredpixel.com/shatteredpd/).
- Basado a su vez en [Pixel Dungeon](https://github.com/00-Evan/pixel-dungeon-gradle), de
  [Watabou](https://watabou.itch.io/).
- Héroes, criaturas, objetos, sprites e ideas de otras versiones, todas GPL-3.0:
  [Darkest Pixel Dungeon](https://github.com/egoal/darkest-pixel-dungeon),
  [Remixed Dungeon](https://github.com/NYRDS/remixed-dungeon),
  [Re-ARranged Pixel Dungeon](https://github.com/Hoto-Mocha/Re-ARranged-Pixel-Dungeon),
  [Cursed Pixel Dungeon](https://github.com/Smujb/cursed-pixel-dungeon),
  [Magic Ling Pixel Dungeon](https://github.com/LingASDJ/Magic_Ling_Pixel_Dungeon),
  [Summoning Pixel Dungeon](https://github.com/TrashboxBobylev/Summoning-Pixel-Dungeon),
  [Rat King Pixel Dungeon 2](https://github.com/Zrp200/rkpd2) (con la portada del Rey Rata, de
  [Prolich Art](https://www.artstation.com/prolichart)),
  [Renewed Pixel Dungeon](https://github.com/RetroDevXP/renewed-pixel-dungeon) y
  [Yet Another Pixel Dungeon](https://github.com/ConsideredHamster/YetAnotherPixelDungeon).
- Solo ideas: Experienced Pixel Dungeon y Skillful Pixel Dungeon.
- Agradecimiento especial a **Mario Montalvo**, por probar el juego y proponer ideas.

Quién hizo cada cosa y con qué licencia, también los sonidos, las letras y las bibliotecas: [CREDITS.md](CREDITS.md).

Licencia GPL-3.0, igual que SPD. Ver [LICENSE.txt](LICENSE.txt).
