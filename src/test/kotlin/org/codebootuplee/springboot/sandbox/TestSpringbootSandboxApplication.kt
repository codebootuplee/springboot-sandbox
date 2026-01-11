package org.codebootuplee.springboot.sandbox

import org.springframework.boot.fromApplication
import org.springframework.boot.with


fun main(args: Array<String>) {
	fromApplication<SpringbootSandboxApplication>().with(TestcontainersConfiguration::class).run(*args)
}
