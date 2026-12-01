package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*
import java.time.Instant

/**
 * JPA Entity for styringsdata_paalegg table
 * Represents enforcement notices/paalegg
 */
@Entity
@Table(name = "styringsdata_paalegg", schema = "testlab2_testing")
data class StyringsdataPaalegg(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "vedtak_dato", nullable = false)
    val vedtakDato: Instant,

    @Column(name = "frist")
    val frist: Instant?
) {
    constructor() : this(
        id = null,
        vedtakDato = Instant.now(),
        frist = null
    )
}

/**
 * JPA Entity for styringsdata_klage table
 * Represents complaints/klage
 */
@Entity
@Table(name = "styringsdata_klage", schema = "testlab2_testing")
data class StyringsdataKlage(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "klage_type", nullable = false)
    val klageType: String,

    @Column(name = "klage_mottatt_dato", nullable = false)
    val klageMottattDato: Instant,

    @Column(name = "klage_avgjort_dato")
    val klageAvgjortDato: Instant?,

    @Column(name = "resultat_klage_tilsyn")
    val resultatKlageTilsyn: String?,

    @Column(name = "klage_dato_departement")
    val klageDatoDepartement: Instant?,

    @Column(name = "resultat_klage_departement")
    val resultatKlageDepartement: String?
) {
    constructor() : this(
        id = null,
        klageType = "",
        klageMottattDato = Instant.now(),
        klageAvgjortDato = null,
        resultatKlageTilsyn = null,
        klageDatoDepartement = null,
        resultatKlageDepartement = null
    )
}

/**
 * JPA Entity for styringsdata_bot table
 * Represents penalties/fines/bot
 */
@Entity
@Table(name = "styringsdata_bot", schema = "testlab2_testing")
data class StyringsdataBot(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "beloep_dag", nullable = false)
    val beloepDag: Int,

    @Column(name = "oeking_etter_dager", nullable = false)
    val oekingEtterDager: Int,

    @Column(name = "oekning_type", nullable = false)
    val oekningType: String,

    @Column(name = "oeking_sats", nullable = false)
    val oekingSats: Int,

    @Column(name = "vedtak_dato", nullable = false)
    val vedtakDato: Instant,

    @Column(name = "start_dato", nullable = false)
    val startDato: Instant,

    @Column(name = "slutt_dato")
    val sluttDato: Instant?,

    @Column(name = "kommentar", columnDefinition = "TEXT")
    val kommentar: String?
) {
    constructor() : this(
        id = null,
        beloepDag = 0,
        oekingEtterDager = 0,
        oekningType = "",
        oekingSats = 0,
        vedtakDato = Instant.now(),
        startDato = Instant.now(),
        sluttDato = null,
        kommentar = null
    )
}

