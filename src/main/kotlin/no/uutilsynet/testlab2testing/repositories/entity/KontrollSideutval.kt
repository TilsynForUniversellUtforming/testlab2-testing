package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*

/**
 * JPA Entity for kontroll_sideutval table in testlab2_testing schema
 */
@Entity
@Table(name = "kontroll_sideutval", schema = "testlab2_testing")
data class KontrollSideutval(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "kontroll_id", nullable = false)
    val kontrollId: Int,

    @Column(name = "sideutval_type_id", nullable = false)
    val sideutvalTypeId: Int,

    @Column(name = "loeysing_id", nullable = false)
    val loeysingId: Int,

    @Column(name = "egendefinert_objekt", columnDefinition = "TEXT")
    val egendefinertObjekt: String?,

    @Column(name = "url", columnDefinition = "TEXT")
    val url: String?,

    @Column(name = "begrunnelse", columnDefinition = "TEXT")
    val begrunnelse: String?
) {
    constructor() : this(
        id = null,
        kontrollId = 0,
        sideutvalTypeId = 0,
        loeysingId = 0,
        egendefinertObjekt = null,
        url = null,
        begrunnelse = null
    )
}

