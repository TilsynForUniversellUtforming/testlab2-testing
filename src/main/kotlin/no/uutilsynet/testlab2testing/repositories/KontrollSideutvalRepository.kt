package no.uutilsynet.testlab2testing.repositories

import no.uutilsynet.testlab2testing.repositories.entity.KontrollSideutval
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

/**
 * Spring Data JPA Repository for KontrollSideutval entity
 */
@Repository
interface KontrollSideutvalRepository : JpaRepository<KontrollSideutval, Int> {

    /**
     * Find all sideutval for a specific kontroll
     */
    fun findByKontrollId(kontrollId: Int): List<KontrollSideutval>

    /**
     * Find all sideutval for a specific loeysing
     */
    fun findByLoeysingId(loeysingId: Int): List<KontrollSideutval>

    /**
     * Find all sideutval of a specific type
     */
    fun findBySideutvalTypeId(sideutvalTypeId: Int): List<KontrollSideutval>

    /**
     * Find sideutval by kontroll and loeysing
     */
    fun findByKontrollIdAndLoeysingId(kontrollId: Int, loeysingId: Int): List<KontrollSideutval>

    /**
     * Find sideutval by kontroll and type
     */
    fun findByKontrollIdAndSideutvalTypeId(kontrollId: Int, sideutvalTypeId: Int): List<KontrollSideutval>

    /**
     * Delete all sideutval for a specific kontroll
     */
    fun deleteByKontrollId(kontrollId: Int)

    /**
     * Find sideutval by URL
     */
    @Query("""
        SELECT ks FROM KontrollSideutval ks 
        WHERE ks.url = :url
    """)
    fun findByUrl(@Param("url") url: String): List<KontrollSideutval>
}

