package com.business_card_manager.backend

import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import

@Disabled("Requires a running Docker daemon and Testcontainers support in the execution environment")
@Import(TestcontainersConfiguration::class)
@SpringBootTest
class BackendApplicationTests {

	@Test
	fun contextLoads() {
	}

}
