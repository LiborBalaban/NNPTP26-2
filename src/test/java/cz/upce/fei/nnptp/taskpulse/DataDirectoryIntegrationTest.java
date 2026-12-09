package cz.upce.fei.nnptp.taskpulse;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

class DataDirectoryIntegrationTest {

    @TempDir
    Path tempDir;

    @Test
    void usesDefaultDirectoryWhenEnvironmentVariableIsNotSet()
            throws IOException, InterruptedException {

        runApp(null, "project", "add", "Default project");

        assertThat(tempDir.resolve(".taskpulse")
                .resolve("projects.csv")).exists();
    }

    @Test
    void storesDataInConfiguredDirectory()
            throws IOException, InterruptedException {

        Path customDirectory = tempDir.resolve("custom workspace");

        runApp(customDirectory.toString(),
                "project", "add", "Custom project");

        assertThat(customDirectory.resolve("projects.csv")).exists();
        assertThat(customDirectory.resolve("tasks.csv")).exists();
        assertThat(customDirectory.resolve("worklogs.csv")).exists();
        assertThat(tempDir.resolve(".taskpulse")).doesNotExist();

        String output = runApp(customDirectory.toString(),
                "project", "list");

        assertThat(output).contains("Custom project");
    }

    @Test
    void keepsConfiguredWorkspacesIndependent()
            throws IOException, InterruptedException {

        Path firstDirectory = tempDir.resolve("workspace-one");
        Path secondDirectory = tempDir.resolve("workspace-two");

        runApp(firstDirectory.toString(),
                "project", "add", "First project");

        runApp(secondDirectory.toString(),
                "project", "add", "Second project");

        String firstOutput = runApp(firstDirectory.toString(),
                "project", "list");

        String secondOutput = runApp(secondDirectory.toString(),
                "project", "list");

        assertThat(firstOutput)
                .contains("First project")
                .doesNotContain("Second project");

        assertThat(secondOutput)
                .contains("Second project")
                .doesNotContain("First project");
    }

    @Test
    void usesDefaultDirectoryWhenEnvironmentVariableIsBlank()
            throws IOException, InterruptedException {

        runApp("   ", "project", "add", "Default project");

        assertThat(tempDir.resolve(".taskpulse")
                .resolve("projects.csv")).exists();
    }

    private String runApp(String configuredDirectory, String... args)
            throws IOException, InterruptedException {

        String javaExecutable = Path.of(
                System.getProperty("java.home"), "bin", "java")
                .toString();

        String classpath = Path.of("target", "classes")
                .toAbsolutePath().toString();

        List<String> command = new ArrayList<>();
        command.add(javaExecutable);

        for (String argument : java.lang.management.ManagementFactory
            .getRuntimeMXBean().getInputArguments()) {
        if (argument.startsWith("-javaagent:")
                && argument.contains("jacoco")) {
            command.add(argument);
            }
        }

        command.add("-cp");
        command.add(classpath);
        command.add(TaskPulseApp.class.getName());
        command.addAll(List.of(args));

        ProcessBuilder builder = new ProcessBuilder(command);
        builder.directory(tempDir.toFile());
        builder.redirectErrorStream(true);

        builder.environment().remove("TASKPULSE_DATA_DIR");

        if (configuredDirectory != null) {
            builder.environment().put(
                    "TASKPULSE_DATA_DIR", configuredDirectory);
        }

        Process process = builder.start();

        try {
            assertThat(process.waitFor(15, TimeUnit.SECONDS))
                    .as("Application finished within timeout")
                    .isTrue();

            String output = new String(
                    process.getInputStream().readAllBytes(),
                    StandardCharsets.UTF_8);

            assertThat(process.exitValue())
                    .as(output)
                    .isZero();

            return output;
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly();
            }
        }
    }
}