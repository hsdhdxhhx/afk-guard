# AFKGuard

AFKGuard tracks player inactivity on Paper servers, marks idle players as AFK, protects them from damage and mob targeting, and optionally kicks players who remain AFK past a configured limit.

## Features

- Tracks player movement, chat, commands, interactions, and block breaking or placing.
- Automatically marks players as AFK after a configurable timeout and broadcasts enter/leave messages.
- Adds a configurable `[AFK] ` prefix to the player tab list name while AFK.
- Optionally blocks incoming damage and mob targeting for AFK players.
- Optionally kicks AFK players after a configured duration, with a bypass permission.

## Commands and Permissions

| Command | Description | Permission | Default |
| --- | --- | --- | --- |
| `/afk` | Toggle your AFK status manually | `afkguard.afk` | `true` |
| `/afkguard reload` | Reload `config.yml` | `afkguard.admin` | `op` |
| - | Bypass automatic AFK kick | `afkguard.bypass.kick` | `op` |

## Default Configuration

```yaml
# Seconds of inactivity before a player is marked as AFK.
afk-timeout-seconds: 300

# Seconds after becoming AFK before kicking the player (0 to disable).
kick-after-seconds: 0

# Protection options while a player is AFK.
prevent-damage-while-afk: true
prevent-mob-target-while-afk: true

# Tab list display options.
tab-list-prefix:
  enabled: true
  prefix: "<gray>[AFK] </gray>"

# Messages support MiniMessage formatting.
messages:
  broadcast-afk-enter: "<gray><player> is now AFK.</gray>"
  broadcast-afk-leave: "<gray><player> is no longer AFK.</gray>"
  kick-reason: "<red>You have been kicked for being AFK too long.</red>"
  reloaded: "<green>AFKGuard configuration reloaded.</green>"
  players-only: "<red>This command can only be used by players.</red>"
  no-permission: "<red>You do not have permission to use this command.</red>"
  usage-admin: "<yellow>Usage: /afkguard reload</yellow>"
```

## Requirements

- Paper or Purpur 1.21+
- Java 21+

## Support

If this plugin is useful to your server, you can donate via Bitcoin:
`bc1qs80pt6h38dfefuq058tmclzxmm9fmlzqqzmyqy`
