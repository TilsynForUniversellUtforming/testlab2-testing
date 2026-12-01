package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*
import java.time.Instant

/**
 * JPA Entity for styringsdata table
 * Main entity representing enforcement/governance data
 */
@Entity
@Table(name = "styringsdata", schema = "testlab2_testing")
data class Styringsdata(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "kontroll_id")
    val kontrollId: Int?,

    @Column(name = "loeysing_id")
    val loeysingId: Int?,

    @Column(name = "ansvarleg", nullable = false)
    val ansvarleg: String,

    @Column(name = "oppretta", nullable = false)
    val oppretta: Instant,

    @Column(name = "frist", nullable = false)
    val frist: Instant,

    @Column(name = "reaksjon", nullable = false)
    val reaksjon: String,

    @Column(name = "paalegg_reaksjon", nullable = false)
    val paaleggReaksjon: String,

    @Column(name = "paalegg_klage_reaksjon", nullable = false)
    val paaleggKlageReaksjon: String,

    @Column(name = "bot_reaksjon", nullable = false)
    val botReaksjon: String,

    @Column(name = "bot_klage_reaksjon", nullable = false)
    val botKlageReaksjon: String,

    @Column(name = "paalegg_id")
    val paaleggId: Int?,

    @Column(name = "paalegg_klage_id")
    val paaleggKlageId: Int?,

    @Column(name = "bot_id")
    val botId: Int?,

    @Column(name = "bot_klage_id")
    val botKlageId: Int?,

    @Column(name = "sist_lagra", nullable = false)
    val sistLagra: Instant
) {
    constructor() : this(
        id = null,
        kontrollId = null,
        loeysingId = null,
        ansvarleg = "",
        oppretta = Instant.now(),
        frist = Instant.now(),
        reaksjon = "",
        paaleggReaksjon = "",
        paaleggKlageReaksjon = "",
        botReaksjon = "",
        botKlageReaksjon = "",
        paaleggId = null,
        paaleggKlageId = null,
        botId = null,
        botKlageId = null,
        sistLagra = Instant.now()
    )
}

