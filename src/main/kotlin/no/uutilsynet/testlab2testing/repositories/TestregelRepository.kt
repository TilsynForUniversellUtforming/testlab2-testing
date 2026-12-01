package no.uutilsynet.testlab2testing.repositories

import no.uutilsynet.testlab2testing.repositories.entity.Testregel
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

/**
 * Spring Data JPA Repository for Testregel entity
 */
@Repository
interface TestregelRepository : JpaRepository<Testregel, Int> {

    /**
     * Find testregel by kravId
     */
    fun findByKravId(kravId: Int): List<Testregel>

    /**
     * Find testregel by type
     */
    fun findByType(type: String): List<Testregel>

    /**
     * Find testregel by referanseAct
     */
    fun findByReferanseAct(referanseAct: String): List<Testregel>

    /**
     * Find all testregler associated with a specific regelsett
     */
    @Query("""
        SELECT t FROM Testregel t 
        JOIN RegelsettTestregel rt ON t.id = rt.testregelId 
        WHERE rt.regelsettId = :regelsettId
    """)
    fun findByRegelsett(@Param("regelsettId") regelsettId: Int): List<Testregel>

    /**
     * Find all testregler used in a specific kontroll
     */
    @Query("""
        SELECT t FROM Testregel t 
        JOIN t.kontroller k 
        WHERE k.id = :kontrollId
    """)
    fun findByKontroll(@Param("kontrollId") kontrollId: Int): List<Testregel>
}

