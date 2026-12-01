package com.spainleague.pokemonbuilder.domain.team

data class ParsedShowdownSet(
    val headerName: String,
    val itemName: String?,
    val abilityName: String?,
    val moves: List<String>
)

/**
 * Reads the portable Showdown text format. It deliberately does not import EVs
 * or natures: the app keeps those outside the manual builder workflow.
 */
object ShowdownImporter {
    fun parse(text: String): List<ParsedShowdownSet> {
        if (text.isBlank()) return emptyList()
        return text.trim()
            .split(Regex("\\n\\s*\\n"))
            .mapNotNull { block ->
                val lines = block.lines().map(String::trim).filter(String::isNotEmpty)
                val header = lines.firstOrNull()?.substringBefore(" @ ")?.trim()
                    ?.takeIf(String::isNotEmpty) ?: return@mapNotNull null
                val firstLine = lines.first()
                val item = firstLine.substringAfter(" @ ", "")
                    .trim().takeIf(String::isNotEmpty)
                val ability = lines.firstOrNull { it.startsWith("Ability:", ignoreCase = true) }
                    ?.substringAfter(':')?.trim()?.takeIf(String::isNotEmpty)
                val moves = lines.filter { it.startsWith("- ") }
                    .map { it.removePrefix("- ").trim() }
                    .filter(String::isNotEmpty)
                    .take(4)
                ParsedShowdownSet(header, item, ability, moves)
            }
    }
}
