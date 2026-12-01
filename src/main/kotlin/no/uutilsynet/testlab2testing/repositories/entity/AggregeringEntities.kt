package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*

/**
 * JPA Entity for aggregering_testregel table
 * Represents aggregated test rule results
 */
@Entity
@Table(name = "aggregering_testregel", schema = "testlab2_testing")
data class AggregeringTestregel(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "maaling_id")
    val maalingId: Int?,

    @Column(name = "loeysing_id", nullable = false)
    val loeysingId: Int,

    @Column(name = "suksesskriterium", nullable = false)
    val suksesskriterium: Int,

    @Column(name = "fleire_suksesskriterium", columnDefinition = "varchar[]")
    val fleireSuksesskriterium: Array<String>?,

    @Column(name = "testregel_id")
    val testregelId: Int?,

    @Column(name = "tal_element_samsvar")
    val talElementSamsvar: Int?,

    @Column(name = "tal_element_brot")
    val talElementBrot: Int?,

    @Column(name = "tal_element_varsel")
    val talElementVarsel: Int?,

    @Column(name = "tal_element_ikkje_forekomst")
    val talElementIkkjeForekompst: Int?,

    @Column(name = "tal_sider_samsvar")
    val talSiderSamsvar: Int?,

    @Column(name = "tal_sider_brot")
    val talSiderBrot: Int?,

    @Column(name = "tal_sider_ikkje_forekomst")
    val talSiderIkkjeForekompst: Int?,

    @Column(name = "testregel_gjennomsnittleg_side_brot_prosent")
    val testregelGjennomsnittlegSideBrotProsent: Double?,

    @Column(name = "testregel_gjennomsnittleg_side_samsvar_prosent")
    val testregelGjennomsnittlegSideSamsvarProsent: Double?
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AggregeringTestregel) return false
        return id == other.id
    }

    override fun hashCode(): Int {
        return id?.hashCode() ?: 0
    }

    constructor() : this(
        id = null,
        maalingId = null,
        loeysingId = 0,
        suksesskriterium = 0,
        fleireSuksesskriterium = null,
        testregelId = null,
        talElementSamsvar = null,
        talElementBrot = null,
        talElementVarsel = null,
        talElementIkkjeForekompst = null,
        talSiderSamsvar = null,
        talSiderBrot = null,
        talSiderIkkjeForekompst = null,
        testregelGjennomsnittlegSideBrotProsent = null,
        testregelGjennomsnittlegSideSamsvarProsent = null
    )
}

/**
 * JPA Entity for aggregering_side table
 * Represents aggregated page-level results
 */
@Entity
@Table(name = "aggregering_side", schema = "testlab2_testing")
data class AggregaringSide(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "maaling_id")
    val maalingId: Int?,

    @Column(name = "loeysing_id", nullable = false)
    val loeysingId: Int,

    @Column(name = "side")
    val side: Int?,

    @Column(name = "gjennomsnittlig_brudd_prosent_tr")
    val gjennomsnittligBruddProsentTr: Int?,

    @Column(name = "tal_samsvar")
    val talSamsvar: Int?,

    @Column(name = "tal_brot")
    val talBrot: Int?,

    @Column(name = "tal_ikkje_forekomst")
    val talIkkjeForekompst: Int?
) {
    constructor() : this(
        id = null,
        maalingId = null,
        loeysingId = 0,
        side = null,
        gjennomsnittligBruddProsentTr = null,
        talSamsvar = null,
        talBrot = null,
        talIkkjeForekompst = null
    )
}

/**
 * JPA Entity for aggregering_suksesskriterium table
 * Represents aggregated success criteria results
 */
@Entity
@Table(name = "aggregering_suksesskriterium", schema = "testlab2_testing")
data class AggregeringSuksesskriterium(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "maaling_id")
    val maalingId: Int?,

    @Column(name = "loeysing_id", nullable = false)
    val loeysingId: Int,

    @Column(name = "suksesskriterium_id", nullable = false)
    val suksesskriteriumId: Int,

    @Column(name = "tal_sider_samsvar")
    val talSiderSamsvar: Int?,

    @Column(name = "tal_sider_brot")
    val talSiderBrot: Int?,

    @Column(name = "tal_sider_sider_ikkje_forekomst")
    val talSiderSiderIkkjeForekompst: Int?
) {
    constructor() : this(
        id = null,
        maalingId = null,
        loeysingId = 0,
        suksesskriteriumId = 0,
        talSiderSamsvar = null,
        talSiderBrot = null,
        talSiderSiderIkkjeForekompst = null
    )
}

