## Version: [v2.2.3](https://github.com/newrelic/newrelic-java-ktor/releases/tag/v2.2.3) | Created: TBD
### Bug Fixes
- ktor-utils-2.0: no longer takes an async token when an HttpClient is built. A timed-out, cancelled or unused client kept the transaction open until token_timeout, so short-lived jobs lost the transaction and its logs.
- ktor-client-core-2.0 / 3.0: a client request could be sent again and again and never return. The continuation is no longer wrapped when the call resumes.
- ktor-client-core-2.0 / 3.0: CIO client calls no longer split into many separate transactions. Removed the HttpClient leaf tracer that blocked async tokens.
- ktor-client-core-2.0 / 3.0: NRContinuationWrapper.resumeWith uses @Trace(async = true), same as the built-in agent.
- ktor-utils-2.0: does not apply to Ktor 3.
- ktor-server-netty-3.0: verify passes for all current versions.

### Documentation
- README: which jars to use for each Ktor and agent version. Ktor 3 users on Java agent 9.5.0 or later should use the built-in support and remove these jars.

## Version: [v2.1.1](https://github.com/newrelic-experimental/newrelic-java-ktor/releases/tag/v2.1.1) | Created: 2025-11-13
### Bug Fixes
- Erge branch 'transaction_fix' of https://github.com/newrelic-experimental/newrelic-java-ktor into transaction_fix
- Ixed Implementation-Title on 2.0
- Erge pull request #14 from newrelic-experimental/ktor-server-fixes
- Ixes
- Ixes
- Ixes
- Ixes
- Erge pull request #18 from newrelic-experimental/fix-analyze
- Ixed problems related to issue #11
- Ixed problems related to issue #11
- Erge pull request #20 from newrelic-experimental/ktor-fixes
- Pdated README and fixed verify
- Pdated README and fixed verify
- Code cleanup

### Features
- Create CHANGELOG.tpl.md for OpenSourceBot
- Update release.yml for OpenSourceBot
- Added ktor-server-jetty instrumentation
- Added ktor-jetty-jakarta instrumentation

### Build Upgrades
- Hanged build.gradle files

## Version: [v2.1.0](https://github.com/newrelic-experimental/newrelic-java-ktor/releases/tag/v2.1.0) | Created: 2024-11-26


## Installation

To install:

1. Download the latest release jar files.
2. In the New Relic Java directory (the one containing newrelic.jar), create a directory named extensions if it does not already exist.
3. Copy the downloaded jars into the extensions directory.
4. Restart the application.   
