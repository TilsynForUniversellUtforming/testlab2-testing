package no.uutilsynet.testlab2testing.styringsdata

import no.uutilsynet.testlab2testing.inngaendekontroll.testgrunnlag.TestgrunnlagService
import no.uutilsynet.testlab2testing.loeysing.LoeysingsRegisterClient
import no.uutilsynet.testlab2testing.resultat.ResultatDAO
import no.uutilsynet.testlab2testing.testresultat.aggregering.AggregeringService
import org.springframework.stereotype.Service

@Service
class StyringsdataService(
    private val styringsdataDAO: StyringsdataDAO,
    private val resultatDAO: ResultatDAO,
    private val aggregeringService: AggregeringService,
    private val loeysingsRegisterClient: LoeysingsRegisterClient,
    private val testgrunnlagService: TestgrunnlagService
) {

  fun getStyringsdataMapForKontroll(kontrollId: Int): Map<Int, StyringsdataListElement> =
      styringsdataDAO.getStyringsdataByKontrollId(kontrollId).associateBy { it.loeysingId }

    fun getStyringsdataList(): List<StyringsdataListElement> {
        return styringsdataDAO.getAllStyringsdata().map { styringsdata ->
            val score = resultatDAO.getResultatKontrollLoeysing(styringsdata.kontrollId, styringsdata.loeysingId)
                .firstOrNull()?.score
            styringsdata.copy(
                paalegg = styringsdata.paaleggId?.let { styringsdataDAO.getPaalegg(it) },
                klage = styringsdata.paaleggKlageId?.let { styringsdataDAO.getKlage(it) },
                bot = styringsdata.botId?.let { styringsdataDAO.getBot(it) },
                botKlage = styringsdata.botKlageId?.let { styringsdataDAO.getKlage(it) },
                loeysing = styringsdata.loeysingId.let { loeysingsRegisterClient.getLoeysingFromId(it) },
                score = score,
                brotSuksesskriterium = getBrotPerKontroll(styringsdata.kontrollId)
            )
        }
    }

    fun getBrotPerKontroll(kontrollId: Int): String {
        val testgrunnlag = testgrunnlagService.getTestgrunnlagForKontroll(kontrollId)
        testgrunnlag.onFailure {return "0 av 0 suksesskriterier har brot" }
        val resultat =
            aggregeringService.getAggregertResultatSuksesskriterium(
                maalingId = null,
                testgrunnlag.getOrThrow().opprinneligTest.id
            )

        val brotCount = resultat.count { it.talSiderBrot > 0 }
        val totalCount = resultat.size
        return "$brotCount av $totalCount suksesskriterier har brot"
    }
    }

