package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*

/**
 * JPA Entity for tema table
 * Represents a theme or topic in testing
 */
@Entity
@Table(name = "tema", schema = "testlab2_testing")
data class Tema(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "namn")
    val namn: String?
) {
    constructor() : this(
        id = null,
        namn = null
    )
}

