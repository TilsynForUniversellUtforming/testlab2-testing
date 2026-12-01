package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*

/**
 * JPA Entity for sideutval_type table
 * Represents types of side selections/elements
 */
@Entity
@Table(name = "sideutval_type", schema = "testlab2_testing")
data class SideutvalType(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "type")
    val type: String?
) {
    constructor() : this(
        id = null,
        type = null
    )
}

