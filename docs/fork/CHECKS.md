# Automatic checks

`.github/workflows/checks.yml` runs the tests in `tools/checks` on every pull request and on `master`.
They need neither Android nor a screen, and take about a minute:

```
./gradlew -p tools/checks test
```

- **FloorsTest** plays no turns. It walks whole runs by their stairs (one per hero with every switch on, two as
  shipped, two with every switch off, two with each option profile, two that change profile on every floor, the tutorial,
  the boss rush and Santa's workshop), with the alternate paths and side areas.
  Each floor is made, entered, saved to disk and loaded again. It fails on any exception, also those the game
  catches, on stairs that lead nowhere, on a floor that changes when it is loaded or is never finished, and if the way down stops
  having 51 floors.
- **StraysTest** checks who comes down the stairs with the hero, and that the rivals piled up in older saves go away.
- **SeasonsTest** checks the dates of the holidays of `fork/seasons`, and that each leaves its things on new floors, within reach.
- **WorkshopTest** checks that every run of Santa's workshop has its six elves, Grumblers, letters, belts and upgrades within reach,
  and when each hero look opens.
- **TransmutationWellTest** checks what the well of transmutation gives back: gems, potions and scrolls better, never worse.
- **TextsTest** reads the compiled game for the text keys the code asks for, asks every item, creature, trap,
  plant and visible buff for its name and description, and compares `custom.properties` with
  `custom_es.properties` (same keys, same `%s` and `%d`). Keys built while playing can only be seen if they
  follow a list that `textsOfLists` goes through: heroes, subclasses, talents, feature switches, option profiles, interface styles
  and menu backgrounds.

The same code always gives the same result: seeds are fixed (`Random.fixed`), and there are no holidays. The
"sum of the floors" in the output is the same in every pass. If it ever isn't, find what is random before
trusting the check. To look for rare faults with other seeds:

```
./gradlew -p tools/checks test --tests '*FloorsTest*' -Pruns=100 -Pseed=5000
```

When a check fails: a missing text is fixed in the `.properties` files. `KNOWN` and `SHELLS` in TextsTest are only
for classes whose text the player can never see. A new way down or a new number of floors has to be told to
FloorsTest.
