package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*

/**
 * JPA Entity for Nettside table
 * Represents a website/page being tested
 */
@Entity
@Table(name = "nettside", schema = "testlab2_testing")
data class Nettside(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "crawlresultat_id")
    val crawlresultatId: Int?,

    @Column(name = "url", columnDefinition = "TEXT")
    val url: String?
) {
    constructor() : this(
        id = null,
        crawlresultatId = null,
        url = null
    )
}

