package com.derekposadas.taskflow.database;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseConfigTest {

    @Test
    void leeElPrimerArchivoQueExiste(@TempDir Path dir) throws Exception {
        Path noExiste = dir.resolve("no-existe.properties");
        Path archivo = dir.resolve("taskflow.properties");
        Files.writeString(archivo, "db.url=jdbc:oracle:thin:@//servidor:1521/PDB\ndb.user=APP\n");

        var props = DatabaseConfig.leerArchivo(noExiste, archivo);

        assertEquals("jdbc:oracle:thin:@//servidor:1521/PDB", props.getProperty("db.url"));
        assertEquals("APP", props.getProperty("db.user"));
    }

    @Test
    void sinArchivoUsaLosValoresPorDefecto(@TempDir Path dir) {
        assertTrue(DatabaseConfig.leerArchivo(dir.resolve("nada")).isEmpty());
    }

    @Test
    void noMuestraLaContrasenaAlImprimirse() {
        var config = new DatabaseConfig("jdbc:oracle:thin:@//h/p", "U", "secreta");
        assertFalse(config.toString().contains("secreta"));
    }
}
