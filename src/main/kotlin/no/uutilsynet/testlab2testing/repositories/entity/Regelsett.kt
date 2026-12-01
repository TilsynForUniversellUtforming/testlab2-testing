package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*

/**
 * JPA Entity for Regelsett table
 * Represents a set of test rules/requirements (e.g., WCAG 2.1 rules)
 */
@Entity
@Table(name = "regelsett", schema = "testlab2_testing")
data class Regelsett(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "namn", nullable = false)
    val namn: String,

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "regelsett_testregel",
        schema = "testlab2_testing",
        joinColumns = [JoinColumn(name = "idRegelsett")],
        inverseJoinColumns = [JoinColumn(name = "idTestregel")]
    )
    val testregler: List<Testregel> = emptyList()
) {
    constructor() : this(
        id = null,
        namn = "",
        testregler = emptyList()
    )
}

