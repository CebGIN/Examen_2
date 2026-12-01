package config;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Resuelve rutas internas del proyecto sin depender de rutas absolutas ni del
 * directorio desde el que se lance la aplicacion.
 */
public final class RutasProyecto {

    private RutasProyecto() {
    }

    public static Path raiz() {
        Path desdeClases = ubicacionDeClases();
        if (desdeClases != null) {
            Path candidata = desdeClases;
            if (candidata.getFileName() != null
                    && candidata.getFileName().toString().equals("bin")) {
                candidata = candidata.getParent();
            }
            if (candidata != null && Files.isDirectory(candidata.resolve("data"))) {
                return candidata;
            }
        }

        Path directorioActual = Path.of("").toAbsolutePath();
        if (Files.isDirectory(directorioActual.resolve("data"))) {
            return directorioActual;
        }
        return desdeClases != null ? desdeClases : directorioActual;
    }

    public static Path datos(String archivo) {
        return raiz().resolve("data").resolve(archivo);
    }

    private static Path ubicacionDeClases() {
        try {
            return Path.of(RutasProyecto.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
        } catch (Exception ex) {
            return null;
        }
    }
}
