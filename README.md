<a href="https://opensource.newrelic.com/oss-category/#community-project"><picture><source media="(prefers-color-scheme: dark)" srcset="https://github.com/newrelic/opensource-website/raw/main/src/images/categories/dark/Community_Project.png"><source media="(prefers-color-scheme: light)" srcset="https://github.com/newrelic/opensource-website/raw/main/src/images/categories/Community_Project.png"><img alt="New Relic Open Source community project banner." src="https://github.com/newrelic/opensource-website/raw/main/src/images/categories/Community_Project.png"></picture></a>


![GitHub forks](https://img.shields.io/github/forks/newrelic-experimental/newrelic-java-ktor?style=social)
![GitHub stars](https://img.shields.io/github/stars/newrelic-experimental/newrelic-java-ktor?style=social)
![GitHub watchers](https://img.shields.io/github/watchers/newrelic-experimental/newrelic-java-ktor?style=social)

![GitHub all releases](https://img.shields.io/github/downloads/newrelic-experimental/newrelic-java-ktor/total)
![GitHub release (latest by date)](https://img.shields.io/github/v/release/newrelic-experimental/newrelic-java-ktor)
![GitHub last commit](https://img.shields.io/github/last-commit/newrelic-experimental/newrelic-java-ktor)
![GitHub Release Date](https://img.shields.io/github/release-date/newrelic-experimental/newrelic-java-ktor)


![GitHub issues](https://img.shields.io/github/issues/newrelic-experimental/newrelic-java-ktor)
![GitHub issues closed](https://img.shields.io/github/issues-closed/newrelic-experimental/newrelic-java-ktor)
![GitHub pull requests](https://img.shields.io/github/issues-pr/newrelic-experimental/newrelic-java-ktor)
![GitHub pull requests closed](https://img.shields.io/github/issues-pr-closed/newrelic-experimental/newrelic-java-ktor)


# New Relic Java Instrumentation for Ktor

Provides instrumentation of both the client and server sides of Ktor.  This includes support for distributed tracing between the client and the server.

## Ktor 3 and Java Agent 9.5.0 or later

Java Agent 9.5.0 and later have built-in instrumentation for Ktor 3 (HTTP client, server, and utils).

| Ktor version | Java Agent version | What to use |
|---|---|---|
| Ktor 1.x or 2.x | any | This extension |
| Ktor 3.x | earlier than 9.5.0 | This extension |
| Ktor 3.x | 9.5.0 or later | Built-in agent support. **Do not install this extension.** |

If you use Ktor 3 with Java Agent 9.5.0 or later, remove all jars from this project from the `extensions` directory. The agent does not detect that both are loaded. If both are installed, Ktor classes are instrumented twice, and each HTTP client call is reported twice.

Notes on the built-in support:
- The built-in Netty server module needs Ktor 3.4.3 or later. On older Ktor 3 versions it does not apply.
- The built-in client, server core, and utils modules support Ktor 3.0.0 and later.

Starting with v2.2.3, the `ktor-utils-2.0` jar from this project does not apply to Ktor 3.


## Installation

It is recommended to use version 8.25.1 or later of the Java Agent as those versions contain instrumentation for Kotlin Coroutines.  If you use an earlier version of the Java Agent then use the last set of instrumentation in the archived repo for Kotlin Coroutines (https://github.com/newrelic/newrelic-java-kotlin-coroutines/releases/tag/v1.0.8).   
  
Additionally it is recommended to use version 8.20.0 or later of the New Relic Java Agent in order to avoid problems with the retransformation of Kotlin classes.  This requires you to include a system property in the startup arguments of your application.  Include -Dnewrelic.config.class_transformer.clear_return_stacks=true   
See 8.20.0 Release Notes for more details (https://docs.newrelic.com/docs/release-notes/agent-release-notes/java-release-notes/java-agent-8200/)   
   
To use this instrumentation:   
1. Download the latest release.    
2. In the New Relic Java Agent directory (directory containing newrelic.jar), create a directory named extensions if it does not already exist.   
3. Copy the jars into the extensions directory. Only copy the jars that match your Ktor version (see the table above).  
4. Add System Property described above to the startup arguments.
5. Restart the application.   

## Getting Started

After deployment, you should get route names for your web transactions instead of the generic name provided by the agent.  
You should also see deeper visibility into what is happening in your application via the enhanced transaction traces/distributed traces provided by this instrumentation.    
   
### Recommended Kotlin Coroutine Configuration   
Ktor initiates a long running lazy Coroutine that will dominate the transaction times for your application unless it is ignored.  Please use this version or later (https://github.com/newrelic/newrelic-java-kotlin-coroutines/releases/tag/v1.0.4) to enable this feature and  add io.ktor.server.netty.cio.RequestBodyHandler to the scopes elemeent in the Coroutines stanza in newrelic.yml as shown here: https://github.com/newrelic/newrelic-java-kotlin-coroutines?tab=readme-ov-file#configuring-scopes-to-ignore    
The Kotlin Coroutines instrumentation also traces suspend functions, so it is recommended that you ignore internal Ktor suspend functions. Add this to the `common` section of newrelic.yml:

```yaml
  coroutines:
    suspends:
      ignoreRegex: '.*io\.ktor\..*'
```

   
## What's new in v2.2.3

These fixes are for short-lived jobs and for apps that use the Ktor HTTP client (CIO engine).

Tested with Java Agent 9.2.0, 9.5.0 and 9.6.0, and Ktor 2.2.2, 2.3.13, 3.3.3 and 3.6.3.

- **Transactions now finish when a request times out or a client is not used.** Before, `ktor-utils-2.0` took an async token when an `HttpClient` was built. It released the token only when a response was processed. If the request timed out, was cancelled, or the client was never used, the token stayed open. The transaction then waited for `token_timeout` (180 seconds by default). In short-lived jobs the JVM exited first, so the transaction and its logs were never sent. The token is no longer taken.
- **Ktor 2 client requests no longer repeat forever.** In `ktor-client-core-2.0`, a request could be sent again and again and never return. The instrumentation changed a coroutine object that Kotlin uses to resume the call, so the call started over each time. The same code is fixed in `ktor-client-core-3.0`.
- **CIO client calls stay in one transaction.** Before, the CIO client split into many separate transactions (for example `Coroutine/Kotlin/Coroutine/call-context` or `cio-to-nio-writer`). The client instrumentation added a tracer that blocked async tokens, so these coroutines could not link to the calling transaction. That tracer is removed. The external call is still reported as `Ktor-HttpStatement`. On Java Agent versions older than 9.5.0, a few short CIO coroutines (for example `cio-to-nio-writer` or `socket-close`) may still show as separate transactions. This comes from the agent's Kotlin Coroutines instrumentation in those versions. It is fixed in Java Agent 9.5.0 and later.
- **`ktor-utils-2.0` does not apply to Ktor 3.** See the table above.

What you may see change after the upgrade:
- **More spans for HTTP client calls.** Work that the client does (Ktor plugins, CIO coroutines such as `call-context` or `request-timeout`) now shows inside the calling transaction, not hidden or in separate transactions. To reduce spans, ignore Ktor's internal suspend functions (see Recommended Kotlin Coroutine Configuration).
- **Fewer server spans.** The `.../execute` spans for Ktor pipelines (for example `ApplicationCallPipeline/execute` or `EnginePipeline/execute`) are gone. Transaction names, routes, and response times do not change.

These changes follow the built-in Ktor 3 instrumentation in the Java Agent.

## Support

New Relic has open-sourced this project. Issues and contributions should be reported to the project here on GitHub.

## Contributing

We encourage your contributions to improve New Relic Java Instrumentation for Ktor! Keep in mind when you submit your pull request, you'll need to sign the CLA via the click-through using CLA-Assistant. You only have to sign the CLA one time per project. If you have any questions, or to execute our corporate CLA, required if your contribution is on behalf of a company, please drop us an email at opensource@newrelic.com.

**A note about vulnerabilities**

As noted in our [security policy](../../security/policy), New Relic is committed to the privacy and security of our customers and their data. We believe that providing coordinated disclosure by security researchers and engaging with the security community are important means to achieve our security goals.

If you believe you have found a security vulnerability in this project or any of New Relic's products or websites, we welcome and greatly appreciate you reporting it to New Relic through [HackerOne](https://hackerone.com/newrelic).

## License

New Relic Java Instrumentation for Ktor is licensed under the [Apache 2.0](http://apache.org/licenses/LICENSE-2.0.txt) License.

