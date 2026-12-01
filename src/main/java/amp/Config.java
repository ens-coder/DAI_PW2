package amp;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/** Lecture des fichiers externes : configuration de la vente et dessins */
public final class Config {
    public static final String SEPARATOR = "----------------------------------------";

    private static final String INIT_FILE = "config/init.dat";
    private static final String SRV_GRAPHICS = "graphics/graphics_srv.dat";
    private static final String CLI_GRAPHICS = "graphics/graphics_cli.dat";

    private Config() {}

    /** @return les joueurs (ligne 1 de config.dat) */
    public static List<String> players() throws IOException {
        return List.of(readConfigLine(0).split(" "));
    }

    /** @return les objets à vendre (ligne 2 de config.dat) */
    public static String[] items() throws IOException {
        return readConfigLine(1).split(";");
    }

    /** @return les prix de base (ligne 3 de config.dat) */
    public static long[] prices() throws IOException {
        return Arrays.stream(readConfigLine(2).split(" ")).mapToLong(Long::parseLong).toArray();
    }

    /** Affiche le dessin du serveur */
    public static void printSrv() throws IOException {
        print(SRV_GRAPHICS);
    }

    /** Affiche le dessin du client */
    public static void printCli() throws IOException {
        print(CLI_GRAPHICS);
    }

    /** @return la ligne demandée (0, 1 ou 2) du fichier de configuration désigné par init.dat */
    private static String readConfigLine(int index) throws IOException {
        String configFile;
        try (BufferedReader init = new BufferedReader(new FileReader(INIT_FILE, StandardCharsets.UTF_8))) {
            configFile = init.readLine();
        }
        try (BufferedReader config = new BufferedReader(new FileReader(configFile, StandardCharsets.UTF_8))) {
            String line = config.readLine();
            for (int i = 0; i < index; i++) {
                line = config.readLine();
            }
            return line;
        }
    }

    private static void print(String file) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        }
    }
}