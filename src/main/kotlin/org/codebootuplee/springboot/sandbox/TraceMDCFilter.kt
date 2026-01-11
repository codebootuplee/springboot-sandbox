package org.codebootuplee.springboot.sandbox

import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import java.util.UUID

@Component
class TraceMDCFilter : OncePerRequestFilter() {

    private val log = LoggerFactory.getLogger(TraceMDCFilter::class.java)

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        try {
            val traceParent = request.getHeader("traceparent")
            val traceId = traceParent?.split("-")?.getOrNull(1) ?: UUID.randomUUID().toString()

            MDC.put("traceId", traceId)
            MDC.put("entry_point_type", "HTTP")
            MDC.put("signature", "[${request.method}] ${request.requestURI}")

            filterChain.doFilter(request, response)
        } finally {
            MDC.clear()
        }
    }
}
