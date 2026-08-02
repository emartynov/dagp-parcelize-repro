# Reproducer for dependency-analysis-gradle-plugin #1621

Minimal reproducer for [autonomousapps/dependency-analysis-gradle-plugin#1621](https://github.com/autonomousapps/dependency-analysis-gradle-plugin/issues/1621).

The plugin advises declaring `kotlin-parcelize-runtime` as `implementation` even though the
`org.jetbrains.kotlin.plugin.parcelize` Gradle plugin is applied, which adds that dependency
to the classpath itself (see [`ParcelizeSubplugin`](https://github.com/JetBrains/kotlin/blob/master/libraries/tools/kotlin-gradle-plugin/src/common/kotlin/org/jetbrains/kotlin/gradle/targets/android/internal/ParcelizeSubplugin.kt)).

Note: the original issue mentioned a third-party dependency with a transitive
`kotlin-parcelize-runtime`, but that is not required — applying the parcelize plugin and using
`@Parcelize` is enough.

## Versions

| Tool | Version |
|---|---|
| Gradle | 9.2.1 |
| AGP | 8.13.1 |
| Kotlin | 2.2.21 |
| dependency-analysis-gradle-plugin | 3.5.1 |
| JDK | 17+ |

## Setup

The project is a single Android library module `:lib` with:

- `org.jetbrains.kotlin.plugin.parcelize` applied
- one `@Parcelize` data class ([`Language.kt`](lib/src/main/kotlin/com/example/repro/Language.kt))
- no declared dependencies at all

## Reproduce

```
./gradlew buildHealth
```

Actual output (`build/reports/dependency-analysis/build-health-report.txt`):

```
Advice for :lib
These transitive dependencies should be declared directly:
  implementation("org.jetbrains.kotlin:kotlin-parcelize-runtime:2.2.21")
```

Expected: no advice, because the dependency is provided by the parcelize plugin.

`./gradlew :lib:reason --id org.jetbrains.kotlin:kotlin-parcelize-runtime` output:

```
You asked about the dependency 'org.jetbrains.kotlin:kotlin-parcelize-runtime:2.2.21'.
You have been advised to add this dependency to 'implementation'.
------------------------------------------------------------

Shortest path from :lib to org.jetbrains.kotlin:kotlin-parcelize-runtime:2.2.21 for debugCompileClasspath:
:lib
\--- org.jetbrains.kotlin:kotlin-parcelize-runtime:2.2.21

(same for all other classpaths)

Source: debug, main
-------------------
* Imports 1 class: kotlinx.parcelize.Parcelize (implies implementation).
```
