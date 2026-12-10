package cz.upce.fei.nnptp.taskpulse;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;

final class DataDirectoryResolver {

    private DataDirectoryResolver() {
    }

    static Path resolve(String configuredDirectory) {
        if (configuredDirectory == null
                || configuredDirectory.isBlank()) {
            return Path.of(".taskpulse");
        }

        try {
            return Path.of(configuredDirectory);
        } catch (InvalidPathException e) {
            throw new IllegalArgumentException(
                    "Invalid TASKPULSE_DATA_DIR path", e);
        }
    }
}