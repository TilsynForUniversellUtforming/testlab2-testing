package no.uutilsynet.testlab2testing.styringsdata

import no.uutilsynet.testlab2testing.loeysing.LoeysingsRegisterClient
import no.uutilsynet.testlab2testing.resultat.ResultatDAO
import java.net.URI
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.support.ServletUriComponentsBuilder

@RestController
@RequestMapping("/styringsdata")
class StyringsdataResource(
    private val styringsdataDAO: StyringsdataDAO,
    private val loeysingsRegisterClient: LoeysingsRegisterClient,
    private val resultatDAO: ResultatDAO
) {

  private val logger = LoggerFactory.getLogger(StyringsdataResource::class.java)

  @GetMapping
  fun findStyringsdataForKontroll(@RequestParam("kontrollId") kontrollId: Int): StyringsdataResult {
    val styringsdataKontroll = styringsdataDAO.findStyringsdataKontroll(kontrollId)
    val styringsdataLoeysing = styringsdataDAO.findStyringsdataLoeysing(kontrollId)

    return StyringsdataResult(styringsdataKontroll?.id, styringsdataLoeysing)
  }

  @GetMapping("{stryingsdataType}/{stryingsdataId}")
  fun getStyringsdata(
      @PathVariable stryingsdataType: StyringsdataType,
      @PathVariable stryingsdataId: Int,
  ): Styringsdata? {
    return if (stryingsdataType == StyringsdataType.loeysing) {
      styringsdataDAO.getStyringsdataLoeysingById(stryingsdataId).firstOrNull()?.let { styringsdata
        ->
        Styringsdata.Loeysing(
            id = styringsdata.id,
            loeysingId = styringsdata.loeysingId,
            kontrollId = styringsdata.kontrollId,
            ansvarleg = styringsdata.ansvarleg,
            oppretta = styringsdata.oppretta,
            frist = styringsdata.frist,
            reaksjon = styringsdata.reaksjon,
            paaleggReaksjon = styringsdata.paaleggReaksjon,
            paaleggKlageReaksjon = styringsdata.paaleggKlageReaksjon,
            botReaksjon = styringsdata.botReaksjon,
            botKlageReaksjon = styringsdata.botKlageReaksjon,
            paalegg = styringsdata.paaleggId?.let { styringsdataDAO.getPaalegg(it) },
            paaleggKlage = styringsdata.paaleggKlageId?.let { styringsdataDAO.getKlage(it) },
            bot = styringsdata.botId?.let { styringsdataDAO.getBot(it) },
            botKlage = styringsdata.botKlageId?.let { styringsdataDAO.getKlage(it) },
            sistLagra = styringsdata.sistLagra,
            varselSendtDato = styringsdata.varselSendtDato,
            status = styringsdata.status,
            foerebelsRapportSendtDato = styringsdata.foerebelsRapportSendtDato,
            svarFoerebelsRapportDato = styringsdata.svarFoerebelsRapportDato,
            endeligRapportDato = styringsdata.endeligRapportDato,
            kontrollAvsluttaDato = styringsdata.kontrollAvsluttaDato,
            rapportPublisertDato = styringsdata.rapportPublisertDato)
      }
    } else {
      styringsdataDAO.getStyringsdataKontroll(stryingsdataId).firstOrNull()
    }
  }

  @PostMapping
  fun createStyringsdata(@RequestBody styringsdata: Styringsdata): ResponseEntity<Int> =
      when (styringsdata) {
        is Styringsdata.Loeysing -> {
          styringsdataDAO.createStyringsdataLoeysing(styringsdata)
        }
        is Styringsdata.Kontroll -> {
          styringsdataDAO.createStyringsdataKontroll(styringsdata)
        }
        else -> {
          error("Kan ikkje opprette denne typen styringsdata")
        }
      }.fold(
          { id -> ResponseEntity.created(location(styringsdata, id)).build() },
          {
            logger.error("Feil ved oppretting av styringsdata", it)
            ResponseEntity.internalServerError().build()
          })

  @PutMapping("{stryingsdataType}/{stryingsdataId}")
  fun updateStyringsdata(
      @PathVariable stryingsdataType: StyringsdataType,
      @PathVariable stryingsdataId: Int,
      @RequestBody styringsdata: Styringsdata
  ) =
      when (styringsdata) {
        is Styringsdata.Loeysing -> {
          styringsdataDAO.updateStyringsdataLoeysing(stryingsdataId, styringsdata)
        }
        is Styringsdata.Kontroll -> {
          styringsdataDAO.updateStyringsdataKontroll(stryingsdataId, styringsdata)
        }
        else -> {
          error("Kan ikkje opprette denne typen styringsdata")
        }
      }

    @GetMapping("list")
    fun getAllStyringsdata(): List<StyringsdataListElement> {
            return styringsdataDAO.getAllStyringsdata().map { styringsdata ->
                val score = resultatDAO.getResultatKontrollLoeysing(styringsdata.kontrollId, styringsdata.loeysingId)
                    .firstOrNull()?.score
            styringsdata.copy(
                paalegg = styringsdata.paaleggId?.let { styringsdataDAO.getPaalegg(it) },
                klage = styringsdata.paaleggKlageId?.let { styringsdataDAO.getKlage(it) },
                bot = styringsdata.botId?.let { styringsdataDAO.getBot(it) },
                botKlage = styringsdata.botKlageId?.let { styringsdataDAO.getKlage(it) },
                loeysing = styringsdata.loeysingId.let { loeysingsRegisterClient.getLoeysingFromId(it) },
                score = score
            )
        }
    }

  private fun location(styringsdata: Styringsdata, id: Int): URI {
    val type =
        if (styringsdata is Styringsdata.Loeysing) StyringsdataType.loeysing
        else StyringsdataType.kontroll
    return ServletUriComponentsBuilder.fromCurrentRequest()
        .path("/${type.name}/$id")
        .buildAndExpand(id)
        .toUri()
  }
}

data class StyringsdataResult(
    val styringsdataKontrollId: Int?,
    val styringsdataLoeysing: List<StyringsdataListElement> = emptyList()
)
