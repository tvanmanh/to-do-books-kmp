import org.gradle.api.tasks.testing.Test
import org.gradle.api.tasks.testing.TestDescriptor
import org.gradle.api.tasks.testing.TestListener
import org.gradle.api.tasks.testing.TestResult

data class TestClassSummary(
    var total: Int = 0,
    var passed: Int = 0,
    var failed: Int = 0,
    var skipped: Int = 0,
)

subprojects {
    tasks.withType<Test>().configureEach {
        val classSummaries = linkedMapOf<String, TestClassSummary>()

        addTestListener(
            object : TestListener {
                override fun beforeSuite(suite: TestDescriptor) {
                    if (suite.parent == null) {
                        logger.lifecycle("")
                        logger.lifecycle("Running tests for ${project.path}:$name")
                    }
                }

                override fun afterTest(descriptor: TestDescriptor, result: TestResult) {
                    val className = descriptor.className?.substringAfterLast('.') ?: "UnknownTestClass"
                    val summary = classSummaries.getOrPut(className) { TestClassSummary() }
                    summary.total += 1
                    when (result.resultType) {
                        TestResult.ResultType.SUCCESS -> summary.passed += 1
                        TestResult.ResultType.FAILURE -> summary.failed += 1
                        TestResult.ResultType.SKIPPED -> summary.skipped += 1
                        else -> Unit
                    }

                    val status = when (result.resultType) {
                        TestResult.ResultType.SUCCESS -> "PASSED"
                        TestResult.ResultType.FAILURE -> "FAILED"
                        TestResult.ResultType.SKIPPED -> "SKIPPED"
                        else -> "UNKNOWN"
                    }
                    logger.lifecycle(" - [$status] $className.${descriptor.name}")
                    val message = result.exception?.message
                    if (!message.isNullOrBlank()) {
                        logger.lifecycle("   message: $message")
                    }
                }

                override fun afterSuite(suite: TestDescriptor, result: TestResult) {
                    if (suite.parent != null) return

                    logger.lifecycle("")
                    classSummaries.forEach { (className, summary) ->
                        val status = when {
                            summary.failed > 0 -> "FAILED"
                            summary.skipped > 0 && summary.passed == 0 -> "SKIPPED"
                            else -> "PASSED"
                        }
                        logger.lifecycle(
                            " $className: ${summary.total} test(s), status: $status " +
                                "(passed: ${summary.passed}, failed: ${summary.failed}, skipped: ${summary.skipped})",
                        )
                    }
                    logger.lifecycle(
                        " Test summary: ${result.testCount} test(s), " +
                            "passed: ${result.successfulTestCount}, " +
                            "failed: ${result.failedTestCount}, " +
                            "skipped: ${result.skippedTestCount}",
                    )
                }

                override fun beforeTest(descriptor: TestDescriptor) = Unit
            },
        )
    }
}
