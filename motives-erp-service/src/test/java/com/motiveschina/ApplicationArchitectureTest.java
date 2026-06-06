//package com.motiveschina;
//
//import com.tngtech.archunit.junit.AnalyzeClasses;
//import com.tngtech.archunit.junit.ArchTest;
//import com.tngtech.archunit.lang.ArchRule;
//import jakarta.persistence.EntityManager;
//
//import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
//
//
//@AnalyzeClasses(packages = "com.motiveschina.erp.application")
//class ApplicationArchitectureTest {
//
//    @ArchTest
//    static final ArchRule controller_should_not_access_manager =
//        noClasses().that().resideInAPackage("..controller..")
//            .should().dependOnClassesThat().resideInAPackage("..manager..")
//            .because("Controller 不能直接访问 Manager，应通过 Service 层间接访问");
//
//    @ArchTest
//    static final ArchRule service_should_not_access_other_service =
//        noClasses().that().resideInAPackage("..service..")
//            .should().dependOnClassesThat().resideInAPackage("..service")
//            .because("Service 之间不应相互依赖，会导致循环依赖；跨模块协调应使用 Manager");
//
//    @ArchTest
//    static final ArchRule manager_should_not_access_service =
//        noClasses().that().resideInAPackage("..manager..")
//            .should().dependOnClassesThat().resideInAPackage("..service..")
//            .because("Manager 不能访问 Service，会形成 Manager → Service → Manager 循环依赖");
//
//    @ArchTest
//    static final ArchRule converter_should_not_access_service =
//        noClasses().that().resideInAPackage("..converter..")
//            .should().dependOnClassesThat().resideInAnyPackage("..service..", "..manager..")
//            .because("Converter 只负责数据转换，不应访问 Service/Manager");
//
//
//    // converter 不能依赖 converter
//    @ArchTest
//    static final ArchRule converter_should_not_access_converter =
//        noClasses().that().resideInAPackage("..converter..")
//            .should().dependOnClassesThat().resideInAPackage("..converter..")
//            .because("Converter 之间不应相互依赖，会导致循环依赖");
//
//    // infra 不应依赖应用层其他模块
//    @ArchTest
//    static final ArchRule infra_should_not_depend_on_other_application_layers =
//        noClasses().that().resideInAPackage("..infra..")
//            .should().dependOnClassesThat()
//            .resideInAnyPackage("..controller..", "..service..", "..manager..", "..converter..","..model..")
//            .because("infra 是应用层基础设施，不应依赖 Controller/Service/Manager/Converter/Model");
//
//    // Service 不能直接使用 EntityManager
//    @ArchTest
//    static final ArchRule service_should_not_use_entity_manager =
//        noClasses().that().resideInAPackage("..service..")
//            .should().dependOnClassesThat().areAssignableTo(EntityManager.class)
//            .because("Service 不能直接使用 EntityManager，应通过 Repository 统一查询封装");
//
//    // Manager 不能直接使用 EntityManager
//    @ArchTest
//    static final ArchRule manager_should_not_use_entity_manager =
//        noClasses().that().resideInAPackage("..manager..")
//            .should().dependOnClassesThat().areAssignableTo(EntityManager.class)
//            .because("Manager 不能直接使用 EntityManager，应通过 Repository");
//}
