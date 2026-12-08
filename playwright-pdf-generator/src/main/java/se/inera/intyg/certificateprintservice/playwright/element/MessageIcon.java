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

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import se.inera.intyg.certificateprintservice.pdfgenerator.api.general.model.value.MessageLevel;

/**
 * The icon a message box shows beside its text, the same icon Webcert's alert shows for the level.
 * The glyphs are the {@code information} and {@code attention} glyphs of the Inera Design System
 * icon font ({@code @inera/ids-design} 9.6.1, {@code global/icons/Inera-Design-Icons.svg}), copied
 * verbatim in font units: 1024 to the em, y pointing up, ascent 960.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class MessageIcon {

  private static final String INFORMATION_GLYPH =
      "M512.499 503.45c14.139 0 25.6-11.461 25.6-25.6v-209.050c0-14.139-11.461-25.6-25.6-25.6s-25.6 11.461-25.6 25.6v209.050c0 14.139 11.461 25.6 25.6 25.6zM512.499 642.15c17.667 0 31.99-14.336 32-32 0-17.674-14.326-32-32-32h-0.448c-17.674 0-32 14.328-32 32 0.008 17.664 14.333 31.997 32 32h0.448zM512 908.8c254.492 0 460.8-206.308 460.8-460.8s-206.308-460.8-460.8-460.8c-254.492 0-460.8 206.308-460.8 460.8s206.308 460.8 460.8 460.8zM512 857.6c-226.217 0-409.6-183.383-409.6-409.6s183.383-409.6 409.6-409.6c226.217 0 409.6 183.383 409.6 409.6s-183.383 409.6-409.6 409.6z";

  private static final String ATTENTION_GLYPH =
      "M512.451 288c17.669-0.005 32-14.328 32-32s-14.331-31.995-32-32h-0.451c-17.672 0-32 14.326-32 32s14.328 32 32 32h0.451zM512 622.95c14.131-0.003 25.592-11.471 25.6-25.6v-209.050c0-14.136-11.464-25.597-25.6-25.6-14.139 0-25.6 11.461-25.6 25.6v209.050c0.008 14.131 11.466 25.6 25.6 25.6zM512 893.45c18.368 0 35.333-9.856 44.449-25.8l409.6-716.799c9.055-15.844 9.006-35.318-0.148-51.1-9.162-15.785-26.048-25.5-44.301-25.5h-819.2c-18.247 0.003-35.141 9.718-44.3 25.5-9.149 15.782-9.201 35.259-0.15 51.1l409.601 716.799 3.75 5.7c9.603 12.569 24.627 20.097 40.699 20.1zM102.4 125.45h819.2l-409.6 716.8-409.6-716.8z";

  // The transform flips the font's y-up glyph into the SVG's y-down viewport.
  private static final String SVG =
      "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 1024 1024\">"
          + "<path fill=\"%s\" transform=\"matrix(1 0 0 -1 0 960)\" d=\"%s\"/></svg>";

  private static final String DATA_URI_PREFIX = "data:image/svg+xml;base64,";

  public static String dataUri(MessageLevel level) {
    final var svg =
        switch (level) {
          case INFO -> SVG.formatted("#1775d3", INFORMATION_GLYPH);
          case OBSERVE -> SVG.formatted("#bd7100", ATTENTION_GLYPH);
        };
    return DATA_URI_PREFIX
        + Base64.getEncoder().encodeToString(svg.getBytes(StandardCharsets.UTF_8));
  }
}
