Sprite source notes

The bundled sprite-manifest.json reuses the 225 Pokémon sprite mappings curated in the
separate SpainLeague/torneo-0-mc project (read-only reference). Those mappings point to
Pokémon Showdown Dex sprites and Serebii Pokémon Legends: Z-A form sprites.

Mega Stone mappings reuse the OP.GG Pokémon Champions item image URLs already used by
the tournament classification page. Other held items try PokeAPI item sprites first and
Pokémon Showdown item icons second.

The manifest is a lookup table, not a complete offline image pack. Remote images require
an internet connection and remain hosted by their respective providers. Missing entries
fall back to a predictable Pokémon Showdown Dex filename; providers may change paths.
