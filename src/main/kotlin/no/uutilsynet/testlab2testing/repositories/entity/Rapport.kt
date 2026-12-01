package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*
import java.time.Instant

/**
 * JPA Entity for rapport table
 * Represents a generated report
 */
@Entity
@Table(name = "rapport", schema = "testlab2_testing")
data class Rapport(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "navn")
    val navn: String?,

    @Column(name = "oppretta_dato")
    val opprettaDato: Instant?,

    @Column(name = "rapport_data", columnDefinition = "BYTEA")
    val rapportData: ByteArray?
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Rapport) return false
        return id == other.id
    }

    override fun hashCode(): Int {
        return id?.hashCode() ?: 0
    }

    constructor() : this(
        id = null,
        navn = null,
        opprettaDato = null,
        rapportData = null
    )
}

