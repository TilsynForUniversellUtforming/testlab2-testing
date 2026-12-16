package no.uutilsynet.testlab2testing.styringsdata

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import java.time.Instant
import java.time.LocalDate
import no.uutilsynet.testlab2.constants.BotOekningType
import no.uutilsynet.testlab2.constants.Reaksjonstype
import no.uutilsynet.testlab2.constants.ResultatKlage
import no.uutilsynet.testlab2.constants.StyringsdataKontrollStatus

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes(
    JsonSubTypes.Type(Styringsdata.Kontroll::class, name = "kontroll"),
    JsonSubTypes.Type(Styringsdata.Loeysing::class, name = "loeysing"))
sealed class Styringsdata {
  abstract val id: Int?
  abstract val kontrollId: Int
  abstract val ansvarleg: String
  abstract val oppretta: LocalDate?
  abstract val frist: LocalDate?
  abstract val sistLagra: Instant?

  data class Loeysing(
      override val id: Int?,
      override val kontrollId: Int,
      override val ansvarleg: String,
      override val oppretta: LocalDate,
      override val frist: LocalDate,
      override val sistLagra: Instant?,
      val eventDates: EventDates = EventDates(),
      val status: StyringsdataKontrollStatus?,
      val loeysingId: Int,
      val kontrollReaction: KontrollReaction,
      val kommentar: String?,
      val kontaktperson: String?,
  ) : Styringsdata() {
    data class Paalegg(
        val id: Int?,
        val vedtakDato: LocalDate,
        val frist: LocalDate?,
    )

    data class Klage(
        val id: Int?,
        val klageMottattDato: LocalDate,
        val klageAvgjortDato: LocalDate?,
        val resultatKlageTilsyn: ResultatKlage?,
        val klageDatoDepartement: LocalDate?,
        val resultatKlageDepartement: ResultatKlage?
    )

    data class Bot(
        val id: Int?,
        val beloepDag: Int,
        val oekingEtterDager: Int,
        val oekningType: BotOekningType,
        val oekingSats: Int,
        val vedtakDato: LocalDate,
        val startDato: LocalDate,
        val sluttDato: LocalDate?,
        val kommentar: String?,
    )
  }

  data class Kontroll(
      override val id: Int?,
      override val kontrollId: Int,
      override val ansvarleg: String,
      override val oppretta: LocalDate?,
      override val frist: LocalDate?,
      override val sistLagra: Instant?,
      val eventDates: EventDates = EventDates(),
      val status: StyringsdataKontrollStatus?,
      val loeysingId: Int? = null,
      val kontrollReaction: KontrollReaction? = null,
  ) : Styringsdata() {}
}

enum class StyringsdataType {
  kontroll,
  loeysing,
}

data class StyringsdataListElement(
    override val id: Int,
    override val kontrollId: Int,
    override val ansvarleg: String,
    override val oppretta: LocalDate,
    override val frist: LocalDate,
    override val sistLagra: Instant,
    // Kontroll-specific date fields
    val status: StyringsdataKontrollStatus? = null,
    val eventDates: EventDates = EventDates(),
    // Loeysing-specific fields
    val loeysingId: Int,
    val loeysing: no.uutilsynet.testlab2testing.loeysing.Loeysing? = null,
    val kontrollReaction: KontrollReaction,
    val score: Double? = null,
    val brotSuksesskriterium: String? = null,
    val kommentar: String? = null,
    val kontaktperson: String? = null,
) : Styringsdata() {
  val isPaalegg: Boolean
    get() = kontrollReaction.paaleggReaksjon == Reaksjonstype.reaksjon

  val isBot: Boolean
    get() = kontrollReaction.botReaksjon == Reaksjonstype.reaksjon
}
