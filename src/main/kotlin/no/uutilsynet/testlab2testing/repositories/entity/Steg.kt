package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*

/**
 * JPA Entity for Steg table
 * Represents a step/question in a test procedure
 */
@Entity
@Table(name = "steg", schema = "testlab2_testing")
data class Steg(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "spm", nullable = false)
    val spm: String,

    @Column(name = "hjelpetekst", nullable = false, columnDefinition = "TEXT")
    val hjelpetekst: String,

    @Column(name = "type", nullable = false)
    val type: String,

    @Column(name = "kilde", nullable = false)
    val kilde: String,

    @Column(name = "idTestregel")
    val testregelId: Int?,

    @OneToMany(cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    @JoinColumn(name = "idSteg")
    val rutingar: List<Ruting> = emptyList()
) {
    constructor() : this(
        id = null,
        spm = "",
        hjelpetekst = "",
        type = "",
        kilde = "",
        testregelId = null,
        rutingar = emptyList()
    )
}

