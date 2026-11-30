package ch.heigvd.commands;

import amp.Client;
import amp.Srv;
import java.io.IOException;
import java.net.ConnectException;
import java.net.UnknownHostException;
import java.util.concurrent.Callable;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.Spec;

/**
 * Sous-commande "client" :
 * se connecte à un serveur AMP et ouvre le REPL
 */
@Command(
        name = "client",
        description = "Démarre un client pour participer aux enchères AMP.",
        mixinStandardHelpOptions = true)
public class ClientCommand implements Callable<Integer> {

    // donne accès à la ligne de commande, pour signaler une option invalide comme le fait picocli
    @Spec
    private CommandSpec spec;

    // -H et non -h : -h est déjà pris par l'aide
    @Option(
            names = {"-H", "--host"},
            description = "Nom ou adresse du serveur (défaut : ${DEFAULT-VALUE}).",
            defaultValue = "localhost")
    private String host;

    @Option(
            names = {"-p", "--port"},
            description = "Port du serveur, entre 1 et 65535 (défaut : ${DEFAULT-VALUE}).",
            defaultValue = "" + Srv.DEFAULT_PORT)
    private int port;

    /**
     * Valide les options, puis lance le REPL jusqu'à QUIT ou la fin de la connexion
     *
     * @return 0 si le client s'est terminé normalement, 1 en cas d'erreur réseau
     * @throws ParameterException si une option est invalide (picocli affiche alors l'erreur et l'aide)
     */
    @Override
    public Integer call() {
        Client client;
        try {
            client = new Client(host, port);
        } catch (IllegalArgumentException e) {
            throw new ParameterException(spec.commandLine(), e.getMessage());
        }

        // UnknownHostException et ConnectException héritent de IOException : les cas précis d'abord
        try {
            client.run();
            return 0;
        } catch (UnknownHostException e) {
            System.err.println("Erreur : hôte inconnu \"" + host + "\". Vérifiez l'option --host.");
        } catch (ConnectException e) {
            System.err.println("Erreur : impossible de se connecter à " + host + ":" + port
                    + ". Vérifiez que le serveur est démarré et utilise ce port.");
        } catch (IOException e) {
            System.err.println("Erreur réseau : connexion perdue avec le serveur (" + e.getMessage() + ").");
        }
        return 1;
    }
}
