package hu.nye.rushhour.command;

import hu.nye.rushhour.persistence.FileService;
import hu.nye.rushhour.persistence.HighScoreRepository;

import java.util.List;

public class CommandRegistry {
    private final List<Command> commands;

    public CommandRegistry(FileService fileService, HighScoreRepository highScoreRepository) {
        this.commands = List.of(
                new SetPlayerNameCommand(),
                new StartGameCommand(fileService),
                new MoveCommand(),
                new SaveTextCommand(fileService),
                new LoadTextCommand(fileService),
                new SaveJsonCommand(fileService),
                new LoadJsonCommand(fileService),
                new HighScoreCommand(highScoreRepository),
                new ExitCommand()
        );
    }

    public List<Command> getCommands() {
        return commands;
    }
}