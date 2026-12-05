# CLAUDE.md

The **Chronicler engine**: a static site generator in Java that turns an XML-described chronicle into an HTML site (JAXB for binding, Velocity for templating). Public, MIT-licensed, `zandercoach/chronicler-engine`.

The engine holds no content. Each **instance** is a data repo of its own: `chronicler-data-cfk` (private campaign, DSA material, published to dsa.zander.coach) and `chronicler-data-demo` (public, invented, published to chronicler.adaptive-x-ai.org). The engine is the vehicle of the "Adaptive × AI" learning journey; decisions and milestones go to `projects/adaptive-x-ai/research/`, and whoever starts work here reads the latest entry there first.

## Build and run

JDK 21, no local Maven — use the wrapper:

    ./mvnw verify                 build, all tests, all quality gates (what CI runs)
    ./mvnw spotless:apply         fix formatting

The generator, from the engine folder (paths relative to it):

    java -cp "target/classes;<classpath>" coach.zander.chronicler.cli.gen.xml.XmlStaticSiteGeneratorApp \
      --data=../chronicler-data-demo --out=target/chronicler [--images] [--tiles] [--map]

Without arguments it reads `../chronicler-data-cfk` and writes `target/chronicler`. Get the classpath with `./mvnw dependency:build-classpath -Dmdep.outputFile=target/cp.txt`.

## Instance configuration

Everything that differs between instances lives in the data repo's `data/chronicler.xml`, read by `model/ChroniclerConfig`: `title`, `welcome`, `copyright`, `wiki` (`name`, `url`, optional `icon` in the instance's `img/`), `legal` (`imprint`, `privacy`), `map` (`enabled="true"` draws the map with Leaflet and the instance's `av_tiles/`, a TMS pyramid of 256-pixel tiles; then `maxZoom`, the largest level, is required, `minZoom` and `attribution` are optional; otherwise its text is shown), `calendar` (`era`, `before`, `month` with `abbr`, `name`, `days`). Missing `chronicler.xml` or `calendar` stops the generator with a message — never add a silent default that brings instance-specific values back into the engine.

## Where things are

- `cli/gen/xml/` — the generator: reads `chronicler.xml`, then `data.xml` (the calendar goes to JAXB via `setAdapter`), renders `tpl/*.vm` into pages.
- `model/` — plain data: JAXB-annotated entities, `ChronicleCalendar` and `ChronicleDate`. No generator, no beans, no Velocity (enforced).
  A route `waypoint` is one of three: a place (`location=`, its coordinates come from the place; the place and the endeavor list each other), a named point without a page of its own (`name=` with `x`/`y`, labelled on the map), or a bare point (`x`/`y`) that only shapes the line. Any of them may carry `travel` (`land`, `river`, `sea`, several comma-separated, `any`, or `cross` for across country, off every way): how the way is travelled from this point on, until a later point changes it; every endeavor starts at `any`. The engine only reads and validates it; an instance's tool may use it. It stands in an event — the way to that event, or onwards after the last one — and was travelled by that event's members. Each event's way continues from the latest earlier event with a way that one of its members was part of (without members: from the event before), so heroes who part get a line each while the events stay in the order they happened. Members who come from the end of another way meet the others again: that way is extended to the event's last point and ends there; a member who was only absent for a while catches up without a way of their own. `Endeavor.getWays()` gives those lines (`Way`). A place on a way and those who travelled it list each other.
- **Map data from elsewhere** is a `<map>` in `data.xml` (`model/MapData`), typically a file the instance generates with a tool of its own: `route` per endeavor (optional `href`) with a `leg` per event with a way, in the events' order (the way to that event as a line `"x,y x,y …"` in map pixels, from where its heroes came from, optional `miles`), each followed by a `join` per group meeting the others again there (their way from the end of their own to the event's last point), replaces the lines through the waypoints — legs or joins that do not match the events stop the generator, since the map data is older than the endeavor; a hero's miles are the legs and joins on which they reached the events they were part of, shown per endeavor (one figure when all travelled the same, else one line per figure), on the hero's page and on the map page; `place` per location gives a link to another map; `linkText` names those links. The engine never fetches anything: it only draws and links what the instance brings.
- `beans/` — page beans for the templates; `SiteBean` carries instance-wide values.
- `links/` — internal and wiki links; the only package that uses the wiki parser (enforced). In every `description`, `InternalReferenceTagger` links each known name that stands as a word of its own: an ending (s, es, n, en, e, er, ern, erin, im) stays outside the link, compounds are not linked, the longer name wins, existing `[[...]]` links are left alone, and a page never links to its own subject.
- `src/main/resources/tpl/` templates, `static/` CSS, JS and the engine's own icon. Pages with a map (`isMapShown()` on the bean) carry their data in a hidden list inside `.chronicler-map` (`tpl/inc_map.vm`); `static/js/chronicler-map.js` draws it. The map page lists the endeavors oldest first (by date, else their first event's): the newest endeavor is drawn on top in the full colour, older ones fade towards grey, all ways of one endeavor share its colour, and each labelled place takes the colour of its newest way. `static/js/leaflet.js` and `static/css/leaflet.css` are Leaflet 1.9.4, third-party (BSD-2, `leaflet.LICENSE.txt`): replace them whole, never edit them.
- **`be/devijver/wikipedia/` is third-party code** (wikitext parser). Do not rename, tidy, format or analyse it; its form is its provenance. Every gate excludes it.

## Tests

The tests pin down **observed behaviour, not a specification.** A red test means behaviour changed — decide whether that was wanted, then adjust the test, never the other way round.

- `GeneratedPagesApprovalTest` — **golden master** over the fixture (`src/test/resources/fixture/`, invented, German): every page and the page list against `src/test/resources/.../approved/`. On a difference a `*.received.*` file appears; if the change is wanted, rename it to `*.approved.*` — the diff in the pull request is the review.
- `GeneratedSiteInvariantsTest` — rules every page keeps: local links resolve, no Velocity reference printed, entity pages complete and in the index, every event on the pages of those involved, every waypoint one of the three kinds, every place on a way and its travellers listing each other. `-Dchronicler.data=<data repo>` runs it against a real instance; the campaign repo's CI does that on every push.
- `XmlStaticSiteGeneratorCharacterizationTest`, `ChronicleDateTest`, `ArchitectureTest`.

Both files are validated while read, against `src/main/resources/schema/chronicler.xsd` and `chronicler-data.xsd` (`model/xml/SchemaCheck`): an element or attribute the engine does not read, a waypoint outside an event, or a name no list knows stops the generator with every violation, file and line. **A change to what the model reads changes the schema in the same commit**, or real data stops validating.

## The quality frame

`./mvnw verify` runs these gates; CI runs `verify` on every pull request, and `main` requires it.

| Gate | Checks | Baseline |
|---|---|---|
| Spotless | google-java-format | — |
| JaCoCo | line and branch coverage | `coverage.line.minimum`, `coverage.branch.minimum` in `pom.xml` |
| SpotBugs | bugs | `config/spotbugs-baseline.xml` |
| PMD | complexity, dead code, error-prone patterns (`config/pmd-ruleset.xml`) | `config/pmd-baseline.properties` |
| ArchUnit | package boundaries (`ArchitectureTest`) | none — all rules hold |

They are **ratchets**: today's state is the baseline and only getting worse fails. So:

- **A baseline only shrinks.** Fix a baselined finding, then delete its entry. Never add an entry to make a build green — fix the code, or ask Christian.
- **A minimum only rises.** When coverage goes up, raise the minimum in the same pull request (two decimals, rounded down).
- SpotBugs `EI_EXPOSE_REP`/`EI_EXPOSE_REP2` are excluded by policy: models and beans hand out their lists on purpose.
- A new architecture rule the code does not keep yet goes in as `FreezingArchRule.freeze(...)`; its existing violations become the baseline.

## Definition of Done

A change is done when:

1. `./mvnw verify` is green — tests and every gate.
2. The golden master diff, if any, is reviewed and approved on purpose.
3. Where data handling changed: invariants green against the campaign (`-Dchronicler.data=../chronicler-data-cfk`), and campaign and demo regenerated and compared with the output before.
4. Coverage minimum raised if coverage rose; baselines shortened if findings were fixed.
5. This file describes the engine as it now is.

## Working here

- One pull request per change, **straight onto `main`** — no stacked pull requests. Head branches are deleted on merge.
- Commit and push only when Christian asks; that includes local commits.
- **Claude works as Claude Craft** (`claude-craft-agent`), here and in the instance repos: commits, pushes and pull requests under that account, never under Christian's login, so he approves as code owner instead of bypassing. Christian approves and merges; Claude does neither. Per command only, never `gh auth switch`: commit with `git -c user.name="Claude Craft" -c user.email=360632363+claude-craft-agent@users.noreply.github.com`, push with a one-off `-c credential.helper=` that reads the token file, call `gh` with `GH_TOKEN` from it. Token files live in `~` and never appear in output: `.claude-craft-token-zandercoach` for the org repos, `.claude-craft-token` for `chronicler-data-cfk`.
- A formatting-only commit is merged with a merge commit and listed in `.git-blame-ignore-revs` (`git config blame.ignoreRevsFile .git-blame-ignore-revs`).
- Changes that need data on both sides (engine and instances) are merged in the order the pull requests state: an older engine ignores unknown configuration elements, but cannot read new data formats.
