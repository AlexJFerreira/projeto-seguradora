package br.com.alex.project.arch;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

@DisplayName("Clean Architecture Rules")
class CleanArchitectureTest {

    static final String BASE_PACKAGE = "br.com.alex.project";

    static final String DOMAIN_LAYER      = "Domain";
    static final String USECASE_LAYER     = "UseCase";
    static final String INFRA_LAYER       = "Infrastructure";

    static final String DOMAIN_PKG        = BASE_PACKAGE + ".core.domain..";
    static final String USECASE_PKG       = BASE_PACKAGE + ".core.usecase..";
    static final String INFRA_PKG         = BASE_PACKAGE + ".infrastructure..";

    static JavaClasses classes;

    @BeforeAll
    static void load() {
        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(BASE_PACKAGE);
    }

    // -------------------------------------------------------------------------
    // Dependency Rule (The Dependency Rule of Clean Architecture)
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Dependency Rule")
    class DependencyRuleTest {

        @Test
        @DisplayName("Domain must not depend on UseCase or Infrastructure")
        void domainMustNotDependOnUseCaseOrInfrastructure() {
            ArchRule rule = noClasses()
                    .that().resideInAPackage(DOMAIN_PKG)
                    .should().dependOnClassesThat().resideInAnyPackage(USECASE_PKG, INFRA_PKG);

            rule.check(classes);
        }

        @Test
        @DisplayName("UseCase must not depend on Infrastructure")
        void useCaseMustNotDependOnInfrastructure() {
            ArchRule rule = noClasses()
                    .that().resideInAPackage(USECASE_PKG)
                    .should().dependOnClassesThat().resideInAPackage(INFRA_PKG);

            rule.check(classes);
        }

        @Test
        @DisplayName("Layered architecture dependency directions are respected")
        void layeredArchitectureDependencies() {
            ArchRule rule = layeredArchitecture()
                    .consideringOnlyDependenciesInLayers()
                    .layer(DOMAIN_LAYER).definedBy(DOMAIN_PKG)
                    .layer(USECASE_LAYER).definedBy(USECASE_PKG)
                    .layer(INFRA_LAYER).definedBy(INFRA_PKG)
                    .whereLayer(DOMAIN_LAYER).mayNotAccessAnyLayer()
                    .whereLayer(USECASE_LAYER).mayOnlyAccessLayers(DOMAIN_LAYER)
                    .whereLayer(INFRA_LAYER).mayOnlyAccessLayers(DOMAIN_LAYER, USECASE_LAYER);

            rule.check(classes);
        }
    }

    // -------------------------------------------------------------------------
    // Domain Layer Rules
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Domain Layer")
    class DomainLayerTest {

        @Test
        @DisplayName("Domain classes must not be annotated with Spring stereotypes")
        void domainMustNotHaveSpringStereotypes() {
            ArchRule rule = noClasses()
                    .that().resideInAPackage(DOMAIN_PKG)
                    .should().beAnnotatedWith(Service.class)
                    .orShould().beAnnotatedWith(Component.class)
                    .orShould().beAnnotatedWith(Repository.class)
                    .orShould().beAnnotatedWith(RestController.class);

            rule.check(classes);
        }

        @Test
        @DisplayName("Domain classes must not use Spring Data annotations")
        void domainMustNotUseSpringDataAnnotations() {
            ArchRule rule = noClasses()
                    .that().resideInAPackage(DOMAIN_PKG)
                    .should().dependOnClassesThat().resideInAPackage("org.springframework.data..");

            rule.check(classes);
        }

        @Test
        @DisplayName("Domain classes must not use Jakarta Persistence annotations")
        void domainMustNotUseJakartaPersistence() {
            ArchRule rule = noClasses()
                    .that().resideInAPackage(DOMAIN_PKG)
                    .should().dependOnClassesThat().resideInAPackage("jakarta.persistence..");

            rule.check(classes);
        }
    }

    // -------------------------------------------------------------------------
    // UseCase Layer Rules
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("UseCase Layer")
    class UseCaseLayerTest {

        @Test
        @DisplayName("UseCase interfaces must reside in core.usecase (root) and have UseCase suffix")
        void useCaseInterfacesMustHaveCorrectNameAndLocation() {
            ArchRule rule = classes()
                    .that().resideInAPackage(BASE_PACKAGE + ".core.usecase.interactor")
                    .and().areInterfaces()
                    .should().haveSimpleNameEndingWith("UseCase");

            rule.check(classes);
        }

        @Test
        @DisplayName("Gateway interfaces must reside in core.usecase.gateway and have Gateway suffix")
        void gatewayInterfacesMustHaveCorrectNameAndLocation() {
            ArchRule rule = classes()
                    .that().resideInAPackage(BASE_PACKAGE + ".core.usecase.gateway")
                    .should().beInterfaces()
                    .andShould().haveSimpleNameEndingWith("Gateway");

            rule.check(classes);
        }

        @Test
        @DisplayName("Interactors must reside in core.usecase.interactor and have Interactor suffix")
        void interactorsMustHaveCorrectNameAndLocation() {
            ArchRule rule = classes()
                    .that().resideInAPackage(BASE_PACKAGE + ".core.usecase.interactor")
                    .and().areNotInterfaces()
                    .should().haveSimpleNameEndingWith("Interactor");

            rule.check(classes);
        }

        @Test
        @DisplayName("Interactors must implement a UseCase interface")
        void interactorsMustImplementUseCaseInterface() {
            ArchRule rule = classes()
                    .that().resideInAPackage(BASE_PACKAGE + ".core.usecase.interactor")
                    .and().areNotInterfaces()
                    .should().implement(
                            com.tngtech.archunit.base.DescribedPredicate.describe(
                                    "a UseCase interface from core.usecase.interactor",
                                    javaClass -> javaClass.getPackageName().equals(BASE_PACKAGE + ".core.usecase.interactor")
                            )
                    );

            rule.check(classes);
        }

        @Test
        @DisplayName("UseCase layer must not use Feign, JMS or MongoDB directly")
        void useCaseMustNotUseInfrastructureFrameworks() {
            ArchRule rule = noClasses()
                    .that().resideInAPackage(USECASE_PKG)
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "feign..",
                            "org.springframework.jms..",
                            "org.springframework.data.mongodb..",
                            "org.springframework.data.mongodb.."
                    );

            rule.check(classes);
        }
    }

    // -------------------------------------------------------------------------
    // Infrastructure Layer Rules
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Infrastructure Layer")
    class InfrastructureLayerTest {

        @Test
        @DisplayName("Persistence gateways must implement a Gateway interface")
        void persistenceGatewaysMustImplementGateway() {
            ArchRule rule = classes()
                    .that().resideInAPackage(BASE_PACKAGE + ".infrastructure.persistence")
                    .and().haveSimpleNameEndingWith("PersistenceGateway")
                    .should().implement(
                            com.tngtech.archunit.base.DescribedPredicate.describe(
                                    "a Gateway interface from core.usecase.gateway",
                                    javaClass -> javaClass.getPackageName().equals(BASE_PACKAGE + ".core.usecase.gateway")
                            )
                    );

            rule.check(classes);
        }

        @Test
        @DisplayName("HTTP gateway implementations must implement a Gateway interface")
        void httpGatewaysMustImplementGateway() {
            ArchRule rule = classes()
                    .that().resideInAPackage(BASE_PACKAGE + ".infrastructure.client")
                    .and().haveSimpleNameEndingWith("HttpGateway")
                    .should().implement(
                            com.tngtech.archunit.base.DescribedPredicate.describe(
                                    "a Gateway interface from core.usecase.gateway",
                                    javaClass -> javaClass.getPackageName().equals(BASE_PACKAGE + ".core.usecase.gateway")
                            )
                    );

            rule.check(classes);
        }

        @Test
        @DisplayName("Controllers must reside in infrastructure.web and be annotated with @RestController")
        void controllersMustBeInWebAndAnnotated() {
            ArchRule rule = classes()
                    .that().haveSimpleNameEndingWith("Controller")
                    .should().resideInAPackage(BASE_PACKAGE + ".infrastructure.web")
                    .andShould().beAnnotatedWith(RestController.class);

            rule.check(classes);
        }

        @Test
        @DisplayName("Messaging gateway must implement InsuranceQuoteEventGateway")
        void messagingGatewayMustImplementGateway() {
            ArchRule rule = classes()
                    .that().resideInAPackage(BASE_PACKAGE + ".infrastructure.messaging")
                    .and().haveSimpleNameEndingWith("MessagingGateway")
                    .should().implement(
                            com.tngtech.archunit.base.DescribedPredicate.describe(
                                    "a Gateway interface from core.usecase.gateway",
                                    javaClass -> javaClass.getPackageName().equals(BASE_PACKAGE + ".core.usecase.gateway")
                            )
                    );

            rule.check(classes);
        }

        @Test
        @DisplayName("Infrastructure classes must not reside in core packages")
        void infrastructureMustNotResideInCore() {
            ArchRule rule = noClasses()
                    .that().areAnnotatedWith(Component.class)
                    .or().areAnnotatedWith(Repository.class)
                    .or().areAnnotatedWith(RestController.class)
                    .should().resideInAPackage(BASE_PACKAGE + ".core..");

            rule.check(classes);
        }
    }
}
