package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*
import java.time.Instant
import no.uutilsynet.testlab2.constants.Kontrolltype

/**
 * JPA Entity for Kontroll table in testlab2_testing schema
 *
 * This replaces the need for custom KontrollDAO and provides
 * automatic persistence and relationship management.
 */
@Entity
@Table(name = "kontroll", schema = "testlab2_testing")
data class Kontroll(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "tittel", nullable = false, columnDefinition = "TEXT")
    val tittel: String,

    @Column(name = "saksbehandler", nullable = false, columnDefinition = "TEXT")
    val saksbehandler: String,

    @Column(name = "sakstype", columnDefinition = "TEXT")
    val sakstype: String?,

    @Column(name = "arkivreferanse", columnDefinition = "TEXT")
    val arkivreferanse: String?,

    @Column(name = "kontrolltype", columnDefinition = "VARCHAR")
    val kontrolltype: String?,

    @Column(name = "utval_id")
    val utvalId: Int?,

    @Column(name = "utval_namn", columnDefinition = "VARCHAR")
    val utvalNamn: String?,

    @Column(name = "utval_oppretta")
    val utvalOppretta: Instant?,

    @Column(name = "regelsett_id")
    val regelsettId: Int?,

    @Column(name = "oppretta_dato")
    val opprettaDato: Instant? = Instant.now(),

    @OneToMany(cascade = [CascadeType.ALL], fetch = FetchType.LAZY, orphanRemoval = true)
    @JoinColumn(name = "kontroll_id")
    val sideutval: List<KontrollSideutval> = emptyList(),

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "kontroll_testreglar",
        schema = "testlab2_testing",
        joinColumns = [JoinColumn(name = "kontroll_id")],
        inverseJoinColumns = [JoinColumn(name = "testregel_id")]
    )
    val testregler: List<Testregel> = emptyList(),

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "kontroll_loeysing",
        schema = "testlab2_testing",
        joinColumns = [JoinColumn(name = "kontroll_id")],
        inverseJoinColumns = [JoinColumn(name = "loeysing_id")]
    )
    val loeysingListe: List<Int> = emptyList()
) {
    constructor() : this(
        id = null,
        tittel = "",
        saksbehandler = "",
        sakstype = null,
        arkivreferanse = null,
        kontrolltype = null,
        utvalId = null,
        utvalNamn = null,
        utvalOppretta = null,
        regelsettId = null,
        opprettaDato = Instant.now(),
        sideutval = emptyList(),
        testregler = emptyList(),
        loeysingListe = emptyList()
    )
}

