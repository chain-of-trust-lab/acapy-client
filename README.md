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
    exclusiveContent {
        forRepositories(
            *listOf("acapy-client").map { name ->
                maven("https://maven.pkg.github.com/chain-of-trust-lab/$name") {
                    credentials {
                        username = providers.gradleProperty("gpr.user").orNull ?: System.getenv("GITHUB_ACTOR")
                        password = providers.gradleProperty("gpr.token").orNull ?: System.getenv("GITHUB_TOKEN")
                    }
                }
            }.toTypedArray()
        )
        filter {
            includeGroup("com.github.chain-of-trust-lab")
        }
    }
}

dependencies {
    implementation("com.github.chain-of-trust-lab:acapy-client:<version>")
    testImplementation(testFixtures("com.github.chain-of-trust-lab:acapy-client:<version>"))
}
```

Pin an exact version and lock it with Gradle's dependency locking. `exclusiveContent` keeps Gradle from asking Maven
Central for the package, which can fail with a 429.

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

## Admin API

`AgentAdmin` has one group per path prefix and one method per endpoint. A method is named after the rest of its path.
When the path has no name of its own, the method is named after the HTTP method, or after the filter it applies. No
other code writes a path.

| Group | Method | Endpoint |
|---|---|---|
| `server()` | `status()` | `GET /status` |
| | `statusConfig()` | `GET /status/config` |
| `wallet()` | `didPublic()` | `GET /wallet/did/public` |
| `ledger()` | `didVerkey(did)` | `GET /ledger/did-verkey` |
| `schemas()` | `post(name, version, attributes)` | `POST /schemas` |
| | `created(issuerDid, name, version)` | `GET /schemas/created` |
| | `get(schemaId)` | `GET /schemas/{id}` |
| `credentialDefinitions()` | `post(schemaId, tag, supportRevocation)` | `POST /credential-definitions` |
| | `created(schemaId, issuerDid)` | `GET /credential-definitions/created` |
| | `get(credDefId)` | `GET /credential-definitions/{id}` |
| `connections()` | `get()`, `withTheirPublicDid(did)`, `withAlias(alias)` | `GET /connections` |
| | `delete(connectionId)` | `DELETE /connections/{id}` |
| `didExchange()` | `createRequest(theirPublicDid, alias)` | `POST /didexchange/create-request` |
| `issueCredential()` | `sendOffer(offer)` | `POST /issue-credential-2.0/send-offer` |
| | `records(connectionId, role, threadId)` | `GET /issue-credential-2.0/records` |
| | `record(credExId)` | `GET /issue-credential-2.0/records/{id}` |
| | `sendRequest(credExId)` | `POST /issue-credential-2.0/records/{id}/send-request` |
| | `store(credExId)` | `POST /issue-credential-2.0/records/{id}/store` |
| `presentProof()` | `sendRequest(request)` | `POST /present-proof-2.0/send-request` |
| | `records(role, connectionId, state)` | `GET /present-proof-2.0/records` |
| | `record(presExId)` | `GET /present-proof-2.0/records/{id}` |
| | `sendPresentation(presExId, presentation)` | `POST /present-proof-2.0/records/{id}/send-presentation` |
| | `verifyPresentation(presExId)` | `POST /present-proof-2.0/records/{id}/verify-presentation` |
| | `delete(presExId)` | `DELETE /present-proof-2.0/records/{id}` |
| `credentials()` | `get(wql)` | `GET /credentials` |
| | `w3c(subjectIds)` | `POST /credentials/w3c` |

The agents use the wallet type `askar`, so `schemas()` and `credentialDefinitions()` call the legacy endpoints, not
`/anoncreds/*`. A null parameter of a query is left out of the query.

## Build and release

```shell
./gradlew test
```

A tag `vX.Y.Z` runs the release workflow. It runs the tests, publishes `com.github.chain-of-trust-lab:acapy-client:X.Y.Z`
with its sources and test fixtures to GitHub Packages, and creates the GitHub release.
