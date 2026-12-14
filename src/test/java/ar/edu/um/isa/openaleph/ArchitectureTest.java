package ar.edu.um.isa.openaleph;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * Reglas de arquitectura del portal.
 *
 * Las clases de arriba no son tests de comportamiento: son tests de forma. Si
 * alguien mete una regla de negocio dentro de un resource HTTP, o deja que el
 * dominio dependa de Spring, el build se cae. Es la forma de que las decisiones
 * de arquitectura (docs/decisiones/) no se pierdan con el tiempo.
 */
@AnalyzeClasses(packages = "ar.edu.um.isa.openaleph", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    private static final String BASE = "ar.edu.um.isa.openaleph";

    /**
     * El dominio es Java plano. No depende de Spring: ni de la web, ni de los
     * estereotipos, ni de las transacciones. Lo unico de Spring que se admite
     * son las anotaciones de auditoria que genera JHipster
     * (org.springframework.data.annotation).
     */
    @ArchTest
    static final ArchRule elDominioNoDependeDeSpring = noClasses()
        .that()
        .resideInAPackage(BASE + ".domain..")
        .should()
        .dependOnClassesThat()
        .resideInAnyPackage(
            "org.springframework.web..",
            "org.springframework.stereotype..",
            "org.springframework.transaction..",
            "org.springframework.context..",
            "org.springframework.security.."
        )
        .because("el dominio modela el negocio, no la infraestructura");

    /** El dominio no conoce la capa web. */
    @ArchTest
    static final ArchRule elDominioNoDependeDeLaWeb = noClasses()
        .that()
        .resideInAPackage(BASE + ".domain..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage(BASE + ".web..")
        .because("el modelo no sabe que despues se expone por HTTP");

    /**
     * La busqueda federada no sabe nada del transporte (decision 001): vive en
     * catalogo/ y no depende de los resources.
     */
    @ArchTest
    static final ArchRule laBusquedaFederadaNoDependeDeLaWeb = noClasses()
        .that()
        .resideInAPackage(BASE + ".service.catalogo..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage(BASE + ".web..")
        .because("la logica de negocio no depende de como se la expone");

    /**
     * El servicio de busqueda trabaja con el modelo propio del portal
     * (ObraUnificada) y no con las entidades de la base: por eso se puede
     * cambiar el adaptador de una fuente sin tocar la regla.
     */
    @ArchTest
    static final ArchRule laBusquedaFederadaNoDependeDeLasEntidades = noClasses()
        .that()
        .haveFullyQualifiedName(BASE + ".service.catalogo.BusquedaFederadaService")
        .should()
        .dependOnClassesThat()
        .resideInAPackage(BASE + ".domain..")
        .because("la regla se razona sobre el modelo unificado, no sobre las entidades JPA");

    /**
     * El endpoint habla con el servicio de busqueda, nunca con los adaptadores
     * de las fuentes: cambiar una fuente no puede tocar el resource.
     */
    @ArchTest
    static final ArchRule laWebNoHablaConLasFuentes = noClasses()
        .that()
        .resideInAPackage(BASE + ".web..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage(BASE + ".service.catalogo.fuentes..")
        .because("el endpoint consulta el servicio de busqueda, no cada fuente por separado");

    /** Los repositorios no dependen de la web. */
    @ArchTest
    static final ArchRule losRepositoriosNoDependenDeLaWeb = noClasses()
        .that()
        .resideInAPackage(BASE + ".repository..")
        .should()
        .dependOnClassesThat()
        .resideInAPackage(BASE + ".web..")
        .because("acceder a la base y exponer HTTP son cosas separadas");

    /**
     * Nadie escribe en la consola ni lee el entorno a mano: los logs salen por
     * SLF4J (que es lo que despues alimenta a Logstash y a Kibana) y la
     * configuracion entra por las propiedades de Spring.
     */
    @ArchTest
    static final ArchRule nadieUsaLaClaseSystem = noClasses()
        .should()
        .dependOnClassesThat()
        .haveFullyQualifiedName("java.lang.System")
        .because("los logs van por SLF4J y la configuracion por Spring, no por System.out ni System.getenv");
}
