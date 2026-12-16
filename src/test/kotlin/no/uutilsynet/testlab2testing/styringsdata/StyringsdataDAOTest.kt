package no.uutilsynet.testlab2testing.styringsdata

import java.time.Instant
import java.time.LocalDate
import kotlin.properties.Delegates
import no.uutilsynet.testlab2.constants.BotOekningType
import no.uutilsynet.testlab2.constants.Kontrolltype
import no.uutilsynet.testlab2.constants.Reaksjonstype
import no.uutilsynet.testlab2.constants.ResultatKlage
import no.uutilsynet.testlab2.constants.Sakstype
import no.uutilsynet.testlab2.constants.StyringsdataKontrollStatus
import no.uutilsynet.testlab2testing.kontroll.KontrollDAO
import no.uutilsynet.testlab2testing.kontroll.KontrollResource
import no.uutilsynet.testlab2testing.styringsdata.Styringsdata.Loeysing.Bot
import no.uutilsynet.testlab2testing.styringsdata.Styringsdata.Loeysing.Klage
import no.uutilsynet.testlab2testing.styringsdata.Styringsdata.Loeysing.Paalegg
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.TestInstance.Lifecycle
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import java.time.ZoneId

@SpringBootTest
@TestInstance(Lifecycle.PER_CLASS)
class StyringsdataDAOTest(
    @Autowired private val styringsdataDAO: StyringsdataDAO,
    @Autowired val kontrollDAO: KontrollDAO,
) {

  private var styringsdataKontrollId: Int by Delegates.notNull()
  private var styringsdataLoeysingById: Int by Delegates.notNull()
  private var kontrollId: Int by Delegates.notNull()

  @BeforeAll
  fun setUp() {
    kontrollId = createTestKontroll()
    styringsdataKontrollId = createTestStyringsdataKontroll()
    styringsdataLoeysingById = createTestStyringsdataLoeysing()
  }

  @Test
  fun testGetStyringsdataKontroll() {
    val styringsdataList = styringsdataDAO.getStyringsdataKontroll(styringsdataKontrollId)
    assertThat(styringsdataList).isNotEmpty
    val styringsdata = styringsdataList.first()

    assertThat(styringsdata.id).isEqualTo(styringsdataKontrollId)
    assertThat(styringsdata.ansvarleg).isEqualTo("SD kontroll")
  }

  @Test
  fun testGetStyringsdataLoeysingById() {
    val styringsdataList = styringsdataDAO.getStyringsdataLoeysingById(styringsdataLoeysingById)
    assertThat(styringsdataList).isNotEmpty
    val styringsdata = styringsdataList.first()

    assertThat(styringsdata.id).isEqualTo(styringsdataLoeysingById)
    assertThat(styringsdata.ansvarleg).isEqualTo("SD")
    assertThat(styringsdata.kontrollReaction.reaksjon).isEqualTo(Reaksjonstype.reaksjon)
  }

  @Test
  fun testFindStyringsdataKontroll() {
    val styringdataKontroll = styringsdataDAO.findStyringsdataKontroll(kontrollId)
    assertThat(styringdataKontroll).isNotNull
  }

  @Test
  fun testFindStyringsdataLoeysing() {
    val styringsdataList = styringsdataDAO.findStyringsdataLoeysing(kontrollId)
    assertThat(styringsdataList).isNotEmpty
  }

  @Test
  fun testUpdateStyringsdataKontroll() {
    val original = styringsdataDAO.getStyringsdataKontroll(styringsdataKontrollId).first()

    val update =
        original.copy(
            oppretta = LocalDate.now(),
            frist = LocalDate.now().plusDays(1),
            eventDates =
                EventDates(
                    endeligRapportDato = LocalDate.now().plusDays(2),
                    foerebelsRapportSendtDato = LocalDate.now().plusDays(3),
                    kontrollAvsluttaDato = LocalDate.now().plusDays(4),
                    rapportPublisertDato = LocalDate.now().plusDays(5),
                    svarFoerebelsRapportDato = LocalDate.now().plusDays(6),
                    varselSendtDato = LocalDate.now().plusDays(7)),
            status = StyringsdataKontrollStatus.paagar,
        )

    styringsdataDAO.updateStyringsdataKontroll(original.id!!, update)

    val styringsdataUpdated =
        styringsdataDAO.getStyringsdataKontroll(styringsdataKontrollId).first()

    assertThat(styringsdataUpdated.status).isEqualTo(StyringsdataKontrollStatus.paagar)
    assertThat(styringsdataUpdated.frist).isEqualTo(LocalDate.now().plusDays(1))
    assertThat(styringsdataUpdated.eventDates.endeligRapportDato)
        .isEqualTo(LocalDate.now().plusDays(2))
    assertThat(styringsdataUpdated.eventDates.foerebelsRapportSendtDato)
        .isEqualTo(LocalDate.now().plusDays(3))
    assertThat(styringsdataUpdated.eventDates.kontrollAvsluttaDato)
        .isEqualTo(LocalDate.now().plusDays(4))
    assertThat(styringsdataUpdated.eventDates.rapportPublisertDato)
        .isEqualTo(LocalDate.now().plusDays(5))
    assertThat(styringsdataUpdated.eventDates.svarFoerebelsRapportDato)
        .isEqualTo(LocalDate.now().plusDays(6))
    assertThat(styringsdataUpdated.eventDates.varselSendtDato)
        .isEqualTo(LocalDate.now().plusDays(7))
  }

  @Test
  fun testUpdateStyringsdataWithPaalegg() {
    val paalegg =
        Paalegg(
            id = null,
            vedtakDato = LocalDate.now().minusDays(10),
            frist = LocalDate.now().plusDays(20))

    val originalStyringsdata =
        styringsdataDAO.getStyringsdataLoeysingById(styringsdataLoeysingById).first()
    val updatedStyringsdata =
        originalStyringsdata.let { styringsdata ->
          Styringsdata.Loeysing(
              id = styringsdata.id,
              loeysingId = styringsdata.kontrollId,
              kontrollId = styringsdata.loeysingId,
              ansvarleg = styringsdata.ansvarleg,
              oppretta = styringsdata.oppretta,
              frist = styringsdata.frist,
              kontrollReaction = styringsdata.kontrollReaction.copy(paalegg = paalegg),
              sistLagra = styringsdata.sistLagra,
              eventDates =
                  EventDates(
                      varselSendtDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                      foerebelsRapportSendtDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                      svarFoerebelsRapportDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                      endeligRapportDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                      kontrollAvsluttaDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                      rapportPublisertDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate()
                  ),
              status = StyringsdataKontrollStatus.paagar,
              kommentar = "kommentar",
              kontaktperson = "kontaktperson"
          )
        }

    styringsdataDAO.updateStyringsdataLoeysing(styringsdataLoeysingById, updatedStyringsdata)

    val updatedData = styringsdataDAO.getStyringsdataLoeysingById(styringsdataLoeysingById).first()
    val updatedPaalegg = styringsdataDAO.getPaalegg(updatedData.kontrollReaction.paaleggId!!)
    assertThat(updatedPaalegg).isNotNull
    assertThat(updatedPaalegg!!.vedtakDato).isEqualTo(paalegg.vedtakDato)
  }

  @Test
  fun testUpdateStyringsdataWithPaaleggKlage() {
    val paaleggKlage =
        Klage(
            id = null,
            klageMottattDato = LocalDate.now().minusDays(5),
            klageAvgjortDato = LocalDate.now().plusDays(15),
            resultatKlageTilsyn = ResultatKlage.stadfesta,
            klageDatoDepartement = LocalDate.now().plusDays(20),
            resultatKlageDepartement = ResultatKlage.stadfesta)

    val originalStyringsdata =
        styringsdataDAO.getStyringsdataLoeysingById(styringsdataLoeysingById).first()
    val updatedStyringsdata =
        originalStyringsdata.let { styringsdata ->
          Styringsdata.Loeysing(
              id = styringsdata.id,
              loeysingId = styringsdata.kontrollId,
              kontrollId = styringsdata.loeysingId,
              ansvarleg = styringsdata.ansvarleg,
              oppretta = styringsdata.oppretta,
              frist = styringsdata.frist,
              kontrollReaction =
                  styringsdata.kontrollReaction.copy(
                      paalegg =
                          styringsdata.kontrollReaction.paaleggId?.let {
                            styringsdataDAO.getPaalegg(it)
                          },
                      paaleggKlage = paaleggKlage),
              sistLagra = styringsdata.sistLagra,
              eventDates =
                  EventDates(
                      varselSendtDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                      foerebelsRapportSendtDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                      svarFoerebelsRapportDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                      endeligRapportDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                      kontrollAvsluttaDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                      rapportPublisertDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate()),
              status = StyringsdataKontrollStatus.paagar,
              kommentar = "kommentar",
              kontaktperson = "kontaktperson")
        }

    styringsdataDAO.updateStyringsdataLoeysing(styringsdataLoeysingById, updatedStyringsdata)

    val updatedData = styringsdataDAO.getStyringsdataLoeysingById(styringsdataLoeysingById).first()
    val updatedPaaleggKlage =
        styringsdataDAO.getKlage(updatedData.kontrollReaction.paaleggKlageId!!)
    assertThat(updatedPaaleggKlage).isNotNull
    assertThat(updatedPaaleggKlage!!.klageMottattDato).isEqualTo(paaleggKlage.klageMottattDato)
  }

  @Test
  fun testUpdateStyringsdataWithBot() {
    val bot =
        Bot(
            id = null,
            beloepDag = 200,
            oekingEtterDager = 5,
            oekningType = BotOekningType.kroner,
            oekingSats = 20,
            vedtakDato = LocalDate.now().plusDays(30),
            startDato = LocalDate.now(),
            sluttDato = LocalDate.now().plusDays(60),
            kommentar = "Updated Test Bot")

    val originalStyringsdata =
        styringsdataDAO.getStyringsdataLoeysingById(styringsdataLoeysingById).first()
    val updatedStyringsdata =
        originalStyringsdata.let { styringsdata ->
          Styringsdata.Loeysing(
              id = styringsdata.id,
              loeysingId = styringsdata.kontrollId,
              kontrollId = styringsdata.loeysingId,
              ansvarleg = styringsdata.ansvarleg,
              oppretta = styringsdata.oppretta,
              frist = styringsdata.frist,
              kontrollReaction =
                  styringsdata.kontrollReaction.copy(
                      paalegg =
                          styringsdata.kontrollReaction.paaleggId?.let {
                            styringsdataDAO.getPaalegg(it)
                          },
                      paaleggKlage =
                          styringsdata.kontrollReaction.paaleggKlageId?.let {
                            styringsdataDAO.getKlage(it)
                          },
                      bot = bot),
              sistLagra = styringsdata.sistLagra,
              eventDates =
                  EventDates(
                      varselSendtDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                      foerebelsRapportSendtDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                      svarFoerebelsRapportDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                      endeligRapportDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                      kontrollAvsluttaDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                      rapportPublisertDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate()),
              status = StyringsdataKontrollStatus.paagar,
              kommentar = "kommentar",
              kontaktperson = "kontaktperson")
        }

    styringsdataDAO.updateStyringsdataLoeysing(styringsdataLoeysingById, updatedStyringsdata)

    val updatedData = styringsdataDAO.getStyringsdataLoeysingById(styringsdataLoeysingById).first()
    val updatedBot = styringsdataDAO.getBot(updatedData.kontrollReaction.botId!!)
    assertThat(updatedBot).isNotNull
    assertThat(updatedBot!!.beloepDag).isEqualTo(bot.beloepDag)
  }

  @Test
  fun testUpdateStyringsdataWithBotKlage() {
    val botKlage =
        Klage(
            id = null,
            klageMottattDato = LocalDate.now().minusDays(5),
            klageAvgjortDato = LocalDate.now().plusDays(15),
            resultatKlageTilsyn = ResultatKlage.stadfesta,
            klageDatoDepartement = LocalDate.now().plusDays(20),
            resultatKlageDepartement = ResultatKlage.stadfesta)

    val originalStyringsdata =
        styringsdataDAO.getStyringsdataLoeysingById(styringsdataLoeysingById).first()
    val updatedStyringsdata =
        originalStyringsdata.let { styringsdata ->
          Styringsdata.Loeysing(
              id = styringsdata.id,
              loeysingId = styringsdata.kontrollId,
              kontrollId = styringsdata.loeysingId,
              ansvarleg = styringsdata.ansvarleg,
              oppretta = styringsdata.oppretta,
              frist = styringsdata.frist,
              kontrollReaction =
                  styringsdata.kontrollReaction.copy(
                      paalegg =
                          styringsdata.kontrollReaction.paaleggId?.let {
                            styringsdataDAO.getPaalegg(it)
                          },
                      paaleggKlage =
                          styringsdata.kontrollReaction.paaleggKlageId?.let {
                            styringsdataDAO.getKlage(it)
                          },
                      bot = styringsdata.kontrollReaction.botId?.let { styringsdataDAO.getBot(it) },
                      botKlage = botKlage),
              sistLagra = styringsdata.sistLagra,
              eventDates =
                  EventDates(
                      varselSendtDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                      foerebelsRapportSendtDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                      svarFoerebelsRapportDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                      endeligRapportDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                      kontrollAvsluttaDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                      rapportPublisertDato =
                          Instant.now().atZone(ZoneId.systemDefault()).toLocalDate()),
              status = StyringsdataKontrollStatus.paagar,
              kommentar = "kommentar",
              kontaktperson = "kontaktperson")
        }

    styringsdataDAO.updateStyringsdataLoeysing(styringsdataLoeysingById, updatedStyringsdata)

    val updatedData = styringsdataDAO.getStyringsdataLoeysingById(styringsdataLoeysingById).first()
    val updatedBotKlage = styringsdataDAO.getKlage(updatedData.kontrollReaction.botKlageId!!)
    assertThat(updatedBotKlage).isNotNull
    assertThat(updatedBotKlage!!.klageMottattDato).isEqualTo(botKlage.klageMottattDato)
  }

  private fun createTestStyringsdataKontroll(): Int {
    val styringsdata =
        Styringsdata.Kontroll(
            id = null,
            kontrollId = kontrollId,
            ansvarleg = "SD kontroll",
            oppretta = LocalDate.now(),
            frist = LocalDate.now().plusDays(50),
            eventDates = EventDates(),
            status = null,
            sistLagra = Instant.now())
    return styringsdataDAO.createStyringsdataKontroll(styringsdata).getOrThrow()
  }

  private fun createTestStyringsdataLoeysing(): Int {
    val styringsdata =
        Styringsdata.Loeysing(
            id = null,
            loeysingId = 1,
            kontrollId = kontrollId,
            ansvarleg = "SD",
            oppretta = LocalDate.now(),
            frist = LocalDate.now().plusDays(50),
            kontrollReaction =
                KontrollReaction(
                    reaksjon = Reaksjonstype.reaksjon,
                    paaleggReaksjon = Reaksjonstype.reaksjon,
                    paaleggKlageReaksjon = Reaksjonstype.reaksjon,
                    botReaksjon = Reaksjonstype.reaksjon,
                    botKlageReaksjon = Reaksjonstype.reaksjon),
            sistLagra = Instant.now(),
            eventDates =
                EventDates(
                    varselSendtDato =
                        Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                    foerebelsRapportSendtDato =
                        Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                    svarFoerebelsRapportDato =
                        Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                    endeligRapportDato =
                        Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                    kontrollAvsluttaDato =
                        Instant.now().atZone(ZoneId.systemDefault()).toLocalDate(),
                    rapportPublisertDato =
                        Instant.now().atZone(ZoneId.systemDefault()).toLocalDate()),
            status = StyringsdataKontrollStatus.paagar,
            kommentar = "kommentar",
            kontaktperson = "kontaktperson")
    return styringsdataDAO.createStyringsdataLoeysing(styringsdata).getOrThrow()
  }

  private fun createTestKontroll(): Int {
    val opprettKontroll =
        KontrollResource.OpprettKontroll(
            "manuell-kontroll",
            "Ola Nordmann",
            Sakstype.Arkivsak,
            "1234",
            Kontrolltype.InngaaendeKontroll)

    return kontrollDAO.createKontroll(opprettKontroll).getOrThrow()
  }
}
