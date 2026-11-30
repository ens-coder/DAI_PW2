package ch.heigvd.commands;

import picocli.CommandLine.Command;

/**
 * Commande principale :
 * ne fait rien seule, elle regroupe les sous-commandes server et client
 *
 * Sans sous-commande, picocli affiche "Missing required subcommand" et l'aide.
 */
@Command(
        name = "DAI_PW2-1.0-SNAPSHOT.jar",
        description = "Enchères en direct : serveur et client du protocole AMP.",
        version = "1.0-SNAPSHOT",
        mixinStandardHelpOptions = true,
        subcommands = {ServerCommand.class, ClientCommand.class})
public class RootCommand {}
