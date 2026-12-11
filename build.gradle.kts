import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element
import java.net.URLClassLoader

plugins {
    id("java")
    id("application")
    id("checkstyle")
    jacoco
    id("info.solidsoft.pitest") version "1.19.0"
    id("com.github.spotbugs") version "6.5.13"
}

group = "nu.csse.sqe"
version = "1.0"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.easymock:easymock:5.4.0")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(11)
    }
}

tasks.compileJava {
    options.release = 11
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}


tasks.test {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport)
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)

    reports {
        html.required.set(true)
        xml.required.set(true)
    }
}

application {
    mainClass = "ui.Main"
}

checkstyle {
    toolVersion = "10.21.0"
}

pitest {
    junit5PluginVersion.set("1.2.3")

    targetClasses.set(
        setOf(
            "domain.*",
            "ui.*"
        )
    )

    targetTests.set(
        setOf(
            "domain.*",
            "ui.*"
        )
    )

    excludedClasses.set(
        setOf(
            // View classes and their nested classes
            "ui.BoardView*",
            "ui.GameStatsView*",
            "ui.LanguageSelectView*",
            "ui.MainView*",
            "ui.PromotionDialogView*",
            "ui.WelcomeView*",
            "ui.TimeControlSelector*",

            // Application entry point and session
            "ui.Main",
            "ui.Main\$*",

            // Enum classes
            "domain.TimeControl",
            "domain.ValidationException\$Field",
            "domain.piece.PieceColor",
            "domain.piece.PieceType",
            "domain.state.MoveType",
            "domain.state.MoveResult\$Status",
            "domain.state.Status"
        )
    )

    outputFormats.set(setOf("HTML", "XML"))
    timestampedReports.set(false)
    threads.set(2)
}

spotbugs {
    reportLevel = com.github.spotbugs.snom.Confidence.HIGH
    ignoreFailures = false
}

tasks.withType<com.github.spotbugs.snom.SpotBugsTask>().configureEach {
    reports.create("html") {
        required.set(true)
    }
}

val badgeRuntimeClasspath = sourceSets.main.get().runtimeClasspath

val additionalViewClasses = setOf(
    "ui/TimeControlSelector"
)

val complexityBadge by tasks.registering {
    group = "verification"
    description = "Generates a missed complexity badge for the course project"

    dependsOn(tasks.jacocoTestReport)

    val reportFile = layout.buildDirectory.file(
        "reports/jacoco/test/jacocoTestReport.xml"
    )
    val outFile = layout.buildDirectory.file(
        "badges/complexity.json"
    )

    inputs.file(reportFile)
    inputs.files(badgeRuntimeClasspath)
    inputs.property("additionalViewClasses", additionalViewClasses.sorted())
    outputs.file(outFile)

    doLast {
        val factory = DocumentBuilderFactory.newInstance().apply {
            isValidating = false
            setFeature(
                "http://apache.org/xml/features/nonvalidating/load-external-dtd",
                false
            )
        }

        val doc = factory.newDocumentBuilder()
            .parse(reportFile.get().asFile)

        var missed = 0
        var covered = 0

        val classes = doc.getElementsByTagName("class")

        val urls = badgeRuntimeClasspath.files
            .map { it.toURI().toURL() }
            .toTypedArray()

        URLClassLoader(
            urls,
            ClassLoader.getPlatformClassLoader()
        ).use { loader ->

            for (i in 0 until classes.length) {
                val cls = classes.item(i) as Element
                val className = cls.getAttribute("name")

                val outerClass = className.substringBefore('$')
                val simpleName = outerClass.substringAfterLast('/')

                // Exclude View classes and Main.
                if (simpleName.endsWith("View") ||
                    outerClass == "ui/Main" ||
                    outerClass in additionalViewClasses
                ) {
                    println("Excluded: $className")
                    continue
                }

                // Automatically identify Enum classes.
                val loadedClass = Class.forName(
                    className.replace('/', '.'),
                    false,
                    loader
                )

                if (loadedClass.isEnum ||
                    loadedClass.superclass?.isEnum == true
                ) {
                    println("Excluded enum: $className")
                    continue
                }

                // Read class-level complexity counters only.
                val children = cls.childNodes

                for (j in 0 until children.length) {
                    val counter = children.item(j) as? Element
                        ?: continue

                    if (counter.tagName == "counter" &&
                        counter.getAttribute("type") == "COMPLEXITY"
                    ) {
                        missed += counter.getAttribute("missed").toInt()
                        covered += counter.getAttribute("covered").toInt()
                    }
                }
            }
        }

        val total = missed + covered

        if (total == 0) {
            throw GradleException(
                "No eligible complexity counters found in JaCoCo report"
            )
        }

        val color = when {
            missed == 0 -> "brightgreen"
            missed * 4 <= total -> "yellow"
            missed * 2 <= total -> "orange"
            else -> "red"
        }

        val json = """{"schemaVersion":1,"label":"Missed complexity","message":"$missed / $total","color":"$color"}"""

        outFile.get().asFile.apply {
            parentFile.mkdirs()
            writeText(json)
        }

        println("Covered complexity: $covered")
        println("Missed complexity: $missed")
        println("Total complexity: $total")
        println("Badge: $json")
    }
}