package no.uutilsynet.testlab2testing.styringsdata

import java.time.LocalDate

/**
 * Represents the key event dates for a styringsdata record (control or solution). These dates track
 * the progression of communication and actions in the inspection process.
 */
data class EventDates(
    /** Date when the warning/notice was sent */
    val varselSendtDato: LocalDate? = null,
    /** Date when the preliminary report was sent */
    val foerebelsRapportSendtDato: LocalDate? = null,
    /** Date when the response to preliminary report was received */
    val svarFoerebelsRapportDato: LocalDate? = null,
    /** Date when the final report was sent */
    val endeligRapportDato: LocalDate? = null,
    /** Date when the control was concluded */
    val kontrollAvsluttaDato: LocalDate? = null,
    /** Date when the report was published */
    val rapportPublisertDato: LocalDate? = null,
)
