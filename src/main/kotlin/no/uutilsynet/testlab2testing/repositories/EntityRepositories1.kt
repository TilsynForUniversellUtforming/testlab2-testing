package no.uutilsynet.testlab2testing.repositories

import no.uutilsynet.testlab2testing.repositories.entity.*
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface MaalingRepository : JpaRepository<Maaling, Int> {
    fun findByNamn(namn: String): List<Maaling>
    fun findByLoeysingId(loeysingId: Int): List<Maaling>
    fun findBySakId(sakId: Int): List<Maaling>
}

@Repository
interface LoeysingRepository : JpaRepository<Loeysing, Int> {
    fun findByNamn(namn: String): Loeysing?
    fun findByOrgnummer(orgnummer: String): Loeysing?
    @Query("SELECT l FROM Loeysing l JOIN l.utvalar u WHERE u.id = :utvalId")
    fun findByUtval(@Param("utvalId") utvalId: Int): List<Loeysing>
}

@Repository
interface UtvalRepository : JpaRepository<Utval, Int> {
    fun findByNamn(namn: String): Utval?
    @Query("SELECT u FROM Utval u JOIN u.loeysingar l WHERE l.id = :loeysingId")
    fun findByLoeysing(@Param("loeysingId") loeysingId: Int): List<Utval>
}

@Repository
interface RegelsettRepository : JpaRepository<Regelsett, Int> {
    fun findByNamn(namn: String): Regelsett?
    @Query("SELECT r FROM Regelsett r JOIN r.testregler t WHERE t.id = :testregelId")
    fun findByTestregel(@Param("testregelId") testregelId: Int): List<Regelsett>
}

@Repository
interface TestkoeyringRepository : JpaRepository<Testkoeyring, Int> {
    fun findByMaalingId(maalingId: Int): List<Testkoeyring>
    fun findByLoeysingId(loeysingId: Int): List<Testkoeyring>
    fun findByStatus(status: String): List<Testkoeyring>
}

@Repository
interface NettsideRepository : JpaRepository<Nettside, Int> {
    fun findByUrl(url: String): List<Nettside>
    fun findByCrawlresultatId(crawlresultatId: Int): List<Nettside>
}

@Repository
interface CrawlResultatRepository : JpaRepository<CrawlResultat, Int> {
    fun findByLoeysingId(loeysingId: Int): List<CrawlResultat>
    fun findByStatus(status: String): List<CrawlResultat>
}

@Repository
interface StegRepository : JpaRepository<Steg, Int> {
    fun findByTestregelId(testregelId: Int): List<Steg>
    fun findByType(type: String): List<Steg>
}

@Repository
interface RutingRepository : JpaRepository<Ruting, Int> {
    fun findByStegId(stegId: Int): List<Ruting>
    fun findBySvar(svar: String): List<Ruting>
}

@Repository
interface TestRepository : JpaRepository<Test, Int> {
    fun findByTestregelId(testregelId: Int): List<Test>
    fun findByMaalingId(maalingId: Int): List<Test>
    fun findByTestresultat(testresultat: String): List<Test>
}

@Repository
interface BrukarRepository : JpaRepository<Brukar, Int> {
    fun findByBrukarnamn(brukarnamn: String): Brukar?
}

@Repository
interface SakRepository : JpaRepository<Sak, Int> {
    fun findByVirksomhet(virksomhet: String): List<Sak>
    fun findByNamn(namn: String): List<Sak>
}

