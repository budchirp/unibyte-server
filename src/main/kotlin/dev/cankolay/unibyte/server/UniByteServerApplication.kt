package dev.cankolay.unibyte.server

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class UniByteServerApplication

fun main(args: Array<String>) {
    runApplication<UniByteServerApplication>(*args)
}
