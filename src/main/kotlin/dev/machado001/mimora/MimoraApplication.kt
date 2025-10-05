package dev.machado001.mimora

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class MimoraApplication

fun main(args: Array<String>) {
    runApplication<MimoraApplication>(*args)
}
