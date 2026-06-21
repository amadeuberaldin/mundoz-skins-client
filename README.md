# MundoZ Skins

MundoZ Skins is a Fabric client/server mod that synchronizes player skins inside the MundoZ server ecosystem.

The goal is to let players see custom skins from different launchers and skin sources without depending only on Mojang's default skin flow.

## Current status

The mod compiles and is ready for real-world testing.

It is designed to support:

- Mojang skins
- Alternative launcher skins
- CustomSkinLoader-style skins
- Skins already loaded by other compatible skin systems
- Bedrock/Geyser skin data when available through the client/server flow

Some of these scenarios still require production testing.

## Important limitation

MundoZ Skins is not intended to be a universal third-party skin network.

Players using other skin mods may still only see skins from their own mod ecosystem unless MundoZ Skins can access the already-loaded texture on the client.

Supporting every third-party skin mod as a universal service would require a much larger external infrastructure, which is outside this project's scope.

## How it works

The mod uses two synchronization paths.

### 1. Texture payload fallback

The client reads the launcher's `GameProfile` texture data and sends it to the server.

The server redistributes it to compatible clients.

Clients can then extract the skin URL and load the texture dynamically.

### 2. PNG image synchronization

The client attempts to extract the actual loaded skin texture as PNG data.

That image is sent to the server and redistributed to other clients.

This is the preferred path because it can work even when the skin did not come directly from Mojang.

## Architecture

### Client side

Responsible for:

- detecting the player's own skin
- sending skin data to the server
- receiving other players' skins
- caching received skins
- registering dynamic textures
- overriding player rendering when a MundoZ skin is available

Main classes:

- `MundoZSkinsClient`
- `SkinSender`
- `SkinImageSender`
- `ClientSkinCache`
- `SkinTextureStore`
- `SkinImageTextureStore`

### Server side

Responsible for:

- receiving skin payloads
- caching skins in memory
- saving PNG skins to disk
- loading saved skins on server start
- sending cached skins to joining players
- broadcasting new skins to compatible clients

Main classes:

- `MundoZSkinsServer`
- `ServerSkinStorage`

### Mixins

The mod uses client-side mixins to hook into Minecraft's skin flow.

Main mixins:

- `SkinManagerMixin`
- `AbstractClientPlayerMixin`

## Persistence

PNG skins are saved under:

- `world/mundoz-skins/cache/`

The server stores:

- PNG skin file
- small JSON metadata file

This allows cached skins to survive server restarts.

## Network payloads

The mod uses custom Fabric payloads:

- `SkinPayload`
- `SkinImagePayload`

`SkinPayload` sends launcher texture metadata.

`SkinImagePayload` sends actual PNG skin data.

Current PNG payload limit:

- `262144` bytes

## Technical details

- Minecraft version: `26.2`
- Fabric Loader: `0.19.3+`
- Fabric API: `0.152.1+26.2`
- Java: `25`
- Environment: Client and Server
- Uses Mixins
- Uses Fabric custom networking

## Known issues

- Some launchers may require reconnecting before the local skin is fully synchronized.
- Compatibility with Bedrock/Geyser skin data still needs real-world testing.
- Compatibility with third-party skin mods depends on whether the skin texture can be accessed from the loaded client texture.
- The project currently focuses on MundoZ server use rather than public universal skin hosting.

## Design philosophy

MundoZ Skins was created to solve a practical server problem: players using different launchers and platforms should be able to see each other's skins when possible.

The project prioritizes:

- server-controlled synchronization
- compatibility with multiple skin sources
- no dependency on a public external skin API
- persistent server-side skin cache
- practical use inside the MundoZ ecosystem

## Future improvements

- More real-world testing with different launchers
- Better Bedrock/Geyser compatibility validation
- Better diagnostics for unsupported skin sources
- Optional admin/debug commands
- Cleaner refresh handling after first login
- Configurable cache limits
- Configurable payload size limit

## License

All Rights Reserved.
