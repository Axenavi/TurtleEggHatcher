<img src="assets/icon.png" width="128" alt="">

# TurtleEggHatcher

[![Build](https://github.com/Axenavi/TurtleEggHatcher/actions/workflows/build.yml/badge.svg)](https://github.com/Axenavi/TurtleEggHatcher/actions/workflows/build.yml)

A Paper plugin that hatches turtle eggs automatically, without waiting for the normal random growth.

## How it works

On a timer, the plugin scans loaded Overworld chunks for turtle eggs and replaces them with baby turtles, one for each egg in the block. Players do not need to be nearby, but the chunk must be loaded.

## Requirements

- Paper 1.21.4 or newer (tested on 1.21.4, 26.3 and 26.4.1)
- Java 21 for Paper 1.21, or Java 25 for Paper 26

## Install

1. Download the `TurtleEggHatcher` jar from the [latest release](https://github.com/Axenavi/TurtleEggHatcher/releases/latest).
2. Copy it into your server's `plugins` folder.
3. Restart the server.

To build and test it yourself, run `mvn package`. The jar is created in `target`.

## Configuration

Edit `plugins/TurtleEggHatcher/config.yml`, then run `/turtleegghatcher reload`:

| Setting | Default | What it does |
| --- | --- | --- |
| `scan-interval-ticks` | `6000` | Time between scans. 20 ticks is one second, so the default is 5 minutes. |
| `dynamic-scan-interval` | `true` | Waits longer between scans when many players are online: at least 1000 ticks per player. |
| `scan-radius` | `0` | Only scans chunks within this many blocks of a player. `0` scans every loaded chunk. |
| `use-chunk-snapshots` | `true` | Scans chunks in the background to reduce lag. |
| `check-for-updates` | `true` | Looks for a newer version when the server starts. |

## Upgrading from 2.0

`scan-radius` had no effect in 2.0, and now it does. If your existing config says `32`, change it to `0` to keep scanning every loaded chunk.

## Command

| Command | Permission | Default | What it does |
| --- | --- | --- | --- |
| `/turtleegghatcher reload` | `turtleegghatcher.reload` | Operators | Applies changes to `config.yml` without a restart. If the file has a mistake, the old settings stay. |

## Update notices

On startup, the plugin looks at this repository's latest release page. If there is a newer version, it says so in the console and to players with `turtleegghatcher.update` (operators by default). It never downloads anything.

## Statistics

This plugin uses [bStats](https://bstats.org/plugin/bukkit/TurtleEggHatcher/36213) to count anonymously how many servers run it. To turn that off for all your plugins, set `enabled` to `false` in `plugins/bStats/config.yml`.

## License

[MIT](LICENSE)
