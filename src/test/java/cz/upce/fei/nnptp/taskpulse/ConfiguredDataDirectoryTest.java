package cz.upce.fei.nnptp.taskpulse;

import cz.upce.fei.nnptp.taskpulse.domain.Project;
import cz.upce.fei.nnptp.taskpulse.storage.IWorkspaceUnitOfWork;
import cz.upce.fei.nnptp.taskpulse.storage.csv.CsvStorageManager;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class ConfiguredDataDirectoryTest {

    @TempDir
    Path tempDir;

    @Test
    void usesConfiguredDataDirectory() {
        Path customDirectory = tempDir.resolve("custom-workspace");

        TaskPulseApp.runWithConfiguredDirectory(
                new String[]{"project", "add", "Custom project"},
                customDirectory.toString());

        assertThat(customDirectory.resolve("projects.csv")).exists();

        try (IWorkspaceUnitOfWork unitOfWork =
                     new CsvStorageManager(customDirectory).openUnitOfWork()) {
            assertThat(unitOfWork.projects().findAll())
                    .extracting(Project::getName)
                    .containsExactly("Custom project");
        }
    }

    @Test
    void rejectsInvalidConfiguredDirectory() {
        ByteArrayOutputStream errorBuffer = new ByteArrayOutputStream();
        PrintStream originalError = System.err;

        try {
            System.setErr(new PrintStream(
                    errorBuffer, true, StandardCharsets.UTF_8));

            TaskPulseApp.runWithConfiguredDirectory(
                    new String[]{"project", "list"},
                    "invalid\0path");

            assertThat(errorBuffer.toString(StandardCharsets.UTF_8))
                    .contains("Error: Invalid TASKPULSE_DATA_DIR path");
        } finally {
            System.setErr(originalError);
        }
    }
}