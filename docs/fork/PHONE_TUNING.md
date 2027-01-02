# Phone tuning of light, shadow and water

Jose picked "Phone tuning" on Jan 1 2027, after the third round of graphics (light and shadow, ray casting, glow,
water), because nobody had tried those on a phone yet. This is what makes them cheap enough for phones, and how it
is checked. The code is `crossroads/java/.../fork/graphics/PhoneBudget.java` and small parts of `LightMap`,
`LightField`, `GraphicsSettings` and `Water`.

## What costs what

Measured on the CI machine (tools/checks, a prison, caves, city and halls floor, 3 seeds each, High, 4 texels a
cell, with every flame flickering):

| Floor    | Before: time, sent to the graphics card | After |
|----------|------------------------------------------|-------|
| Sewers   | 0.99 ms, 256 KB a picture                | 0.45 ms, 12 KB |
| Prison   | 0.98 ms, 256 KB                          | 0.44 ms, 120 KB |
| City     | 0.53 ms, 341 KB                          | 0.39 ms, 97 KB |
| Halls    | 0.58 ms, 427 KB                          | 0.27 ms, 53 KB |

Turning the light into bytes cost more than casting the rays, and every picture sent the whole floor's texture again,
up to 30 times a second. A mid-range phone is roughly 3 to 6 times slower than that machine.

## What changed

- **The same bytes, faster** (`LightField.fastByte`): light up to 1, most of a floor, no longer goes through the tone
  map's exponential. The result is exactly the same byte (`PhoneTuningTest.theSamePictureFaster`).
- **Only the screen** (`LightField.view`, `LightMap.view`): lights are worked out only when their reach touches what
  the screen shows plus 3 cells around it. The rest of the floor keeps its picture until the screen comes to it, and
  on the screen the light is exactly as before (`onlyTheScreensLights`).
- **Only the rows that changed** (`LightMap.write`): the texture is made once; after that, only the rows that changed
  go to the graphics card (`glTexSubImage2D`), instead of the whole texture again (`glTexImage2D`). A step of the hero
  sends about a sixth of the rows (`onlyChangedRowsGoToTheGraphicsCard`).
- **A budget** (`PhoneBudget.step`): the light map measures what each picture costs. When it takes more than 6% of
  the time, it is made less often (down to twice a second), so a slow phone keeps all the light and shadow, with
  flames that flicker a little less smoothly, and the game keeps its frames.
- **A speed test picks the quality** (`PhoneBudget.measured`): phones that Shattered alone doesn't already strain
  (Android 8 and up, 192 MB for the game) used to start at Low. Now, once per version of the game, automatic times a
  busy floor (32 flickering lights that cast shadows, 12 things, 4 texels a cell): 2.5 ms or less is High, 8 ms or
  less Low, slower is Off. The best run counts, and it goes on for up to a quarter of a second once, because Android
  interprets a game that was just installed or updated, many times slower than it will run. A new version measures again and forgets what automatic
  learned from slow frames with the old one. A quality the player picked is never changed. On the CI machine the
  test takes about 0.8 ms.
- **Water**: the list of wet cells the hero sees reuses its array instead of making a new one twice a second.

## Not measured here

Nobody has played it on a phone yet: these numbers are from the CI machine. The graphics card's side (how long the
light map, the water and the glows take to draw) can only be seen on a phone.
