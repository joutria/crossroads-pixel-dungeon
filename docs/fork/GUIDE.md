# La guía del README

El README lleva una guía ilustrada del juego. Tiene que contar siempre el juego que hay en `master`: si un cambio la
deja vieja, el mismo PR la actualiza.

## Qué obliga a tocarla

| Si cambias | Revisa en el README |
|---|---|
| Héroes o subclases | "Héroes" y los números de la portada |
| Regiones, pisos, jefes o enemigos (también su vida o su debilidad) | "El descenso", la tabla de regiones y "El Abismo" |
| Zonas opcionales, cómo se abren o el mapa de rutas | "Caminos alternos" |
| Gemas, equipo, recetas de alquimia, conjuntos, bastones, varitas, bombas, armas o artefactos | "Equipo y objetos" |
| Lo que se aprende en vez de llevarse | "Habilidades aprendidas" |
| Lo que hacen dos objetos al llevarlos juntos | "Objetos que se unen" |
| El aspecto de los pisos o sus salas | "Excavados en la roca" |
| Mascotas, órdenes, mercenarios o NPC | "Mascotas y aliados" y "Personajes" |
| Elementos, clima, presión, juramentos, fama, maestrías o bestiario | "Una mazmorra viva" |
| Fiestas, sus objetos o sus fechas | "Festividades" |
| Medallas o sus constelaciones | "Medallas" |
| El aspecto de una pantalla que sale en la guía | Su captura en `docs/guia/pantallas/` |
| La versión base de SPD, la instalación o las descargas | "Base actual" y "El proyecto" |

No hace falta tocarla por arreglos internos, ajustes pequeños de equilibrio que la guía no menciona ni textos sueltos.

## Cómo escribirla

- En español, con frases cortas y consejos útiles. Un enemigo o un objeto, una o dos frases.
- Los nombres, la vida y los pisos se copian del juego, no de memoria: textos en
  `core/src/main/assets/messages/` y pisos tal como se ven en pantalla.
- Los enemigos van dentro de `<details>` para que la página no se haga eterna.

## Imágenes

Están en `docs/guia/`, en una carpeta por tipo. Salen del propio juego: sprites ampliados sin suavizar (GIF si se mueven)
y capturas de pantalla en español.

- En las tablas, la imagen va en la misma celda que su texto: en una celda sola, GitHub la encoge hasta que no se ve.
- **Sprites:** PNG o GIF con fondo transparente, ampliados un número entero de veces.
- **Pantallas:** capturas de móvil en vertical, sin el menú de desarrollo.
- **Regiones:** GIF de una escena con sus enemigos y sin interfaz.
- Borra las imágenes que dejen de usarse.
