package com.insureflow;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * La pared que Spring Modulith no ve. Modulith sigue las dependencias de Java; para él, una consulta es solo un texto.
 * Cada tabla tiene un módulo dueño, y solo ese módulo la nombra en su SQL.
 */
class TableOwnershipTest {

    static final Map<String, Set<String>> OWNERS = Map.of(
            "organizations", Set.of("tenants", "business_entities", "tenant_entities"),
            "identity", Set.of("users", "tenant_memberships", "entity_memberships"));

    static final Path CODE = Path.of("src/main/java/com/insureflow");
    static final Path MIGRATIONS = Path.of("../database/migration");

    static final Pattern NEW_TABLE = Pattern.compile("(?i)CREATE TABLE (\\w+)");
    // Primero los bloques de texto: sus comillas no deben confundirse con las de un texto normal
    static final Pattern STRING = Pattern.compile("(?s)\"{3}.*?\"{3}|\"(?:\\\\.|[^\"\\\\\n])*\"");
    static final Pattern TABLE_IN_SQL = Pattern.compile("(?i)\\b(?:FROM|JOIN|INTO|UPDATE)\\s+`?(\\w+)");

    @Test
    void todaTablaTieneUnDueno() {
        Set<String> created = files(MIGRATIONS, ".sql").stream()
                .flatMap(file -> NEW_TABLE.matcher(read(file)).results()).map(m -> m.group(1)).collect(Collectors.toSet());

        assertThat(OWNERS.values().stream().flatMap(Set::stream)).containsExactlyInAnyOrderElementsOf(created);
    }

    @Test
    void nadieConsultaLasTablasDeOtroModulo() {
        List<String> trespasses = new ArrayList<>();
        for (Path file : files(CODE, ".java")) {
            String module = CODE.relativize(file).getName(0).toString();
            Set<String> own = OWNERS.getOrDefault(module, Set.of());
            STRING.matcher(read(file)).results()
                    .flatMap(text -> TABLE_IN_SQL.matcher(text.group()).results())
                    .map(m -> m.group(1).toLowerCase())
                    .filter(table -> !own.contains(table))
                    .forEach(table -> ownerOf(table).ifPresent(owner -> trespasses.add(
                            "%s consulta %s, que es de %s (%s)".formatted(module, table, owner, file.getFileName()))));
        }

        assertThat(trespasses).as("Pídeselo al módulo dueño por su interfaz (ADR-0001)").isEmpty();
    }

    private static Optional<String> ownerOf(String table) {
        return OWNERS.entrySet().stream().filter(e -> e.getValue().contains(table)).map(Map.Entry::getKey).findFirst();
    }

    private static List<Path> files(Path root, String extension) {
        try (Stream<Path> paths = Files.walk(root)) {
            return paths.filter(p -> p.toString().endsWith(extension)).sorted().toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String read(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
