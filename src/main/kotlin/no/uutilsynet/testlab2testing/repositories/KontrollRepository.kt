package no.uutilsynet.testlab2testing.repositories

import no.uutilsynet.testlab2testing.repositories.entity.Kontroll
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

/**
 * Spring Data JPA Repository for Kontroll entity
 *
 * This replaces the need for custom KontrollDAO and provides
 * built-in CRUD operations plus custom query methods.
 */
@Repository
interface KontrollRepository : JpaRepository<Kontroll, Int> {

    /**
     * Find all kontroller for a specific saksbehandler (user)
     */
    fun findBySaksbehandler(saksbehandler: String): List<Kontroll>

    /**
     * Find kontroller by tittel
     */
    fun findByTittel(tittel: String): List<Kontroll>

    /**
     * Find kontroller by sakstype
     */
    fun findBySakstype(sakstype: String): List<Kontroll>

    /**
     * Find kontroller by arkivreferanse
     */
    fun findByArkivreferanse(arkivreferanse: String): List<Kontroll>

    /**
     * Find kontroller by kontrolltype
     */
    fun findByKontrolltype(kontrolltype: String): List<Kontroll>

    /**
     * Find all kontroller associated with a specific regelsett
     */
    @Query("""
        SELECT k FROM Kontroll k 
        WHERE k.regelsettId = :regelsettId
    """)
    fun findByRegelsett(@Param("regelsettId") regelsettId: Int): List<Kontroll>

    /**
     * Find all kontroller associated with a specific utval
     */
    @Query("""
        SELECT k FROM Kontroll k 
        WHERE k.utvalId = :utvalId
    """)
    fun findByUtval(@Param("utvalId") utvalId: Int): List<Kontroll>

    /**
     * Find kontroller by saksbehandler and sakstype
     */
    fun findBySaksbehandlerAndSakstype(saksbehandler: String, sakstype: String): List<Kontroll>

    /**
     * Find all kontroller for a specific loeysing via many-to-many relationship
     */
    @Query("""
        SELECT k FROM Kontroll k 
        JOIN k.loeysingListe l 
        WHERE l = :loeysingId
    """)
    fun findByLoeysing(@Param("loeysingId") loeysingId: Int): List<Kontroll>

    /**
     * Find kontroller that have specific testregler
     */
    @Query("""
        SELECT k FROM Kontroll k 
        JOIN k.testregler t 
        WHERE t.id = :testregelId
    """)
    fun findByTestregel(@Param("testregelId") testregelId: Int): List<Kontroll>
}

