package dev.cankolay.unibyte.server.module.user.entity

import dev.cankolay.unibyte.server.module.storage.image.entity.Image
import jakarta.persistence.*
import org.hibernate.annotations.DynamicUpdate

@Entity
@DynamicUpdate
@Table(name = "profiles")
class Profile(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @Column(length = 100)
    var name: String? = null,

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "picture_id")
    var picture: Image? = null,

    @Enumerated(EnumType.STRING)
    var gender: ProfileGender? = null,

    @Column(nullable = false)
    var `public`: Boolean = false,

    @Column(nullable = false)
    var dev: Boolean = false,
)

enum class ProfileGender(val value: String) {
    MALE(value = "male"),
    FEMALE(value = "female");

    companion object {
        fun fromValue(value: String): ProfileGender? =
            entries.firstOrNull { it.value.equals(value, ignoreCase = true) }
    }
}
