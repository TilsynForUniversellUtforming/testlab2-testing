package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*
import java.time.Instant

/**
 * JPA Entity for testresultat_ik table
 * Represents test results for an accessibility check (IK = Innholdskasuistikk?)
 */
@Entity
@Table(name = "testresultat_ik", schema = "testlab2_testing")
data class TestresultatIk(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "testgrunnlag_id")
    val testgrunnlagId: Int?,

    @Column(name = "testregel_id")
    val testregelId: Int?,

    @Column(name = "testresultat")
    val testresultat: String?,

    @Column(name = "tal_element_samsvar")
    val talElementSamsvar: Int?,

    @Column(name = "tal_element_brot")
    val talElementBrot: Int?,

    @Column(name = "tal_element_varsel")
    val talElementVarsel: Int?,

    @Column(name = "tal_element_ikkje_forekomst")
    val talElementIkkjeForekompst: Int?,

    @Column(name = "oppretta_dato")
    val opprettaDato: Instant?,

    @OneToMany(cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    @JoinColumn(name = "testresultat_id")
    val svar: List<TestresultatSvar> = emptyList(),

    @OneToMany(cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    @JoinColumn(name = "testresultat_id")
    val bilder: List<TestresultatBilde> = emptyList()
) {
    constructor() : this(
        id = null,
        testgrunnlagId = null,
        testregelId = null,
        testresultat = null,
        talElementSamsvar = null,
        talElementBrot = null,
        talElementVarsel = null,
        talElementIkkjeForekompst = null,
        opprettaDato = null,
        svar = emptyList(),
        bilder = emptyList()
    )
}

