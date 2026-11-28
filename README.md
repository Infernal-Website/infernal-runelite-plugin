# Infernal Clan

RuneLite plugin for the Infernal clan (Old School RuneScape). A side panel with:

- Home: clan hiscore leaders and upcoming events.
- Player Lookup: check whether someone is a clan member, their points and alts. OFF by default.
- Ranks: requirements for each rank, with inventory matching (done locally).
- CM Meta and ToB spec loadouts (static data bundled in the plugin).
- Event codeword overlay and Chambers ground markers (local only).

Licensed BSD-2. Originally written by Rickboy26, now maintained by the clan.

## What is sent, and where

The only host contacted is `https://infernal-osrs.com/api/` (the clan website). Every request is a plain HTTPS GET with no login, no cookies and no body. As with any web request, the server can see your IP address.

| Feature | Request | Data sent from your game | Default |
|---|---|---|---|
| Home panel | hiscore leaders, upcoming events, rank list | none | on (read-only, public clan data) |
| Ranks panel | rank list | none (inventory matching happens on your computer) | on (read-only, public clan data) |
| Player lookup (panel search, "Clan Check" right-click entry) | `Members?username=<name>`, then the member and alt ids returned | the player name you type or right-click | OFF. Setting: Privacy > Enable player lookup |
| Right-click "Clan Check" entry | same as lookup | the name of the player you right-click | OFF. Needs Enable player lookup as well |

The plugin never sends your account name, chat messages, clan chat, screenshots, drops, location or world. Home and Ranks panels request public data and send only your IP address, as any request does.

When player lookup is off, the Lookup panel shows a notice and no request is made.
