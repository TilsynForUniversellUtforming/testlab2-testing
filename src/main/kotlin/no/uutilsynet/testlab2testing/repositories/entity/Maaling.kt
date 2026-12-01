package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*
import java.time.LocalDate

/**
 * JPA Entity for Maaling table
 * Represents a measurement/test campaign for accessibility testing
 */
@Entity
@Table(name = "maalingv1", schema = "testlab2_testing")
data class Maaling(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "namn", nullable = false)
    val namn: String,

    @Column(name = "idLoeysing")
    val loeysingId: Int?,

    @Column(name = "idSak")
    val sakId: Int?,

    @Column(name = "datoStart", nullable = false)
    val datoStart: LocalDate,

    @Column(name = "datoSlutt", nullable = false)
    val datoSlutt: LocalDate,

    @OneToMany(cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    @JoinColumn(name = "maaling_id")
    val testrunnResults: List<Testkoeyring> = emptyList()
) {
    constructor() : this(
        id = null,
        namn = "",
        loeysingId = null,
        sakId = null,
        datoStart = LocalDate.now(),
        datoSlutt = LocalDate.now(),
        testrunnResults = emptyList()
    )
}

