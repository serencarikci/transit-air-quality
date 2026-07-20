package dev.transitairquality.analytics.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "dev.transitairquality.analytics", importOptions = ImportOption.DoNotIncludeTests.class)
class HexagonalArchitectureTest {

    @ArchTest
    static final ArchRule domainMustNotDependOnSpring = noClasses()
            .that().resideInAPackage("..analytics.domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "jakarta.persistence..", "org.apache.kafka..");

    @ArchTest
    static final ArchRule applicationMustNotDependOnAdapters = noClasses()
            .that().resideInAPackage("..analytics.application..")
            .should().dependOnClassesThat().resideInAPackage("..analytics.adapter..");

    @ArchTest
    static final ArchRule domainMustNotDependOnApplicationOrAdapters = noClasses()
            .that().resideInAPackage("..analytics.domain..")
            .should().dependOnClassesThat().resideInAnyPackage("..analytics.application..", "..analytics.adapter..");
}
