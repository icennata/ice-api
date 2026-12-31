# Ice API

**Fabric-style modular hook & event API for Minecraft 1.21 / Java 21.**

Built by **Icen** · discord: **icennator**

---

## Features

- **Event bus** — type-safe `subscribe` / `post`, cancellable events, thread-safe dispatch.
- **Module registry** — register modules by id, auto-discover from `fabric.mod.json` entrypoints.
- **Mixin hooks** — HEAD-inject on `Block.onBreak` fires `BlockBreakEvent`.
- **Ice Installer** — Swing installer, resolves latest Fabric loader, writes launcher profile, drops the jar.

## Install

### Ice Installer (recommended)

```
java -jar ice-installer-0.1.0.jar
```

### Manual

Install [Fabric Loader](https://fabricmc.net/use/installer/), drop `ice-api-0.1.0.jar` into `.minecraft/mods/`.

## Use

```java
IceAPI.EVENTS.subscribe(BlockBreakEvent.class, e -> {
    if (e.state.getHardness(e.world, e.pos) > 50f) e.cancel();
});
```

## Build

```
./gradlew build
```

## Site

[icennata.github.io/ice-api](https://icennata.github.io/ice-api/)

## License

MIT — © Icen · discord: icennator
