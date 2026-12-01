package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*

/**
 * JPA Entity for innhaldstype_testing table
 * Represents content types for testing
 */
@Entity
@Table(name = "innhaldstype_testing", schema = "testlab2_testing")
data class InnhaltypeTeesting(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "testregel_id")
    val testregelId: Int?,

    @Column(name = "innhaldstype")
    val innhaldstype: String?
) {
    constructor() : this(
        id = null,
        testregelId = null,
        innhaldstype = null
    )
}

/**
 * JPA Entity for testobjekt table
 * Represents objects/elements being tested
 */
@Entity
@Table(name = "testobjekt", schema = "testlab2_testing")
data class Testobjekt(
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

