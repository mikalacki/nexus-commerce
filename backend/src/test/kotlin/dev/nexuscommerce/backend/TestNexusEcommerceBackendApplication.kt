package dev.nexuscommerce.backend

import org.springframework.boot.fromApplication
import org.springframework.boot.with


fun main(args: Array<String>) {
	fromApplication<NexusEcommerceBackendApplication>().with(TestcontainersConfiguration::class).run(*args)
}
