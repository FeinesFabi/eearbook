package dev.earbook.app

import kotlin.test.Test
import kotlin.test.assertEquals
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
class EarbookApplicationTests {
    @Test
    fun contextLoads() {
        assertEquals("json", JobProperties().persistenceMode)
    }
}
