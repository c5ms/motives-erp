package com.motiveschina.erp.develop;

import com.motiveschina.erp.develop.model.TsInterface;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class TsFileWriter {

    private final String outputDir;
    private int filesWritten = 0;
    private int filesSkipped = 0;

    public TsFileWriter(String outputDir) {
        this.outputDir = outputDir;
    }

    public void writeAll(List<TsInterface> interfaces) throws IOException {
        File dir = new File(outputDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        for (TsInterface tsInterface : interfaces) {
            write(tsInterface);
        }
    }

    public void write(TsInterface tsInterface) throws IOException {
        String fileName = tsInterface.getName() + ".ts";
        Path filePath = Path.of(outputDir, fileName);

        String content = tsInterface.toTypeScript();

        if (shouldWrite(filePath, content)) {
            Files.writeString(filePath, content, StandardCharsets.UTF_8, 
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            filesWritten++;
            System.out.println("Generated: " + fileName);
        } else {
            filesSkipped++;
            System.out.println("Skipped (unchanged): " + fileName);
        }
    }

    private boolean shouldWrite(Path filePath, String newContent) {
        if (!Files.exists(filePath)) {
            return true;
        }

        try {
            String existingContent = Files.readString(filePath, StandardCharsets.UTF_8);
            return !existingContent.equals(newContent);
        } catch (IOException e) {
            return true;
        }
    }

    public void printSummary() {
        System.out.println("\n=== Generation Summary ===");
        System.out.println("Files written: " + filesWritten);
        System.out.println("Files skipped: " + filesSkipped);
        System.out.println("Output directory: " + outputDir);
    }
}
