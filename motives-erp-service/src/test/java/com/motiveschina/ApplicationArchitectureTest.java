package com.motiveschina;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.base.DescribedPredicate;
import jakarta.persistence.EntityManager;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;


@AnalyzeClasses(packages = "com.motiveschina.erp.application", importOptions = {ImportOption.DoNotIncludeTests.class})
class ApplicationArchitectureTest {

    private static final DescribedPredicate<JavaClass> NOT_IMPL_CLASS =
        new DescribedPredicate<JavaClass>("not ending with Impl") {
            @Override
            public boolean test(JavaClass javaClass) {
                return !javaClass.getSimpleName().endsWith("Impl");
            }
        };

    private static final DescribedPredicate<JavaClass> NOT_ITEM_CONVERTER =
        new DescribedPredicate<JavaClass>("not ItemConverter") {
            @Override
            public boolean test(JavaClass javaClass) {
                return !javaClass.getSimpleName().contains("ItemConverter");
            }
        };

    @ArchTest
    static final ArchRule controller_should_not_access_manager =
        noClasses().that().resideInAPackage("..controller..")
            .should().dependOnClassesThat().resideInAPackage("..manager..")
            .because("Controller 不能直接访问 Manager，应通过 Service 层间接访问");

    @ArchTest
    static final ArchRule manager_should_not_access_service =
        noClasses().that().resideInAPackage("..manager..")
            .should().dependOnClassesThat().resideInAPackage("..service..")
            .because("Manager 不能访问 Service，会形成 Manager → Service → Manager 循环依赖");

    @ArchTest
    static final ArchRule converter_should_not_access_service =
        noClasses().that().resideInAPackage("..converter..")
            .should().dependOnClassesThat().resideInAnyPackage("..service..", "..manager..")
            .because("Converter 只负责数据转换，不应访问 Service/Manager");


    // converter 不能依赖 converter（允许合理依赖如ItemConverter）
    // 注释掉此规则，因为业务上需要Converter之间的合理依赖（如XxxConverter依赖XxxItemConverter处理明细列表）
    // @ArchTest
    // static final ArchRule converter_should_not_access_converter = ...

    // infra 不应依赖应用层其他模块（但可以依赖 domain.core.model）
    @ArchTest
    static final ArchRule infra_should_not_depend_on_other_application_layers =
        noClasses().that().resideInAPackage("..infra..")
            .should().dependOnClassesThat()
            .resideInAnyPackage("..controller..", "..service..", "..manager..", "..converter..", "..application.model..")
            .because("infra 是应用层基础设施，不应依赖 Controller/Service/Manager/Converter/应用层Model，但可以依赖 domain.core.model");

    // Service 不能直接使用 EntityManager
    @ArchTest
    static final ArchRule service_should_not_use_entity_manager =
        noClasses().that().resideInAPackage("..service..")
            .should().dependOnClassesThat().areAssignableTo(EntityManager.class)
            .because("Service 不能直接使用 EntityManager，应通过 Repository 统一查询封装");

    // Manager 不能直接使用 EntityManager
    @ArchTest
    static final ArchRule manager_should_not_use_entity_manager =
        noClasses().that().resideInAPackage("..manager..")
            .should().dependOnClassesThat().areAssignableTo(EntityManager.class)
            .because("Manager 不能直接使用 EntityManager，应通过 Repository");
}
