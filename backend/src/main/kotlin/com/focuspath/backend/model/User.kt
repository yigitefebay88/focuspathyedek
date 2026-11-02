package com.focuspath.backend.model

import jakarta.persistence.*

@Entity
@Table(name = "users")
data class User(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(unique = true, nullable = false)
    val email: String = "",

    val username: String = "",

    var xp: Long = 0,

    var coins: Int = 0,

    var level: Int = 1,

    @Column(length = 2048)
    var photoUrl: String? = null,

    @ManyToMany
    @JoinTable(
        name = "user_friends",
        joinColumns = [JoinColumn(name = "user_id")],
        inverseJoinColumns = [JoinColumn(name = "friend_id")]
    )
    @com.fasterxml.jackson.annotation.JsonIgnore
    val friends: MutableSet<User> = mutableSetOf(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    var team: Team? = null
) {
    // friends/team are bidirectional relations; including them in the generated
    // equals/hashCode/toString causes infinite recursion (StackOverflowError).
    // email is unique and non-null, so it is a stable identity.
    override fun equals(other: Any?): Boolean =
        this === other || (other is User && email == other.email)

    override fun hashCode(): Int = email.hashCode()

    override fun toString(): String = "User(id=$id, email=$email, username=$username)"
}
