# TurtleEggHatcher

A Paper plugin for Minecraft 1.21.4 that hatches turtle eggs automatically, without waiting for the normal random growth.

## How it works

On a timer, the plugin scans loaded Overworld chunks for turtle eggs and replaces each egg block with a baby turtle. It only scans while at least one player is online.

## Install

1. Build the plugin with `mvn package`.
2. Copy the jar from `target` into your server's `plugins` folder.
3. Restart the server.

## Configuration

Edit `plugins/TurtleEggHatcher/config.yml`:

| Setting | Default | What it does |
| --- | --- | --- |
| `scan-interval-ticks` | `6000` | Time between scans. 20 ticks is one second, so the default is 5 minutes. |
| `dynamic-scan-interval` | `true` | Uses a longer interval if many players are online when the plugin starts. |
| `use-chunk-snapshots` | `true` | Scans chunks in the background to reduce lag. |

## Known issues

- `scan-radius` is in the config file but has no effect yet.
- With `use-chunk-snapshots` on, eggs below Y=0 are not found.
- With several players in the Overworld, one egg block can hatch more than one turtle.
- A block holding several eggs is treated as a single egg.

## License

[MIT](LICENSE)
