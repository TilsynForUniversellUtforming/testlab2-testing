package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*

/**
 * JPA Entity for testresultat_bilde table
 * Represents images/screenshots associated with test results
 */
@Entity
@Table(name = "testresultat_bilde", schema = "testlab2_testing")
data class TestresultatBilde(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "testresultat_id")
    val testresultatId: Int?,

    @Column(name = "bilde", columnDefinition = "BYTEA")
    val bilde: ByteArray?
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is TestresultatBilde) return false
        return id == other.id
    }

    override fun hashCode(): Int {
        return id?.hashCode() ?: 0
    }

    constructor() : this(
        id = null,
        testresultatId = null,
        bilde = null
    )
}

