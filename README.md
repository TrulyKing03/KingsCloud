# KingsCloud

`KingsCloud` is a modular Java cloud runtime for Minecraft networks.

It handles:

- multi-root orchestration and root failover targeting
- hot-loadable module lifecycle (`load`, `unload`, `reload`)
- multi-proxy registry and smart proxy routing
- template creation/versioning and clone-to-runtime deployment
- language bundles with locale fallback + placeholders
- storage abstraction for MongoDB, SQL, and SQLite
- event-driven extension API for custom integrations
- autoscaling recommendations from live proxy pressure

## Supported Platforms

Current runtime adapters:

- `spigot` / Paper-compatible
- `bungeecord`
- `velocity`

## Requirements

- Java `>= 17`
- Internet access for dependency resolution during build
- A Minecraft server/proxy runtime matching your selected platform

## Install / Build

Build all modules and platform jars:

```bash
./gradlew build
```

Shaded runtime jars are generated under:

- `kingscloud-platform-spigot/build/libs/`
- `kingscloud-platform-bungeecord/build/libs/`
- `kingscloud-platform-velocity/build/libs/`

## Quick Start

1. Build the project:

```bash
./gradlew build
```

2. Copy one platform jar into your server's `plugins` folder:

- Spigot/Paper: `kingscloud-platform-spigot-1.0.0.jar`
- BungeeCord: `kingscloud-platform-bungeecord-1.0.0.jar`
- Velocity: `kingscloud-platform-velocity-1.0.0.jar`

3. Start your server once to generate default files:

- `plugins/KingsCloud/config.yml`
- `plugins/KingsCloud/languages/en_US.yml`
- `plugins/KingsCloud/modules/`
- `plugins/KingsCloud/templates/`

4. Run:

```text
/kingscloud status
```

## Runtime Architecture

Project modules:

- `kingscloud-api`: public contracts (managers, events, models)
- `kingscloud-core`: runtime implementations (config, storage, module loader, autoscaler)
- `kingscloud-platform-spigot`: Spigot plugin bootstrap + command adapter
- `kingscloud-platform-bungeecord`: Bungee plugin bootstrap + command adapter
- `kingscloud-platform-velocity`: Velocity plugin bootstrap + command adapter

## Commands

Base command:

```text
/kingscloud <subcommand>
```

Available subcommands:

- `status`: runtime summary (roots, proxies, modules, storage)
- `roots`: list configured roots and state
- `proxies`: list registered proxies and live metrics
- `modules`: list loaded modules
- `modules load <jar>`: load a module jar from `modules/`
- `modules unload <id>`: unload a loaded module
- `modules reload <id>`: reload a loaded module
- `reload`: reload KingsCloud runtime/config

## Configuration

Main file: `plugins/KingsCloud/config.yml`

Top-level sections:

- `nodeId`: manager instance identity
- `defaultLocale`: fallback locale key (for example `en_US`)
- `directories`: relative data folders (`modules`, `templates`, `languages`)
- `roots`: multi-root definitions (`id`, `host`, ports, `weight`, `active`)
- `routing`: proxy selection strategy (`LOWEST_LOAD`, `LOWEST_LATENCY`, `HYBRID`)
- `autoscaling`: group, thresholds, limits, evaluation interval
- `storage`: backend + connection settings

## Storage Backends

Supported providers:

- `MONGODB`
- `SQL`
- `SQLITE`
- `MEMORY` (fallback/testing)

SQLite is the default and stores records in `kingscloud.db`.

## Module System

Each module jar must include `kingscloud-module.json` in the jar root.

Example descriptor:

```json
{
  "id": "example-module",
  "name": "Example Module",
  "version": "1.0.0",
  "mainClass": "dev.example.ExampleModule",
  "dependencies": [],
  "hotReloadable": true
}
```

Main class must implement `dev.trulyking.kingscloud.api.module.CloudModule`.

## Templates

Template features:

- create named template versions from source directories
- resolve template by `name + version`
- clone template to working runtime directory for service boot

## Language System

Language files are YAML bundles under `plugins/KingsCloud/languages/`.

Behavior:

- locale lookup by key
- fallback to `defaultLocale` if key/locale is missing
- placeholder replacement via `{placeholderName}` syntax

## API Example

```java
KingsCloud cloud = runtime.cloud();

cloud.events().subscribe(AutoscaleRecommendationEvent.class, event -> {
    System.out.println(event.group() + " -> " + event.recommendedInstances());
});

cloud.proxies().select("proxy", ProxySelectionStrategy.HYBRID)
    .ifPresent(proxy -> System.out.println("Best proxy: " + proxy.id()));
```

## Operational Notes

- Keep module dependencies explicit in each module descriptor.
- Use pinned storage credentials for production environments.
- Keep templates versioned and immutable once deployed.
- Monitor autoscale recommendations before applying automated scaling actions.

## Troubleshooting

### Plugin does not start

- Verify Java runtime version is 17 or newer.
- Check your platform jar matches your server/proxy type.
- Inspect startup logs for dependency or config errors.

### Commands are not recognized

- Verify plugin loaded successfully during startup.
- Ensure your account has `kingscloud.admin` permission.

### Storage connection failures

- Recheck `storage` values in `config.yml`.
- Confirm database service is reachable from host.
- Start with `SQLITE` to validate baseline runtime behavior.

### Module load errors

- Confirm jar contains `kingscloud-module.json`.
- Confirm `mainClass` exists and implements `CloudModule`.
- Confirm dependency module IDs are already loaded.

## Status

Current implementation includes:

- multi-root
- module system
- multi-proxy
- template system
- language system
- powerful event API
- Spigot, BungeeCord, and Velocity support
- MongoDB, SQL, and SQLite support
- autoscale recommendation engine

## License

This project is proprietary and is provided under an "All Rights Reserved"
license. See [LICENSE](LICENSE).
