package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*

/**
 * JPA Entity for Loeysing table
 * Represents a solution/vendor being tested
 */
@Entity
@Table(name = "loeysing", schema = "testlab2_testing")
data class Loeysing(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "namn")
    val namn: String?,

    @Column(name = "url")
    val url: String?,

    @Column(name = "orgnummer")
    val orgnummer: String?,

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "utval_loeysing",
        schema = "testlab2_testing",
        joinColumns = [JoinColumn(name = "loeysing_id")],
        inverseJoinColumns = [JoinColumn(name = "utval_id")]
    )
    val utvalar: List<Utval> = emptyList()
) {
    constructor() : this(
        id = null,
        namn = null,
        url = null,
        orgnummer = null,
        utvalar = emptyList()
    )
}

