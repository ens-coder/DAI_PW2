package amp;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Client AMP :
 * REPL au clavier
 * et un second thread qui affiche ce que le serveur envoie
 *
 * (voir docs/protocol.md)
 */
public class Client {
    private final String host;
    private final int port;
    private volatile String current = "";
    private volatile boolean waiting = false;
    // fermeture demandée par l'utilisateur : l'exception de lecture qui suit est attendue
    private volatile boolean quitting = false;

    /**
     * @param host nom ou adresse du serveur, non vide
     * @param port port du serveur, entre 1 et 65535
     * @throws IllegalArgumentException si un paramètre est invalide
     */
    public Client(String host, int port) {
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("Hôte du serveur absent");
        }
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Port invalide : " + port + " (attendu entre 1 et 65535)");
        }
        this.host = host;
        this.port = port;
    }

    /**
     * Se connecte, puis envoie chaque commande tapée jusqu'à QUIT
     *
     * @throws IOException si la connexion échoue ou est perdue
     */
    public void run() throws IOException {

        try (
                ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
                Socket socket = new Socket(host, port);

                BufferedReader in = new BufferedReader( new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                BufferedWriter out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
                BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {

            Config.printCli();
            System.out.println("Connecté au serveur " + host + " sur le port " + port);
            System.out.println("Commandes : JOIN <nom>, BID <montant>, QUIT");

            //permet de séparer le thread principale (ici lecture clavier) de ce qu'on reçoit du serveur (méthode listen())
            executor.submit(() -> listen(in));

            String command;

            //si on déconnecte l'entrée standard ou que entrée clavier = QUIT on sort sinon on envoi entrée clavier au serveur
            while ((command = keyboard.readLine()) != null && !command.equals("QUIT")) {
                if (waiting) {
                    System.out.println("Annulé : la commande précédente n'a pas encore été traitée");
                    continue;
                }
                current = command;
                waiting = true;
                out.write(command + "\n");
                out.flush();
            }
            quitting = true;
        }
    }

    /** Affiche chaque ligne reçue du serveur, jusqu'à la fermeture de la connexion */
    private void listen(BufferedReader in) {
        // distingue la fin normale de la vente (END reçu) d'une perte de connexion
        boolean ended = false;
        try {
            String line;
            AmpReply reply;
            while ((line = in.readLine()) != null) {
                reply = AmpReply.fromLine(line);

                if (reply == null) {
                    String[] parts = line.split(" ", 3);
                    switch (parts[0]) {
                        case "ROUND" -> {
                            System.out.println(Config.SEPARATOR);
                            System.out.println("Objet en vente : " + parts[2] + " (prix de base " + parts[1] + ")");
                        }
                        case "RESULT" -> System.out.println(parts[1].equals("NONE")
                                ? "Personne n'a enchéri, objet non vendu"
                                : "Adjugé à " + parts[1] + " pour " + parts[2]);
                        case "END" -> {
                            ended = true;
                            System.out.println("Vente terminée, merci de votre participation");
                        }
                        default -> System.out.println(line);
                    }
                    continue;
                }

                waiting = false;

                if (reply != AmpReply.OK) {
                    System.out.println("Erreur : " + reply.description());
                    continue;
                }

                String[] parts = current.split(" ", 2);
                switch (parts[0]) {
                    case "BID" -> System.out.println("Votre offre de " + parts[1] + " a été enregistrée");
                    case "JOIN" -> {
                        System.out.println("Bienvenue " + parts[1] + ", vous avez rejoint la vente");
                        System.out.println("En attente des autres joueurs...");
                    }
                    default -> System.out.println("OK");
                }
            }
        } catch (IOException e) {
            // lecture interrompue : traitée comme une fin de connexion ci-dessous
        }
        if (!ended && !quitting) {
            System.out.println("Erreur : connexion perdue avec le serveur. Vérifiez que le serveur est toujours démarré.");
        }
        System.out.println("Connexion terminée avec le serveur...");
        System.exit(0);
    }
}