/*
 * Copyright (C) 2026 Inera AB (http://www.inera.se)
 *
 * This file is part of sklintyg (https://github.com/sklintyg).
 *
 * sklintyg is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * sklintyg is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package se.inera.intyg.certificateprintservice.playwright;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Guards the checked-in tailwind.css: every Tailwind class the Java code applies must have a rule
 * in it. When this fails, run {@code ./gradlew :playwright-pdf-generator:updateTailwindCss} and
 * commit the regenerated stylesheet.
 *
 * <p>Classes are read the way the Tailwind CLI reads them, from string literals in the source:
 * literals passed to {@code addClass} and the values of {@code *_STYLE} constants. Values holding
 * inline CSS ({@code "margin: 0;"}) are not classes and are skipped.
 */
class TailwindCssCoverageTest {

  private static final Path SOURCES = Path.of("src/main/java");
  private static final Path STYLESHEET = Path.of("src/main/resources/templates/tailwind.css");

  // Classes Chrome fills in itself in header and footer templates; Tailwind has no rule for them.
  private static final Set<String> CHROME_CLASSES = Set.of("pageNumber", "totalPages");

  private static final Pattern ADD_CLASS_LITERAL = Pattern.compile("addClass\\(\"([^\"]*)\"\\)");
  // Only a constant's name and its '='; the value, up to the next ';', is cut out with indexOf and
  // its string literals read with STRING_LITERAL, so no pattern has overlapping repetitions.
  private static final Pattern CONSTANT_NAME = Pattern.compile("\\b([A-Z][A-Z_]*)\\s*=");
  private static final Pattern STRING_LITERAL = Pattern.compile("\"([^\"]*)\"");
  private static final Pattern SELECTOR_SPECIAL_CHARS = Pattern.compile("([\\[\\]./:%#(),])");

  private static Set<String> classesInCode;
  private static String stylesheet;

  @BeforeAll
  static void readSourcesAndStylesheet() throws IOException {
    final var source = readJavaSources();
    classesInCode = new TreeSet<>();
    ADD_CLASS_LITERAL.matcher(source).results().forEach(m -> addClasses(m.group(1)));
    CONSTANT_NAME
        .matcher(source)
        .results()
        .filter(m -> m.group(1).endsWith("_STYLE"))
        .map(m -> source.substring(m.end(), source.indexOf(';', m.end())))
        .map(value -> STRING_LITERAL.matcher(value).results().map(l -> l.group(1)))
        .map(literals -> literals.collect(Collectors.joining()))
        .forEach(TailwindCssCoverageTest::addClasses);
    stylesheet = Files.readString(STYLESHEET);
  }

  @Test
  void shouldFindTailwindClassesInCode() {
    assertFalse(classesInCode.isEmpty(), "No Tailwind classes found in " + SOURCES);
  }

  @Test
  void shouldHaveRuleForEveryTailwindClassInCode() {
    final var missing =
        classesInCode.stream()
            .filter(c -> !stylesheet.contains(selector(c)))
            .collect(Collectors.toCollection(TreeSet::new));

    assertEquals(
        Set.of(),
        missing,
        "Classes missing from %s, run ./gradlew :playwright-pdf-generator:updateTailwindCss"
            .formatted(STYLESHEET));
  }

  private static void addClasses(String value) {
    if (value.contains(":") && value.contains(";")) {
      return;
    }
    for (final var name : value.trim().split("\\s+")) {
      if (!name.isEmpty() && !CHROME_CLASSES.contains(name)) {
        classesInCode.add(name);
      }
    }
  }

  private static String selector(String className) {
    return "." + SELECTOR_SPECIAL_CHARS.matcher(className).replaceAll("\\\\$1");
  }

  private static String readJavaSources() throws IOException {
    try (final var files = Files.walk(SOURCES)) {
      return files
          .filter(p -> p.toString().endsWith(".java"))
          .map(TailwindCssCoverageTest::read)
          .collect(Collectors.joining("\n"));
    }
  }

  private static String read(Path path) {
    try {
      return Files.readString(path);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
