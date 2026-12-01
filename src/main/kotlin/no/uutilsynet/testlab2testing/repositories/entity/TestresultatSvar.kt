package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*

/**
 * JPA Entity for testresultat_ik_svar table
 * Represents answers/responses in a test result
 */
@Entity
@Table(name = "testresultat_ik_svar", schema = "testlab2_testing")
data class TestresultatSvar(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "testresultat_id")
    val testresultatId: Int?,

    @Column(name = "svar", columnDefinition = "TEXT")
    val svar: String?
) {
    constructor() : this(
        id = null,
        testresultatId = null,
        svar = null
    )
}

