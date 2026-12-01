package no.uutilsynet.testlab2testing.repositories

import no.uutilsynet.testlab2testing.repositories.entity.*
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface TestresultatIkRepository : JpaRepository<TestresultatIk, Int> {
    fun findByTestgrunnlagId(testgrunnlagId: Int): List<TestresultatIk>
    fun findByTestregelId(testregelId: Int): List<TestresultatIk>
    fun findByTestresultat(testresultat: String): List<TestresultatIk>
}

@Repository
interface TestresultatSvarRepository : JpaRepository<TestresultatSvar, Int> {
    fun findByTestresultatId(testresultatId: Int): List<TestresultatSvar>
}

@Repository
interface TestresultatBildeRepository : JpaRepository<TestresultatBilde, Int> {
    fun findByTestresultatId(testresultatId: Int): List<TestresultatBilde>
}

@Repository
interface TestgrunnlagRepository : JpaRepository<Testgrunnlag, Int> {
    fun findByMaalingId(maalingId: Int): List<Testgrunnlag>
    fun findByLoeysingId(loeysingId: Int): List<Testgrunnlag>
    fun findByUuid(uuid: String): Testgrunnlag?
}

@Repository
interface TemaRepository : JpaRepository<Tema, Int> {
    fun findByNamn(namn: String): Tema?
}

@Repository
interface SideutvalTypeRepository : JpaRepository<SideutvalType, Int> {
    fun findByType(type: String): SideutvalType?
}

@Repository
interface RapportRepository : JpaRepository<Rapport, Int> {
    fun findByNavn(navn: String): List<Rapport>
}

@Repository
interface StyringsdataPaaleggRepository : JpaRepository<StyringsdataPaalegg, Int>

@Repository
interface StyringsdataKlageRepository : JpaRepository<StyringsdataKlage, Int>

@Repository
interface StyringsdataBotRepository : JpaRepository<StyringsdataBot, Int>

@Repository
interface StyringsdataRepository : JpaRepository<Styringsdata, Int> {
    fun findByKontrollId(kontrollId: Int): List<Styringsdata>
    fun findByLoeysingId(loeysingId: Int): List<Styringsdata>
    fun findByAnsvarleg(ansvarleg: String): List<Styringsdata>
}

@Repository
interface InhhaltypeTeestingRepository : JpaRepository<InnhaltypeTeesting, Int> {
    fun findByTestregelId(testregelId: Int): List<InnhaltypeTeesting>
    fun findByInnhaldstype(innhaldstype: String): List<InnhaltypeTeesting>
}

@Repository
interface TestobjektRepository : JpaRepository<Testobjekt, Int> {
    fun findByNamn(namn: String): Testobjekt?
}

@Repository
interface AggregeringTestregelRepository : JpaRepository<AggregeringTestregel, Int> {
    fun findByMaalingId(maalingId: Int): List<AggregeringTestregel>
    fun findByLoeysingId(loeysingId: Int): List<AggregeringTestregel>
    fun findByTestregelId(testregelId: Int): List<AggregeringTestregel>
}

@Repository
interface AggregiaringSideRepository : JpaRepository<AggregaringSide, Int> {
    fun findByMaalingId(maalingId: Int): List<AggregaringSide>
    fun findByLoeysingId(loeysingId: Int): List<AggregaringSide>
}

@Repository
interface AggregiaringSuksesskriteriumRepository : JpaRepository<AggregeringSuksesskriterium, Int> {
    fun findByMaalingId(maalingId: Int): List<AggregeringSuksesskriterium>
    fun findByLoeysingId(loeysingId: Int): List<AggregeringSuksesskriterium>
    fun findBySuksesskriteriumId(suksesskriteriumId: Int): List<AggregeringSuksesskriterium>
}


