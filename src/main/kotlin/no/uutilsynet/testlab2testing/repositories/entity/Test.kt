package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*

/**
 * JPA Entity for Test table (legacy - may be used for test results)
 * Represents a test result for an element
 */
@Entity
@Table(name = "test", schema = "testlab2_testing")
data class Test(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "testresultat", nullable = false)
    val testresultat: String,

    @Column(name = "testresultatBeskrivelse", nullable = false)
    val testresultatBeskrivelse: String,

    @Column(name = "side", nullable = false)
    val side: String,

    @Column(name = "elementbeskrivelse", nullable = false)
    val elementbeskrivelse: String,

    @Column(name = "elementHtmlkode", nullable = false, columnDefinition = "TEXT")
    val elementHtmlkode: String,

    @Column(name = "elementPeikar", nullable = false)
    val elementPeikar: String,

    @Column(name = "idTestregel")
    val testregelId: Int?,

    @Column(name = "idMaaling")
    val maalingId: Int?
) {
    constructor() : this(
        id = null,
        testresultat = "",
        testresultatBeskrivelse = "",
        side = "",
        elementbeskrivelse = "",
        elementHtmlkode = "",
        elementPeikar = "",
        testregelId = null,
        maalingId = null
    )
}

