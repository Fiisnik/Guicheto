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

// allowEmptyShould(true) : aucun module n'existe encore. À retirer de chaque règle dès qu'elle a une classe à vérifier.
@AnalyzeClasses(packagesOf = GuichetoApplication.class, importOptions = DoNotIncludeTests.class)
class ReglesCouchesTest {

    private static final String RACINE = "io.github.fiisnik.guicheto.";
    // Lombok marque son code avec @lombok.Generated.
    private static final String LOMBOK = "lombok";
    private static final String PARTAGE = RACINE + "partage..";
    private static final String API_D_UN_MODULE = RACINE + "*";
    private static final String DOMAINE = RACINE + "*.domain..";
    private static final String APPLICATION = RACINE + "*.application..";
    private static final String PORTS = RACINE + "*.application.port..";
    private static final String INFRASTRUCTURE = RACINE + "*.infrastructure..";

    @ArchTest
    static final ArchRule le_domaine_est_du_java_pur = classes()
            .that()
            .resideInAPackage(DOMAINE)
            .should()
            .onlyDependOnClassesThat(resideInAnyPackage("java..", LOMBOK, PARTAGE, DOMAINE))
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule l_application_ne_connait_que_service_et_transactional = classes()
            .that()
            .resideInAPackage(APPLICATION)
            .should()
            .onlyDependOnClassesThat(
                    resideInAnyPackage("java..", "org.slf4j..", LOMBOK, PARTAGE, API_D_UN_MODULE, DOMAINE, APPLICATION)
                            .or(type(Service.class))
                            .or(type(Transactional.class))
                            // Valeurs par défaut de @Transactional, présentes dans chaque classe annotée.
                            .or(type(Isolation.class))
                            .or(type(Propagation.class)))
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule un_cas_d_usage_a_une_methode_executer = classes()
            .that()
            .resideInAPackage(APPLICATION)
            .and()
            .areAnnotatedWith(Service.class)
            .should(have(uneMethodeExecuter()))
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule une_interface_de_l_application_est_un_port = classes()
            .that()
            .resideInAPackage(APPLICATION)
            .and()
            .areInterfaces()
            .should()
            .resideInAPackage(PORTS)
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule les_entites_jpa_sont_dans_l_infrastructure = classes()
            .that()
            .areAnnotatedWith(Entity.class)
            .or()
            .areAnnotatedWith(Embeddable.class)
            .should()
            .resideInAPackage(INFRASTRUCTURE)
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule une_entite_ne_sort_pas_de_l_infrastructure = noClasses()
            .that()
            .resideOutsideOfPackage(INFRASTRUCTURE)
            .should()
            .dependOnClassesThat()
            .areAnnotatedWith(Entity.class);

    @ArchTest
    static final ArchRule un_depot_n_a_pas_de_lecture_sans_commerce = noClasses()
            .should()
            .beAssignableTo(CrudRepository.class)
            .orShould()
            .beAssignableTo(PagingAndSortingRepository.class);

    private static DescribedPredicate<JavaClass> uneMethodeExecuter() {
        return DescribedPredicate.describe(
                "une méthode publique executer",
                classe -> classe.getMethods().stream()
                        .anyMatch(methode -> methode.getName().equals("executer")
                                && methode.getModifiers().contains(JavaModifier.PUBLIC)));
    }
}
