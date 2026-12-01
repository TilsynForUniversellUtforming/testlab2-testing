package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*
import java.time.Instant

/**
 * JPA Entity for testkoeyring table
 * Represents a test run for a specific solution
 */
@Entity
@Table(name = "testkoeyring", schema = "testlab2_testing")
data class Testkoeyring(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "maaling_id")
    val maalingId: Int?,

    @Column(name = "loeysing_id")
    val loeysingId: Int?,

    @Column(name = "status", nullable = false, columnDefinition = "TEXT")
    val status: String,

    @Column(name = "status_url", nullable = false, columnDefinition = "TEXT")
    val statusUrl: String,

    @Column(name = "sist_oppdatert", nullable = false)
    val sistOppdatert: Instant,

    @Column(name = "feilmelding", columnDefinition = "TEXT")
    val feilmelding: String?
) {
    constructor() : this(
        id = null,
        maalingId = null,
        loeysingId = null,
        status = "",
        statusUrl = "",
        sistOppdatert = Instant.now(),
        feilmelding = null
    )
}

