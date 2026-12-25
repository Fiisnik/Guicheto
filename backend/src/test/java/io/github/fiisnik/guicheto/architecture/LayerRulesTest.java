package io.github.fiisnik.guicheto.architecture;

import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.type;
import static com.tngtech.archunit.lang.conditions.ArchConditions.have;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import io.github.fiisnik.guicheto.GuichetoApplication;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

// allowEmptyShould(true): no module exists yet. Remove it from each rule as soon as it has a class to check.
@AnalyzeClasses(packagesOf = GuichetoApplication.class, importOptions = DoNotIncludeTests.class)
class LayerRulesTest {

    private static final String ROOT = "io.github.fiisnik.guicheto.";
    // Lombok marks its code with @lombok.Generated.
    private static final String LOMBOK = "lombok";
    private static final String SHARED = ROOT + "shared..";
    private static final String MODULE_API = ROOT + "*";
    private static final String DOMAIN = ROOT + "*.domain..";
    private static final String APPLICATION = ROOT + "*.application..";
    private static final String PORTS = ROOT + "*.application.port..";
    private static final String INFRASTRUCTURE = ROOT + "*.infrastructure..";

    @ArchTest
    static final ArchRule the_domain_is_plain_java = classes()
            .that()
            .resideInAPackage(DOMAIN)
            .should()
            .onlyDependOnClassesThat(resideInAnyPackage("java..", LOMBOK, SHARED, DOMAIN))
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule the_application_layer_only_knows_service_and_transactional = classes()
            .that()
            .resideInAPackage(APPLICATION)
            .should()
            .onlyDependOnClassesThat(
                    resideInAnyPackage("java..", "org.slf4j..", LOMBOK, SHARED, MODULE_API, DOMAIN, APPLICATION)
                            .or(type(Service.class))
                            .or(type(Transactional.class))
                            // Default values of @Transactional, present in every annotated class.
                            .or(type(Isolation.class))
                            .or(type(Propagation.class)))
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule a_use_case_has_an_execute_method = classes()
            .that()
            .resideInAPackage(APPLICATION)
            .and()
            .areAnnotatedWith(Service.class)
            .should(have(anExecuteMethod()))
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule an_application_interface_is_a_port = classes()
            .that()
            .resideInAPackage(APPLICATION)
            .and()
            .areInterfaces()
            .should()
            .resideInAPackage(PORTS)
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule jpa_entities_live_in_the_infrastructure = classes()
            .that()
            .areAnnotatedWith(Entity.class)
            .or()
            .areAnnotatedWith(Embeddable.class)
            .should()
            .resideInAPackage(INFRASTRUCTURE)
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule an_entity_never_leaves_the_infrastructure = noClasses()
            .that()
            .resideOutsideOfPackage(INFRASTRUCTURE)
            .should()
            .dependOnClassesThat()
            .areAnnotatedWith(Entity.class);

    @ArchTest
    static final ArchRule a_repository_cannot_read_without_a_shop = noClasses()
            .should()
            .beAssignableTo(CrudRepository.class)
            .orShould()
            .beAssignableTo(PagingAndSortingRepository.class);

    private static DescribedPredicate<JavaClass> anExecuteMethod() {
        return DescribedPredicate.describe(
                "a public execute method",
                type -> type.getMethods().stream()
                        .anyMatch(method -> method.getName().equals("execute")
                                && method.getModifiers().contains(JavaModifier.PUBLIC)));
    }
}
