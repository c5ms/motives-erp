//package com.motiveschina;
//
//import com.motiveschina.erp.framework.core.AbstractDomainRoot;
//import com.tngtech.archunit.core.domain.JavaModifier;
//import com.tngtech.archunit.core.importer.ImportOption;
//import com.tngtech.archunit.junit.AnalyzeClasses;
//import com.tngtech.archunit.junit.ArchTest;
//import com.tngtech.archunit.lang.ArchRule;
//
//import static com.tngtech.archunit.core.domain.JavaClass.Predicates;
//import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
//import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;
//import static com.tngtech.archunit.library.DependencyRules.NO_CLASSES_SHOULD_DEPEND_UPPER_PACKAGES;
//import static com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_THROW_GENERIC_EXCEPTIONS;
//import static com.tngtech.archunit.library.GeneralCodingRules.NO_CLASSES_SHOULD_USE_FIELD_INJECTION;
//
//@AnalyzeClasses(packages = "com.motiveschina.erp", importOptions = {ImportOption.DoNotIncludeTests.class})
//class ModelArchitectureTest {
//
//
//    @ArchTest
//    static final ArchRule vo_should_not_contain_nested_vo =
//        noClasses().that().resideInAPackage("..application.model.vo..")
//            .should().dependOnClassesThat().resideInAPackage("..application.model.vo..")
//            .because("VO 不能嵌套 VO，会导致序列化复杂度和循环依赖问题；嵌套数据应使用 DTO 或扁平化设计");
//
//    @ArchTest
//    static final ArchRule converter_should_not_return_domain_entity =
//        noMethods().that()
//            .areDeclaredInClassesThat().resideInAPackage("..application.converter..")
//            .and().doNotHaveModifier(JavaModifier.SYNTHETIC)
//            .should().haveRawReturnType(Predicates.assignableTo(AbstractDomainRoot.class))
//            .because("Converter 方法不能返回领域实体，Converter 的职责是实体 → DTO/VO 转换，返回类型应为 DTO/VO；参数可以是领域实体");
//
//
//    //    @ArchTest
//    static final ArchRule no_accesses_to_upper_package = NO_CLASSES_SHOULD_DEPEND_UPPER_PACKAGES;
//
////    @ArchTest
//    private final ArchRule no_generic_exceptions = NO_CLASSES_SHOULD_THROW_GENERIC_EXCEPTIONS;
//
//    @ArchTest
//    private final ArchRule no_field_injection = NO_CLASSES_SHOULD_USE_FIELD_INJECTION;
//}
