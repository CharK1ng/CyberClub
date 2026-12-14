package org.cyberclub.cli;

import java.io.PrintWriter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class CommandRegistry {
    private record Entry(String description, Command command) { }
    private final Map<String, Entry> commands = new LinkedHashMap<>();

    public void register(String name, String description, Command command) {
        if (commands.putIfAbsent(normalize(name), new Entry(description, command)) != null) {
            throw new IllegalArgumentException("Команда уже зарегистрирована: " + name);
        }
    }

    public Optional<Command> find(String name) {
        return Optional.ofNullable(commands.get(normalize(name))).map(Entry::command);
    }

    public void printHelp(PrintWriter output) {
        commands.forEach((name, entry) -> output.printf("%-20s %s%n", name, entry.description()));
        output.flush();
    }

    private String normalize(String value) {
        return value.strip().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
}
