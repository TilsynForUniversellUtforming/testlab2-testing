package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*

/**
 * JPA Entity for crawlresultat table
 * Represents the result of a web crawl for a specific solution
 */
@Entity
@Table(name = "crawlresultat", schema = "testlab2_testing")
data class CrawlResultat(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "loeysingId", nullable = false)
    val loeysingId: Int,

    @Column(name = "status", nullable = false)
    val status: String,

    @Column(name = "nettstader", columnDefinition = "text[]")
    val nettstader: Array<String>?,

    @OneToMany(cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    @JoinColumn(name = "crawlresultat_id")
    val nettsider: List<Nettside> = emptyList()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CrawlResultat) return false
        return id == other.id
    }

    override fun hashCode(): Int {
        return id?.hashCode() ?: 0
    }

    constructor() : this(
        id = null,
        loeysingId = 0,
        status = "",
        nettstader = null,
        nettsider = emptyList()
    )
}

