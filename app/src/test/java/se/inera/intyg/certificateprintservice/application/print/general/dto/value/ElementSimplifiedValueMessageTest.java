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
package se.inera.intyg.certificateprintservice.application.print.general.dto.value;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class ElementSimplifiedValueMessageTest {

  private final JsonMapper jsonMapper = JsonMapper.builder().build();

  @Test
  void shallReadMessageFromJson() {
    final var result =
        jsonMapper.readValue(
            """
            {"type": "MESSAGE", "text": "t", "level": "OBSERVE"}""",
            ElementSimplifiedValue.class);

    assertEquals(
        ElementSimplifiedValueMessage.builder()
            .text("t")
            .level(ElementSimplifiedMessageLevel.OBSERVE)
            .build(),
        result);
  }

  @Test
  void shallStillReadTextFromJson() {
    final var result =
        jsonMapper.readValue(
            """
            {"type": "TEXT", "text": "t"}""",
            ElementSimplifiedValue.class);

    assertEquals(ElementSimplifiedValueText.builder().text("t").build(), result);
  }
}
