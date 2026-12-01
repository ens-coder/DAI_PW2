package ch.heigvd.commands;

import amp.Srv;
import amp.TradeRoom;
import amp.Config;
import java.io.IOException;
import java.net.BindException;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Spec;

/**
 * Sous-commande "server" :
 * crée la salle des ventes puis démarre le serveur AMP
 */
@Command(
        name = "server",
        description = "Démarre le serveur d'enchères AMP.",
        mixinStandardHelpOptions = true)
public class ServerCommand implements Callable<Integer> {

    // donne accès à la ligne de commande, pour signaler une option invalide comme le fait picocli
    @Spec
    private CommandSpec spec;

    @Option(
            names = {"-p", "--port"},
            description = "Port d'écoute, entre 1024 et 65535 (défaut : ${DEFAULT-VALUE}).",
            defaultValue = "" + Srv.DEFAULT_PORT)
    private int port;

    @Option(
            names = "--round-duration",
            paramLabel = "<seconds>",
            description = "Durée maximale d'un round, en secondes (défaut : ${DEFAULT-VALUE}).",
            defaultValue = "30")
    private int roundDuration;

    /**
     * Valide les options, puis lance la vente jusqu'à la fin
     *
     * @return 0 si la vente s'est terminée, 1 en cas d'erreur réseau
     * @throws ParameterException si une option est invalide (picocli affiche alors l'erreur et l'aide)
     */
    @Override
    public Integer call() {
        // vérifié ici pour que le message parle en secondes, comme l'option
        if (roundDuration <= 0) {
            throw new ParameterException(spec.commandLine(),
                    "Durée de round invalide : " + roundDuration + " (doit être strictement positive)");
        }

        // construction séparée du lancement : une IllegalArgumentException ne peut venir que des options
        Srv server;
        try {
            TradeRoom room = new TradeRoom(Config.items(), Config.prices(), Config.players());
            server = new Srv(port, room, roundDuration * 1000L);
        } catch (IllegalArgumentException e) {
            throw new ParameterException(spec.commandLine(), e.getMessage());
        } catch (IOException e) {
            System.err.println("Erreur : fichier de configuration illisible (" + e.getMessage() + ").");
            return 1;
        }

        try {
            server.run();
            return 0;
        } catch (BindException e) {
            System.err.println("Erreur : le port " + port + " est déjà utilisé. Choisissez-en un autre avec --port.");
        } catch (IOException e) {
            System.err.println("Erreur réseau : " + e.getMessage());
        } catch (InterruptedException e) {
            // on rétablit l'état d'interruption du thread avant de quitter
            Thread.currentThread().interrupt();
            System.err.println("Erreur : le serveur a été interrompu.");
        }
        return 1;
    }
}