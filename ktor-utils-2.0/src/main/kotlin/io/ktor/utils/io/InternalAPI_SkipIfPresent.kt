package io.ktor.utils.io

import com.newrelic.api.agent.weaver.SkipIfPresent

/**
 * io.ktor.utils.io.InternalAPI only exists in Ktor 3.x.
 * Ktor 3.x is covered by the built-in agent instrumentation (agent 9.5.0+),
 * so this module must not apply there.
 */
@SkipIfPresent(originalName = "io.ktor.utils.io.InternalAPI")
class InternalAPI_SkipIfPresent {

}
