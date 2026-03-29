# LocBarRange

A plugin for Canvas that allows players to set the range of their locator bar in blocks.

## Features

- Set transmit range (how far others can see you on their locator bar)
- Set receive range (how far you can see others on your locator bar)
- Configurable minimum and maximum ranges
- Persistent player settings across server restarts
- Admin command to set ranges for other players
- Permission-based bypass for range limits

## Commands

### `/locatorrange` (aliases: `/locrange`, `/lbr`)
- **Usage:** `/locatorrange [transmit|receive|both] [range]`
- **Permission:** `locbarrange.use` (default: true)
- **Description:** Set your own locator bar range. Without arguments, shows your current ranges.

### `/locatorrangeadmin` (aliases: `/locrangeadmin`, `/lbradmin`)
- **Usage:** `/locatorrangeadmin <player> [transmit|receive|both] [range]`
- **Permission:** `locbarrange.admin` (default: op)
- **Description:** Set another player's locator bar range. With just a player name, shows their current ranges.

## Permissions

| Permission | Description | Default |
|------------|-------------|---------|
| `locbarrange.use` | Allows using the `/locatorrange` command | true |
| `locbarrange.admin` | Allows using the `/locatorrangeadmin` command | op |
| `locbarrange.bypass.max` | Bypass the maximum range limit | op |
| `locbarrange.bypass.min` | Bypass the minimum range limit | false |

## Configuration

```yaml
# Maximum range allowed (in blocks)
# Set to -1 for unlimited (default is 60,000,000 which is the vanilla max)
max-range: 60000000

# Minimum range allowed (in blocks)
# Set to 0 to allow completely disabling the locator bar
min-range: 0

# Default transmit range for new players (in blocks)
# Set to -1 to use vanilla default (60,000,000)
default-transmit-range: -1

# Default receive range for new players (in blocks)
# Set to -1 to use vanilla default (60,000,000)
default-receive-range: -1

# Whether to persist player ranges across server restarts
persist-ranges: true
```

## Examples

```
# Set both transmit and receive range to 1000 blocks
/locatorrange both 1000

# Set only transmit range to 500 blocks (others can see you from 500 blocks away)
/locatorrange transmit 500

# Set only receive range to 0 (disable seeing others on your locator bar)
/locatorrange receive 0

# View your current ranges
/locatorrange

# Admin: Set another player's range
/locatorrangeadmin Steve both 2000
```

## Building

```bash
mvn clean package
```

The compiled JAR will be in the `target` directory.

## Requirements

- Canvas >=1.21.11
- Java 21+
