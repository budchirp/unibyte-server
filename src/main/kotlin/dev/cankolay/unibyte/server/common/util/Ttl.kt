package dev.cankolay.unibyte.server.common.util

import java.time.Duration

object Ttl {
    val ACCESS_TOKEN: Duration = Duration.ofDays(30)
    val SECURITY_TOKEN: Duration = Duration.ofMinutes(15)
    val EMAIL_VERIFICATION: Duration = Duration.ofHours(1)
    val PASSWORD_RESET: Duration = Duration.ofHours(1)
    val TWO_FACTOR_PENDING: Duration = Duration.ofMinutes(10)
    val TWO_FACTOR_CHALLENGE: Duration = Duration.ofMinutes(5)

    val IMAGE_UPLOAD: Duration = Duration.ofMinutes(15)
    val IMAGE_CLEANUP: Duration = Duration.ofHours(1)

    val UNVERIFIED_ACCOUNT: Duration = Duration.ofDays(7)
}
