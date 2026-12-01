package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*
import java.time.Instant

/**
 * JPA Entity for testgrunnlag table
 * Represents the foundation/basis for a test
 */
@Entity
@Table(name = "testgrunnlag", schema = "testlab2_testing")
data class Testgrunnlag(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "uuid")
    val uuid: String?,

    @Column(name = "maaling_id")
    val maalingId: Int?,

    @Column(name = "loeysing_id")
    val loeysingId: Int?,

    @Column(name = "oppretta_dato")
    val opprettaDato: Instant?,

    @OneToMany(cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    @JoinColumn(name = "testgrunnlag_id")
    val testresultat: List<TestresultatIk> = emptyList()
) {
    constructor() : this(
        id = null,
        uuid = null,
        maalingId = null,
        loeysingId = null,
        opprettaDato = null,
        testresultat = emptyList()
    )
}

