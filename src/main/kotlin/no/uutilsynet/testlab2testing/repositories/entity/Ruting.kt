package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*

/**
 * JPA Entity for Ruting table
 * Represents a routing/branching rule based on a test step answer
 */
@Entity
@Table(name = "ruting", schema = "testlab2_testing")
data class Ruting(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "svar", nullable = false)
    val svar: String,

    @Column(name = "type", nullable = false)
    val type: String,

    @Column(name = "idSteg")
    val stegId: Int?,

    @Column(name = "rutingSteg")
    val rutingSteg: Int?
) {
    constructor() : this(
        id = null,
        svar = "",
        type = "",
        stegId = null,
        rutingSteg = null
    )
}

