package org.codebootuplee.springboot.sandbox

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import tools.jackson.module.kotlin.jacksonObjectMapper
import tools.jackson.module.kotlin.readValue

@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension::class)
@Import(TestcontainersConfiguration::class)
class HelloControllerLoggingTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    private val objectMapper = jacksonObjectMapper()

    @Test
    fun `logs contain required JSON fields`(
        output: CapturedOutput
    ) {
        mockMvc.get("/hello") {
            header(
                "traceparent",
                "00-4bf92b33418b4cb57bb44a1d48c3e80-5b8a54d5885239e5-01"
            )
        }.andExpect {
            status { isOk() }
        }

        val logLines = output.out
            .lineSequence()
            .filter { it.trim().startsWith("{") }
            .toList()

        assertThat(logLines).isNotEmpty

        val logJson = logLines
            .map { objectMapper.readValue<Map<String, Any>>(it) }
            .first { it["message"]?.toString()?.contains("Handling hello request") == true }

        assertThat(logJson["traceId"])
            .isEqualTo("4bf92b33418b4cb57bb44a1d48c3e80")

        assertThat(logJson["spanId"]).isNotNull
        assertThat(logJson["signature"]).isEqualTo("[GET] /hello")
        assertThat(logJson["entry_point_type"]).isEqualTo("HTTP")

        assertThat(logJson["@timestamp"]).isNotNull
        assertThat(logJson["level"]).isEqualTo("INFO")
        assertThat(logJson["logger_name"])
            .isEqualTo("org.codebootuplee.springboot.sandbox.HelloController")

        assertThat(output.out)
            .doesNotContain("Log JSON is missing required fields")
            .doesNotContain("Log message is not valid JSON")
    }
}
