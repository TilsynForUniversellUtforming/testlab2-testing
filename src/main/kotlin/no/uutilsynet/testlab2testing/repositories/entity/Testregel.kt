package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*

/**
 * JPA Entity for Testregel table in testlab2_testing schema
 */
@Entity
@Table(name = "testregel", schema = "testlab2_testing")
data class Testregel(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "kravId")
    val kravId: Int?,

    @Column(name = "referanseact", columnDefinition = "VARCHAR")
    val referanseAct: String?,

    @Column(name = "kravTilSamsvar", columnDefinition = "TEXT", nullable = false)
    val kravTilSamsvar: String,

    @Column(name = "type", columnDefinition = "VARCHAR", nullable = false)
    val type: String
) {
    constructor() : this(
        id = null,
        kravId = null,
        referanseAct = null,
        kravTilSamsvar = "",
        type = ""
    )
}

