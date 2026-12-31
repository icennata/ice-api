# Ice API

A small, honest event API for Fabric 1.21 / Java 21.

By **Icen** · discord **icennator**

---

## Quickstart

```java
import static net.iceapi.Ice.*;
import net.iceapi.event.events.BlockBreakEvent;

on(BlockBreakEvent.class, e -> {
    if (e.state.getHardness(e.world, e.pos) > 50f) e.cancel();
});
```

That's the whole API. One static import, three verbs: `on`, `fire`, `close`.

Prefer method references? Every event has a `listen()` shortcut:

```java
BlockBreakEvent.listen(this::onBreak);
```

Unsubscribe later:

```java
Subscription sub = on(BlockBreakEvent.class, this::onBreak);
// ...
sub.close();
```

## Install

**Ice Installer** (recommended):

```
java -jar ice-installer-0.1.0.jar
```

**Manual**: install [Fabric Loader](https://fabricmc.net/use/installer/), drop `ice-api-0.1.0.jar` into `.minecraft/mods/`.

## Register a module

In your `fabric.mod.json`:

```json
"entrypoints": {
  "ice-api:module": ["com.you.MyModule"]
}
```

## Build

```
./gradlew build
```

## Site

[icennata.github.io/ice-api](https://icennata.github.io/ice-api/)

## License

MIT — © Icen · discord: icennator
