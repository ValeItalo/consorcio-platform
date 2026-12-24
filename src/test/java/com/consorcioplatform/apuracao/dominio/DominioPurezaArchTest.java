package com.consorcioplatform.apuracao.dominio;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

class DominioPurezaArchTest {

    @Test
    void dominioNaoDeveDependerDeFrameworksOuIO() {
        // Given
        JavaClasses classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.consorcioplatform.apuracao.dominio");

        // When / Then
        noClasses()
                .that().resideInAPackage("com.consorcioplatform.apuracao.dominio..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "org.springframework..",
                        "jakarta..",
                        "com.fasterxml.jackson..",
                        "java.io..",
                        "java.nio..",
                        "java.net..",
                        "java.sql..",
                        "java.time.."
                )
                .check(classes);
    }
}
