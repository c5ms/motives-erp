package com.motiveschina.erp.develop;

import com.motiveschina.erp.develop.model.TsInterface;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DtoGenerator {

    private static final String PROJECT_ROOT = findProjectRoot();
    private static final String SERVICE_PATH = PROJECT_ROOT + "/motives-erp-service/src/main/java/com/motiveschina/erp";
    private static final String UI_MODEL_PATH = PROJECT_ROOT + "/motives-erp-ui/src/application/model";
    private static final String BASE_PACKAGE = "com.motiveschina.erp";
    private static final String MODEL_PATH = SERVICE_PATH + "/application/model";
    private static final String DTO_PATH = MODEL_PATH + "/dto";
    private static final String VO_PATH = MODEL_PATH + "/vo";
    private static final String QUERY_PATH = MODEL_PATH + "/query";
    private static final String COMMAND_PATH = MODEL_PATH + "/command";

    public static void main(String[] args) {
        System.out.println("=== Java DTO to TypeScript Generator ===");
        System.out.println("Project root: " + PROJECT_ROOT);
        System.out.println("DTO path: " + DTO_PATH);
        System.out.println("VO path: " + VO_PATH);
        System.out.println("Query path: " + QUERY_PATH);
        System.out.println("Command path: " + COMMAND_PATH);
        System.out.println();

        try {
            DtoGenerator generator = new DtoGenerator();
            generator.generate();
        } catch (Exception e) {
            System.err.println("Generation failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    public void generate() throws Exception {
        List<TsInterface> allInterfaces = new ArrayList<>();
        Set<String> generatedNames = new HashSet<>();

        generateDtoAndVo(allInterfaces, generatedNames);
        generateQuery(allInterfaces, generatedNames);
        generateCommand(allInterfaces, generatedNames);

        System.out.println("\n=== Generation Complete ===");
        System.out.println("Total interfaces generated: " + allInterfaces.size());
    }

    private void generateDtoAndVo(List<TsInterface> allInterfaces, Set<String> generatedNames) throws Exception {
        DtoClassScanner scanner = new DtoClassScanner(BASE_PACKAGE, DTO_PATH, VO_PATH, UI_MODEL_PATH + "/dto");
        TsFileWriter writer = new TsFileWriter(UI_MODEL_PATH + "/dto");

        System.out.println("Scanning DTO classes...");
        List<Class<?>> dtoClasses = scanner.scanDtoClasses();
        System.out.println("Found " + dtoClasses.size() + " DTO classes\n");

        System.out.println("Scanning VO classes...");
        List<Class<?>> voClasses = scanner.scanVoClasses();
        System.out.println("Found " + voClasses.size() + " VO classes\n");

        System.out.println("Converting DTOs to TypeScript interfaces...");
        for (Class<?> dtoClass : dtoClasses) {
            try {
                TsInterface tsInterface = scanner.convertToTsInterface(dtoClass);
                if (!generatedNames.contains(tsInterface.getName())) {
                    allInterfaces.add(tsInterface);
                    generatedNames.add(tsInterface.getName());
                }
            } catch (Exception e) {
                System.err.println("Failed to convert " + dtoClass.getSimpleName() + ": " + e.getMessage());
            }
        }

        System.out.println("\nConverting VOs to TypeScript interfaces...");
        for (Class<?> voClass : voClasses) {
            try {
                TsInterface tsInterface = scanner.convertToTsInterface(voClass);
                if (!generatedNames.contains(tsInterface.getName())) {
                    allInterfaces.add(tsInterface);
                    generatedNames.add(tsInterface.getName());
                }
            } catch (Exception e) {
                System.err.println("Failed to convert " + voClass.getSimpleName() + ": " + e.getMessage());
            }
        }

        System.out.println("\nWriting DTO/VO TypeScript files...");
        writer.writeAll(allInterfaces);
        writer.printSummary();
    }

    private void generateQuery(List<TsInterface> allInterfaces, Set<String> generatedNames) throws Exception {
        DtoClassScanner scanner = new DtoClassScanner(BASE_PACKAGE, QUERY_PATH, null, UI_MODEL_PATH + "/query");
        TsFileWriter writer = new TsFileWriter(UI_MODEL_PATH + "/query");

        System.out.println("\nScanning Query classes...");
        List<Class<?>> queryClasses = scanner.scanDtoClasses();
        System.out.println("Found " + queryClasses.size() + " Query classes\n");

        List<TsInterface> queryInterfaces = new ArrayList<>();

        System.out.println("Converting Queries to TypeScript interfaces...");
        for (Class<?> queryClass : queryClasses) {
            try {
                TsInterface tsInterface = scanner.convertToTsInterface(queryClass);
                if (!generatedNames.contains(tsInterface.getName())) {
                    queryInterfaces.add(tsInterface);
                    generatedNames.add(tsInterface.getName());
                }
            } catch (Exception e) {
                System.err.println("Failed to convert " + queryClass.getSimpleName() + ": " + e.getMessage());
            }
        }

        System.out.println("\nWriting Query TypeScript files...");
        writer.writeAll(queryInterfaces);
        writer.printSummary();
    }

    private void generateCommand(List<TsInterface> allInterfaces, Set<String> generatedNames) throws Exception {
        DtoClassScanner scanner = new DtoClassScanner(BASE_PACKAGE, COMMAND_PATH, null, UI_MODEL_PATH + "/command");
        TsFileWriter writer = new TsFileWriter(UI_MODEL_PATH + "/command");

        System.out.println("\nScanning Command classes...");
        List<Class<?>> commandClasses = scanner.scanDtoClasses();
        System.out.println("Found " + commandClasses.size() + " Command classes\n");

        List<TsInterface> commandInterfaces = new ArrayList<>();

        System.out.println("Converting Commands to TypeScript interfaces...");
        for (Class<?> commandClass : commandClasses) {
            try {
                TsInterface tsInterface = scanner.convertToTsInterface(commandClass);
                if (!generatedNames.contains(tsInterface.getName())) {
                    commandInterfaces.add(tsInterface);
                    generatedNames.add(tsInterface.getName());
                }
            } catch (Exception e) {
                System.err.println("Failed to convert " + commandClass.getSimpleName() + ": " + e.getMessage());
            }
        }

        System.out.println("\nWriting Command TypeScript files...");
        writer.writeAll(commandInterfaces);
        writer.printSummary();
    }

    private static String findProjectRoot() {
        File current = new File(System.getProperty("user.dir"));
        while (current != null) {
            if (new File(current, "motives-erp-service").exists() && 
                new File(current, "motives-erp-ui").exists()) {
                return current.getAbsolutePath();
            }
            current = current.getParentFile();
        }
        return System.getProperty("user.dir") + "/..";
    }
}
