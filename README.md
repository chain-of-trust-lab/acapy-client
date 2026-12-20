# acapy-client

acapy-client is the Java client of the ACA-Py 1.6.2 admin API that the tools of the master thesis "Enhancing Software
Supply Chain Security Through Verifiable Identity Chains and Impersonation Prevention" at TU Berlin share.
[bootstrap](https://github.com/chain-of-trust-lab/bootstrap) and the attestors use it.

It holds only transport: no rule of the chain of trust. Each tool keeps its own steps and its own failures.

## Packages

| Package | Contents |
|---|---|
| `com.github.chainoftrustlab.acapy` | `Did` and `AcaPyFail`, the one exception, with a `kind()` a tool can explain to its user |
| `…acapy.http` | `RestClient`, `Response`, `Query`: a JSON client over `java.net.http` |
| `…acapy.admin` | `AgentAdmin`, with one group per path prefix: `server`, `wallet`, `ledger`, `schemas`, `credentialDefinitions`, `connections`, `didExchange`, `issueCredential`, `presentProof`, `credentials` |
| `…acapy.dto` | The records the admin API answers with: `Connection`, `CredExRecord`, `PresExRecord`, `W3cRecord`, `AnonCredsCredential` |
| `…acapy.support` | `Json` helpers and `Wait`, which polls with a replaceable clock |

The test fixtures, in `…acapy.testing`, are published too:

- `StubAcaPy`: a scripted HTTP server for the agents of a test.
- `VirtualTime`: a clock whose sleep returns at once.
- `Data`: reads the fixtures under `src/test/resources/data`.

## Usage

The package is in GitHub Packages, which needs a token even to read a public package. For a local build, create a
personal access token (classic) with the scope `read:packages` and put it in `~/.gradle/gradle.properties`:

```properties
gpr.user=<GitHub user>
gpr.token=<token>
```

A workflow uses its own `GITHUB_ACTOR` and `GITHUB_TOKEN`, with `permissions: packages: read`.

```kotlin
repositories {
    mavenCentral()
    maven("https://maven.pkg.github.com/chain-of-trust-lab/acapy-client") {
        credentials {
            username = providers.gradleProperty("gpr.user").orNull ?: System.getenv("GITHUB_ACTOR")
            password = providers.gradleProperty("gpr.token").orNull ?: System.getenv("GITHUB_TOKEN")
        }
    }
}

dependencies {
    implementation("com.github.chain-of-trust-lab:acapy-client:<version>")
    testImplementation(testFixtures("com.github.chain-of-trust-lab:acapy-client:<version>"))
}
```

Pin an exact version and lock it with Gradle's dependency locking.

```java
var agent = new AgentAdmin("organization", "agents.example.org", apiKey);   // http://organization.agents.example.org
var did = agent.wallet().didPublic();
var connections = agent.connections().withAlias("repository");
```

`StubAcaPy` serves every host `<name>.test:<port>`, so a project that uses it maps each agent name to `127.0.0.1` in a
hosts file and points the tests at it:

```kotlin
tasks.withType<Test> {
    systemProperty("jdk.net.hosts.file", layout.projectDirectory.file("src/test/resources/hosts").asFile.path)
}
```

## Build and release

```shell
./gradlew test
```

A tag `vX.Y.Z` runs the release workflow. It runs the tests, publishes `com.github.chain-of-trust-lab:acapy-client:X.Y.Z`
with its sources and test fixtures to GitHub Packages, and creates the GitHub release.
