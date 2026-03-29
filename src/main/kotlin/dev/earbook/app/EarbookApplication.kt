package dev.earbook.app

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@SpringBootApplication
@ConfigurationPropertiesScan
class EarbookApplication

fun main(args: Array<String>) {
    runApplication<EarbookApplication>(*args)
}
