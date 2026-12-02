package no.uutilsynet.testlab2testing.inngaendekontroll.testoverview

import no.uutilsynet.testlab2testing.inngaendekontroll.testgrunnlag.TestgrunnlagService
import no.uutilsynet.testlab2testing.inngaendekontroll.testresultat.TestResultatDAO
import no.uutilsynet.testlab2testing.inngaendekontroll.testresultat.TestresultatService
import org.springframework.data.relational.core.sql.In
import org.springframework.stereotype.Service

@Service
class TestContextService(
    private val testgrunnlagService: TestgrunnlagService,
    private val testResultatDAO: TestResultatDAO
) {

    fun getTestresultsForResultTable(testgrunnlagId: Int): List<ResultatManuellKontrollViewElement> {

        val testresults = testResultatDAO.getManyResults(testgrunnlagId)
        return listOf()
    }
}