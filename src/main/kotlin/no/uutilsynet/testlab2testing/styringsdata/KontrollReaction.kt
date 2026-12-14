package no.uutilsynet.testlab2testing.styringsdata

import no.uutilsynet.testlab2.constants.Reaksjonstype

/**
 * Represents the complete reaction data at different stages of an inspection/solution process.
 * Tracks how the inspection responded to violations and how subsequent appeals were handled,
 * including all related formal notices, appeals, fines, and their outcomes.
 */
data class KontrollReaction(
    // ===== Reaction Types =====
    /** The initial reaction to the violation found in the inspection */
    val reaksjon: Reaksjonstype,
    /** The reaction regarding a formal notice/order */
    val paaleggReaksjon: Reaksjonstype,
    /** The reaction regarding an appeal of the formal notice */
    val paaleggKlageReaksjon: Reaksjonstype,
    /** The reaction regarding a fine/penalty */
    val botReaksjon: Reaksjonstype,
    /** The reaction regarding an appeal of the fine/penalty */
    val botKlageReaksjon: Reaksjonstype,

    // ===== Formal Notice (Pålegg) Data =====
    /** ID of the formal notice/order entity */
    val paaleggId: Int? = null,
    /** The formal notice/order entity with its details */
    val paalegg: Styringsdata.Loeysing.Paalegg? = null,

    // ===== Formal Notice Appeal Data =====
    /** ID of the formal notice appeal entity */
    val paaleggKlageId: Int? = null,
    /** The formal notice appeal entity with its details */
    val paaleggKlage: Styringsdata.Loeysing.Klage? = null,

    // ===== Fine/Penalty Data =====
    /** ID of the fine/penalty entity */
    val botId: Int? = null,
    /** The fine/penalty entity with its details */
    val bot: Styringsdata.Loeysing.Bot? = null,

    // ===== Fine/Penalty Appeal Data =====
    /** ID of the fine/penalty appeal entity */
    val botKlageId: Int? = null,
    /** The fine/penalty appeal entity with its details */
    val botKlage: Styringsdata.Loeysing.Klage? = null,
)
