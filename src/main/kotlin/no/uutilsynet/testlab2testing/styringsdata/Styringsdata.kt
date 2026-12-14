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
      val varselSendtDato: LocalDate?,
      val status: StyringsdataKontrollStatus?,
      val foerebelsRapportSendtDato: LocalDate?,
      val svarFoerebelsRapportDato: LocalDate?,
      val endeligRapportDato: LocalDate?,
      val kontrollAvsluttaDato: LocalDate?,
      val rapportPublisertDato: LocalDate?,
      val loeysingId: Int,
      val reaksjon: Reaksjonstype,
      val paaleggReaksjon: Reaksjonstype,
      val paaleggKlageReaksjon: Reaksjonstype,
      val botReaksjon: Reaksjonstype,
      val botKlageReaksjon: Reaksjonstype,
      val paalegg: Paalegg?,
      val paaleggKlage: Klage?,
      val bot: Bot?,
      val botKlage: Klage?,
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
      val varselSendtDato: LocalDate?,
      val status: StyringsdataKontrollStatus?,
      val foerebelsRapportSendtDato: LocalDate?,
      val svarFoerebelsRapportDato: LocalDate?,
      val endeligRapportDato: LocalDate?,
      val kontrollAvsluttaDato: LocalDate?,
      val rapportPublisertDato: LocalDate?,
      val loeysingId: Int? = null,
      val reaksjon: Reaksjonstype? = null,
      val paaleggReaksjon: Reaksjonstype? = null,
      val paaleggKlageReaksjon: Reaksjonstype? = null,
      val botReaksjon: Reaksjonstype? = null,
      val botKlageReaksjon: Reaksjonstype? = null,
      val paaleggId: Int? = null,
      val paaleggKlageId: Int? = null,
      val botId: Int? = null,
      val botKlageId: Int? = null,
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
    val varselSendtDato: LocalDate? = null,
    val status: StyringsdataKontrollStatus? = null,
    val foerebelsRapportSendtDato: LocalDate? = null,
    val svarFoerebelsRapportDato: LocalDate? = null,
    val endeligRapportDato: LocalDate? = null,
    val kontrollAvsluttaDato: LocalDate? = null,
    val rapportPublisertDato: LocalDate? = null,
    // Loeysing-specific fields
    val loeysingId: Int,
    val loeysing: no.uutilsynet.testlab2testing.loeysing.Loeysing? = null,
    val reaksjon: Reaksjonstype,
    val paaleggReaksjon: Reaksjonstype,
    val paaleggKlageReaksjon: Reaksjonstype,
    val botReaksjon: Reaksjonstype,
    val botKlageReaksjon: Reaksjonstype,
    val paaleggId: Int? = null,
    val paalegg: Loeysing.Paalegg? = null,
    val paaleggKlageId: Int? = null,
    val klage: Loeysing.Klage? = null,
    val botId: Int? = null,
    val bot: Loeysing.Bot? = null,
    val botKlageId: Int? = null,
    val botKlage: Loeysing.Klage? = null,
    val score: Double? = null,
    val brotSuksesskriterium: String? = null,
) : Styringsdata() {
  val isPaalegg: Boolean
    get() = paaleggReaksjon == Reaksjonstype.reaksjon

  val isBot: Boolean
    get() = botReaksjon == Reaksjonstype.reaksjon
}
