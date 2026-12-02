package no.uutilsynet.testlab2testing.inngaendekontroll.testoverview

import no.uutilsynet.testlab2testing.brukar.Brukar
import no.uutilsynet.testlab2testing.inngaendekontroll.testresultat.Element
import no.uutilsynet.testlab2testing.inngaendekontroll.testresultat.ResultatManuellKontroll
import no.uutilsynet.testlab2testing.inngaendekontroll.testresultat.ResultatStatus
import no.uutilsynet.testlab2testing.inngaendekontroll.testresultat.Svar
import java.time.Instant

class TestoverviewResults {

}

data class ResultatManuellKontrollViewElement(
    val id: Int,
    val testregel: ResultTableTestregel,
    val sideId: String,
    val side: String,
    val brukar: String,
    val sistLagra: Instant,
    val kommentar: String,
    val status: ResultatStatus,
    val element: Element,
    val testgrunnlagId: Int,
    val loeysingId: Int,
    val ekstraSjekk:Boolean,
)

data class ResultTableTestregel(val testregelId: Int,val testregelNamn:String, val krav:String)
