# TurtleEggHatcher

A Paper plugin for Minecraft 1.21.4 that hatches turtle eggs automatically, without waiting for the normal random growth.

## How it works

On a timer, the plugin scans loaded Overworld chunks for turtle eggs and replaces them with baby turtles, one for each egg in the block. Players do not need to be nearby, but the chunk must be loaded.

## Install

1. Build the plugin with `mvn package`.
2. Copy `target/TurtleEggHatcher-2.1.jar` into your server's `plugins` folder.
3. Restart the server.

## Configuration

Edit `plugins/TurtleEggHatcher/config.yml`:

| Setting | Default | What it does |
| --- | --- | --- |
| `scan-interval-ticks` | `6000` | Time between scans. 20 ticks is one second, so the default is 5 minutes. |
| `dynamic-scan-interval` | `true` | Waits longer between scans when many players are online: at least 1000 ticks per player. |
| `scan-radius` | `0` | Only scans chunks within this many blocks of a player. `0` scans every loaded chunk. |
| `use-chunk-snapshots` | `true` | Scans chunks in the background to reduce lag. |

## Upgrading from 2.0

`scan-radius` had no effect in 2.0, and now it does. If your existing config says `32`, change it to `0` to keep scanning every loaded chunk.

## License

[MIT](LICENSE)
