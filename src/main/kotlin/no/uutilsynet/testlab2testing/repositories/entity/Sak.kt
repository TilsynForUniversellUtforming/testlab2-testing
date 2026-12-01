package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*

/**
 * JPA Entity for sak table
 * Represents a case/matter being tracked
 */
@Entity
@Table(name = "sak", schema = "testlab2_testing")
data class Sak(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "virksomhet", length = 9, nullable = false)
    val virksomhet: String,

    @Column(name = "namn")
    val namn: String?
) {
    constructor() : this(
        id = null,
        virksomhet = "",
        namn = null
    )
}

