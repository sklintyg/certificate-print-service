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
package se.inera.intyg.certificateprintservice.playwright.element;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.regex.Pattern;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import se.inera.intyg.certificateprintservice.pdfgenerator.api.general.model.value.MessageLevel;

class MessageIconTest {

  private static final String DATA_URI_PREFIX = "data:image/svg+xml;base64,";

  @ParameterizedTest
  @CsvSource({
    "INFO, #1775d3, M512.499 503.45, 409.6-409.6 409.6z, M512.451 288c17.669",
    "OBSERVE, #bd7100, M512.451 288c17.669, 716.8-409.6-716.8z, M512.499 503.45"
  })
  void shallDrawLevelGlyphInLevelColour(
      MessageLevel level,
      String colour,
      String glyphStart,
      String glyphEnd,
      String otherGlyphStart) {
    final var dataUri = MessageIcon.dataUri(level);
    final var svg =
        new String(
            Base64.getDecoder().decode(dataUri.substring(DATA_URI_PREFIX.length())),
            StandardCharsets.UTF_8);

    assertAll(
        () -> assertTrue(dataUri.startsWith(DATA_URI_PREFIX), dataUri),
        () -> assertTrue(svg.startsWith("<svg xmlns=\"http://www.w3.org/2000/svg\""), svg),
        () -> assertTrue(svg.contains("fill=\"" + colour + "\""), svg),
        () ->
            assertTrue(
                Pattern.compile(
                        "d=\""
                            + Pattern.quote(glyphStart)
                            + "[^\"]*"
                            + Pattern.quote(glyphEnd)
                            + "\"")
                    .matcher(svg)
                    .find(),
                svg),
        () -> assertFalse(svg.contains(otherGlyphStart), svg));
  }
}
