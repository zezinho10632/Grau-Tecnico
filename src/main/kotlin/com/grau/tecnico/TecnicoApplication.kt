package com.grau.tecnico

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

@ConfigurationPropertiesScan
@SpringBootApplication
class TecnicoApplication

fun main(args: Array<String>) {
	runApplication<TecnicoApplication>(*args)
}
