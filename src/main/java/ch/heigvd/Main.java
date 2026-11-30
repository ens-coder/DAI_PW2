package ch.heigvd;

import ch.heigvd.commands.RootCommand;
import picocli.CommandLine;

/**
 * Point d'entrée :
 * transmet les arguments à picocli, qui lance la sous-commande demandée
 */
public class Main {
    public static void main(String[] args) {
        int exitCode = new CommandLine(new RootCommand()).execute(args);
        System.exit(exitCode);
    }
}
