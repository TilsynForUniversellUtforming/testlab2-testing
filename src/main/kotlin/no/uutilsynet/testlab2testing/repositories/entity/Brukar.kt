package no.uutilsynet.testlab2testing.repositories.entity

import jakarta.persistence.*

/**
 * JPA Entity for brukar table
 * Represents a user of the system
 */
@Entity
@Table(name = "brukar", schema = "testlab2_testing")
data class Brukar(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Int? = null,

    @Column(name = "brukarnamn", nullable = false)
    val brukarnamn: String,

    @Column(name = "rollar", columnDefinition = "text[]")
    val rollar: Array<String>?
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Brukar) return false
        return id == other.id
    }

    override fun hashCode(): Int {
        return id?.hashCode() ?: 0
    }

    constructor() : this(
        id = null,
        brukarnamn = "",
        rollar = null
    )
}

