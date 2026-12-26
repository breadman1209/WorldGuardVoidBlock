# WorldGuardVoidBlock

A lightweight Paper plugin that disables vanilla falling-block gravity inside selected WorldGuard regions.

## Requirements

- Paper 1.21.11
- WorldGuard 7.0.14
- Java 21 or newer

## Build

```bash
mvn clean package
```

The output is `target/WorldGuardVoidBlock.jar`.

## Install

1. Install WorldGuard.
2. Place `WorldGuardVoidBlock.jar` in the server's `plugins` folder.
3. Start the server once.
4. Edit `plugins/WorldGuardVoidBlock/config.yml`.
5. Run `/wgv reload` or restart the server.

## Configuration

```yaml
regions:
  world:
    - spawn
    - pvp
  resource_world:
    - protected_builds
```

The keys under `regions` are world names. List the WorldGuard region IDs in which gravity should be suppressed.

## Command

- `/wgv reload`
- Permission: `wgv.reload.perms` (default: op)

No other commands or player permissions are added.

## WorldGuard protection compatibility

This plugin only listens to `BlockPhysicsEvent` and cancels physics updates for gravity-affected materials inside configured regions. It does **not** listen to or modify block-place, block-break, interaction, or WorldGuard protection events. It does not add or change WorldGuard flags, region owners, members, or permissions.

WorldGuard continues to decide whether a player may build or break blocks. For example, a region with `build: deny` remains protected; this plugin does not grant build access.

## Scope

Gravity is suppressed only when the gravity-affected block itself is located inside one of the configured WorldGuard regions. Gravity outside those regions is unchanged.
