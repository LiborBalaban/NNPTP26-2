package cz.upce.fei.nnptp.taskpulse;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DataDirectoryResolverTest {

    @TempDir
    Path tempDir;

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t"})
    void usesDefaultDirectoryWhenConfigurationIsMissingOrBlank(String value) {
        assertThat(DataDirectoryResolver.resolve(value))
                .isEqualTo(Path.of(".taskpulse"));
    }

    @Test
    void usesConfiguredAbsoluteDirectory() {
        Path customDirectory = tempDir.resolve("custom-workspace");

        assertThat(DataDirectoryResolver.resolve(customDirectory.toString()))
                .isEqualTo(customDirectory);
    }

    @Test
    void supportsRelativeDirectory() {
        Path relativeDirectory = Path.of("custom-data");

        assertThat(DataDirectoryResolver.resolve(relativeDirectory.toString()))
                .isEqualTo(relativeDirectory);
    }

    @Test
    void supportsDirectoryWithSpaces() {
        Path customDirectory = tempDir.resolve("workspace with spaces");

        assertThat(DataDirectoryResolver.resolve(customDirectory.toString()))
                .isEqualTo(customDirectory);
    }

    @Test
    void rejectsInvalidDirectoryPath() {
        assertThatThrownBy(() ->
                DataDirectoryResolver.resolve("invalid\0path"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Invalid TASKPULSE_DATA_DIR path");
    }
}