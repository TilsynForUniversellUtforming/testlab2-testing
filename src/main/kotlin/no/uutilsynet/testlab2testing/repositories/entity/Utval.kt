package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*

/**
 * JPA Entity for Utval table
 * Represents a selection/collection of solutions
 */
@Entity
@Table(name = "utval", schema = "testlab2_testing")
data class Utval(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "namn", columnDefinition = "TEXT")
    val namn: String?,

    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "utvalar")
    val loeysingar: List<Loeysing> = emptyList()
) {
    constructor() : this(
        id = null,
        namn = null,
        loeysingar = emptyList()
    )
}

