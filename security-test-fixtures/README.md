# SCA test fixtures

These fixtures are for exercising SCA/SBOM tooling only. They are not evidence that the application or its runtime is affected.

`user-supplied-spring-jdk-findings.cdx.json` contains the Spring Framework and JDK CVEs supplied for testing. Their CVE-to-version applicability and severities have not been independently verified. Do not use this synthetic BOM as a real vulnerability assessment.

The legacy Spring artifacts are declared in the isolated `spring41ScaTestFixtures` Gradle configuration. The other vulnerable library examples are in `scaTestFixtures`. Neither configuration is used by application or test runtime classpaths. The JDK entry exists only in the synthetic CycloneDX BOM; the project JDK and Docker image are unchanged.

Inspect the isolated dependency inventories with:

```powershell
.\gradlew.bat dependencies --configuration spring41ScaTestFixtures
.\gradlew.bat dependencies --configuration scaTestFixtures
```

Inspect the CycloneDX JSON files directly with the SCA tool under test. Never add either fixture configuration to `implementation`, `runtimeOnly`, the Docker image, or production assembly.
