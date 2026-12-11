package org.delcom.ifs25022springbootmotocareai;

import static org.junit.jupiter.api.Assertions.*;

import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DotEnvTest {

    @TempDir
    Path dir;

    @Test
    void loadsValuesWithoutOverriding() throws Exception {
        System.setProperty("MC_KEEP", "lama");
        Path file = Files.writeString(dir.resolve(".env"), """
                # komentar
                tanpaTandaSamaDengan
                =kosong
                MC_A="dikutip"
                MC_B=x
                MC_C="belum
                MC_D=biasa
                MC_KEEP=baru
                PATH=jangan
                """);
        DotEnv.load(file);
        assertEquals("dikutip", System.getProperty("MC_A"));
        assertEquals("x", System.getProperty("MC_B"));
        assertEquals("\"belum", System.getProperty("MC_C"));
        assertEquals("biasa", System.getProperty("MC_D"));
        assertEquals("lama", System.getProperty("MC_KEEP"));
        assertNull(System.getProperty("PATH"));
        for (String key : new String[]{"MC_A", "MC_B", "MC_C", "MC_D", "MC_KEEP"}) {
            System.clearProperty(key);
        }
    }

    @Test
    void handlesMissingAndUnreadableFiles() throws Exception {
        assertDoesNotThrow(() -> DotEnv.load(dir.resolve("tidak-ada")));
        Path invalid = Files.write(dir.resolve("rusak"), new byte[]{(byte) 0xC3, 0x28});
        assertThrows(UncheckedIOException.class, () -> DotEnv.load(invalid));
        assertDoesNotThrow(() -> DotEnv.load());
    }

    @Test
    void locatesEnvInWorkingDirectoryOrParent() throws Exception {
        Path project = Files.createDirectory(dir.resolve("project"));
        Path working = Files.createDirectory(project.resolve("idea"));
        Path parentEnv = Files.writeString(project.resolve(".env"), "MC_PARENT=loaded");
        assertEquals(parentEnv, DotEnv.findEnvFile(working));

        Path localEnv = Files.writeString(working.resolve(".env"), "MC_LOCAL=loaded");
        assertEquals(localEnv, DotEnv.findEnvFile(working));
        assertNull(DotEnv.findEnvFile(dir));
        DotEnv.loadFromWorkingDirectory(dir.resolve("without-env"));
        assertNull(DotEnv.findEnvFile(dir.getRoot()));
    }
}
