# Bored982's Boring Puppets

Simply, a very boring WIP mod that adds controllable puppets.
## Features (`/puppets`)
Puppets are fake ServerPlayer entities. They have deterministic UUIDs based on their given name (MD5 Hash of "OfflinePlayer:<name>") and their player data can be saved.

### v0.0.2-unstable (Forge 47.x)
- **`/puppets create <name>`** Creates a puppet with **`<name>`** at the players current coordinates facing south at the same pitch rotation as the player. Fails if a player or an existing puppet with that name is already online.
- **`/puppets create <name> <x> <y> <z>`** Creates a puppet with **`<name>`** at the given coordinates facing south at the same pitch rotation as the player. Fails if the target position is not loaded or if a player or an existing puppet with that name is already online.
- **`/puppets remove <name>`** Makes the puppet with **`<name>`** leave the game.
- **`/puppets control <name> <value>`** If **`<value>`** is **`true`**, possesses the puppet with **`<name>`**, allowing you to walk around, break blocks, attack, jump, sneak, and perform other basic functions. If **`<value>`** is **`false`**, releases you from the puppet.
- **`/puppets configs <name>`** Displays the current status and configuration settings of the puppet with **`<name>`** in chat.
- **`/puppets configs gui`** Opens an **experimental** config menu for active puppets.
- **`/puppets configure <name> doRespawn <value>`** If **`<value>`** is **`false`**, nothing will happen after the puppet is killed and disconnects from the game. If **`<value>`** is **`true`**, a new puppet with the same **`<name>`** will be created at the same position as the previous puppet after it disconnects. The default value is **`true`**.
- **`/puppets configure <name> acceptsItems <value>`** If **`<value>`** is **`false`**, the puppet cannot pick up items. If **`<value>`** is **`true`**, the puppet can pick up a maximum of two stacks of items, moving the second stack to its off-hand, and cannot pick up any more items. If **`<value>`** changes from **`true`** to **`false`**, the puppet tosses both stacks it is holding in a random direction. Default value is **`false`**.
- **`/puppets configure <name> respawnTime <value>`** Sets the delay between respawns in **ticks** for the puppet with **`<name>`**. Its range is between **`1-1200`** for **`<value>`**. Default value is **`20`**;
- **`/puppets configure <name> respawnPos <x> <y> <z>`** Sets the coordinates where the puppet with **`<name>`** will respawn. Default value is world spawn.
- **`/puppets configure <name> wanderRadius <value>`** Sets the maximum wandering radius for the puppet with **`<name>`**. The minimum for **`<value>`** is **`0`**. Default value is **`8`**.
- **`/puppets instruct <name> follow <value>`** If **`<value>`** is **`true`**, instructs the puppet with **`<name>`** to follow you. If **`<value>`** is **`false`**, stops the puppet from following.
- **`/puppets instruct <name> punish <value>`** If **`<value>`** is **`true`**, instructs the puppet with **`<name>`** to retaliate against entities that attack it. If **`<value>`** is **`false`**, disables this behavior.
- **`/puppets instruct <name> aggress <value>`** If **`<value>`** is **`true`**, makes the puppet with **`<name>`** attack nearby targets within its **Field of Vision**. If **`<value>`** is **`false`**, disables aggressive behavior.
- **`/puppets instruct <name> wander <value>`** If **`<value>`** is **`true`**, instructs the puppet with **`<name>`** to wander around autonomously within **`wanderRadius`** blocks. If **`<value>`** is **`false`**, stops the puppet from wandering.
- ***Note that ``/puppets config gui`` is experimental and prone to breaking. And an alternative method for accessing this command is pressing 0.***
- ***Puppets now retain their settings after death.***

### v0.0.1-unstable (Forge 47.x)
- **`/puppets create <name>`** Creates a puppet with **<name>** at the player's current coordinates facing south at the same pitch rotation as the player.
- **`/puppets create <name> <x> <y> <z>`** Creates a puppet with **<name>** at the given coordinates facing south at the same pitch rotation as the player.
- **`/puppets remove <name>`** Makes the puppet with **<name>** leave the game.
- **`/puppets possess <name>`** Possesses the puppet with **<name>**, allowing you to walk around, break blocks, attack, jump, sneak, and perform other basic functions.
- **`/puppets release`** If you are possessing a puppet, then it releases you from the puppet. Otherwise, does nothing but give an error message.
- **`/puppets settings <name> doRespawn <value>`** If **`<value>`** is **`false`**, nothing will happen after the puppet is killed and disconnects from the game. If **`<value>`** is **`true`**, a new puppet with the same **`<name>`** will be created at the same position as the previous puppet after it disconnects. The default value is **`true`**.
- **`/puppets settings <name> acceptsItems <value>`** If **<value>** is false, the puppet cannot pick up items. If **<value>** is true, the puppet can pick up a maximum of two stacks of items, moving the second stack to its off-hand, and cannot pick up any more items. If **<value>** changes from **`true`** to **`false`**, the puppet tosses both stacks it is holding in a random direction. Default value is **`false`**.
- ***Note that every time a puppet is killed, its settings will reset.***
## Author and License
- [@Bored982](https://github.com/Bored982) - Any bugs found pls report it to me on [Discord](https://discord.com/users/1300012371791581204). DMs are open for any inquiries.

[All Rights Reserved](https://en.wikipedia.org/wiki/All_rights_reserved), see "LICENSE.txt" for more information.