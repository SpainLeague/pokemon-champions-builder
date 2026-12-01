package com.spainleague.pokemonbuilder.domain.regulation

enum class RegulationId(val order: Int, val label: String) {
    MA(1, "M-A"),
    MB(2, "M-B"),
    MC(3, "M-C"),
    MD(4, "M-D")
}

data class RegulationAddition(
    val formId: String,
    val introducedIn: RegulationId
)

object RegulationPolicy {
    // M-D additions explicitly confirmed so far. The rest of the announced
    // additions are intentionally not guessed; roster data can extend this list.
    val confirmedMdAdditions = listOf(
        RegulationAddition("heatran", RegulationId.MD),
        RegulationAddition("mega-heatran", RegulationId.MD),
        RegulationAddition("dondozo", RegulationId.MD),
        RegulationAddition("tatsugiri-curly", RegulationId.MD),
        RegulationAddition("tatsugiri-droopy", RegulationId.MD),
        RegulationAddition("tatsugiri-stretchy", RegulationId.MD),
        RegulationAddition("mega-tatsugiri-curly", RegulationId.MD),
        RegulationAddition("mega-tatsugiri-droopy", RegulationId.MD),
        RegulationAddition("mega-tatsugiri-stretchy", RegulationId.MD)
    )

    fun isAvailable(introducedIn: RegulationId, selected: RegulationId): Boolean =
        introducedIn.order <= selected.order

    fun availableFormIds(
        introductionByFormId: Map<String, RegulationId>,
        selected: RegulationId
    ): Set<String> = introductionByFormId
        .filterValues { introduced -> isAvailable(introduced, selected) }
        .keys
}
