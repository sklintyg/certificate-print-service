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
package se.inera.intyg.certificateprintservice.playwright.document;

import static java.util.Objects.requireNonNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static se.inera.intyg.certificateprintservice.playwright.document.Constants.CONTENT;
import static se.inera.intyg.certificateprintservice.playwright.document.Constants.STYLE;
import static se.inera.intyg.certificateprintservice.playwright.document.Constants.TITLE;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import org.jsoup.Jsoup;
import org.jsoup.parser.Parser;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

@ExtendWith(MockitoExtension.class)
class DocumentTest {

  private static final String TAILWIND_CSS = ".a > .b { color: red; }";
  private static final String CERTIFICATE_NAME = "certificateName";
  private static final String CERTIFICATE_TYPE = "certificateType";
  private static final String CERTIFICATE_VERSION = "certificateVersion";
  private static final String TEST_TEMPLATE_FILENAME = "testCertificateTemplate.html";
  private static final int HEADER_HEIGHT = 77;

  private final Document.DocumentBuilder documentBuilder =
      Document.builder()
          .content(
              Content.builder()
                  .issuerName("issuerName")
                  .issuingUnit("issuingUnit")
                  .issuingUnitInfo(List.of("address", "zipCode", "city"))
                  .certificateName(CERTIFICATE_NAME)
                  .description("description")
                  .categories(Collections.emptyList())
                  .isDraft(true)
                  .build())
          .certificateName(CERTIFICATE_NAME)
          .certificateType(CERTIFICATE_TYPE)
          .certificateVersion(CERTIFICATE_VERSION)
          .tailwindCss(TAILWIND_CSS);

  private static final Resource template = new ClassPathResource(TEST_TEMPLATE_FILENAME);
  private static org.jsoup.nodes.Document jsoupDocument;
  private Document document;

  @BeforeAll
  static void init() throws IOException {
    jsoupDocument =
        Jsoup.parse(
            template.getInputStream(), StandardCharsets.UTF_8.name(), "", Parser.xmlParser());
  }

  @Nested
  class Draft {

    @BeforeEach
    void setupDocument() {
      document = documentBuilder.isDraft(true).build();
    }

    @Test
    void shouldSetPageStyle() throws IOException {
      final var elementBefore = jsoupDocument.getElementById(STYLE);
      final var elementAfter = document.build(template, HEADER_HEIGHT).getElementById(STYLE);
      assertEquals("", requireNonNull(elementBefore).text());
      assertEquals(
          "@page { margin: calc(%spx + 16mm) 20mm 39mm 20mm; }".formatted(HEADER_HEIGHT),
          requireNonNull(elementAfter).text());
    }

    @Test
    void shouldSetContent() throws IOException {
      final var elementBefore = jsoupDocument.getElementById(CONTENT);
      final var elementAfter = document.build(template, HEADER_HEIGHT).getElementById(CONTENT);
      assertEquals(0, requireNonNull(elementBefore).children().size());
      assertNotEquals(0, requireNonNull(elementAfter).children().size());
    }

    @Test
    void shouldSetTitle() throws IOException {
      final var elementBefore = jsoupDocument.getElementById(TITLE);
      final var elementAfter = document.build(template, HEADER_HEIGHT).getElementById(TITLE);
      assertEquals("", requireNonNull(elementBefore).text());
      assertEquals(
          "%s (%s v%s)".formatted(CERTIFICATE_NAME, CERTIFICATE_TYPE, CERTIFICATE_VERSION),
          requireNonNull(elementAfter).text());
    }

    @Test
    void shouldSetTailwindStyle() throws IOException {
      final var elementBefore = jsoupDocument.getElementById(STYLE);
      final var elementAfter = document.build(template, HEADER_HEIGHT).getElementById(STYLE);
      assertFalse(requireNonNull(elementBefore).data().contains(TAILWIND_CSS));
      assertTrue(requireNonNull(elementAfter).data().contains(TAILWIND_CSS));
    }

    @Test
    void shouldNotEscapeTailwindStyle() throws IOException {
      assertTrue(document.build(template, HEADER_HEIGHT).html().contains(TAILWIND_CSS));
    }
  }

  @Nested
  class Signed {

    @BeforeEach
    void setupDocument() {
      document = documentBuilder.isDraft(false).build();
    }

    @Test
    void shouldSetPageStyle() throws IOException {
      final var elementBefore = jsoupDocument.getElementById(STYLE);
      final var elementAfter = document.build(template, HEADER_HEIGHT).getElementById(STYLE);
      assertEquals("", requireNonNull(elementBefore).text());
      assertEquals(
          "@page { margin: calc(%spx + 16mm) 20mm 39mm 20mm; }".formatted(HEADER_HEIGHT),
          requireNonNull(elementAfter).text());
    }

    @Test
    void shouldSetContent() throws IOException {
      final var elementBefore = jsoupDocument.getElementById(CONTENT);
      final var elementAfter = document.build(template, HEADER_HEIGHT).getElementById(CONTENT);
      assertEquals(0, requireNonNull(elementBefore).children().size());
      assertNotEquals(0, requireNonNull(elementAfter).children().size());
    }

    @Test
    void shouldSetTitle() throws IOException {
      final var elementBefore = jsoupDocument.getElementById(TITLE);
      final var elementAfter = document.build(template, HEADER_HEIGHT).getElementById(TITLE);
      assertEquals("", requireNonNull(elementBefore).text());
      assertEquals(
          "%s (%s v%s)".formatted(CERTIFICATE_NAME, CERTIFICATE_TYPE, CERTIFICATE_VERSION),
          requireNonNull(elementAfter).text());
    }

    @Test
    void shouldSetTailwindStyle() throws IOException {
      final var elementBefore = jsoupDocument.getElementById(STYLE);
      final var elementAfter = document.build(template, HEADER_HEIGHT).getElementById(STYLE);
      assertFalse(requireNonNull(elementBefore).data().contains(TAILWIND_CSS));
      assertTrue(requireNonNull(elementAfter).data().contains(TAILWIND_CSS));
    }

    @Test
    void shouldNotEscapeTailwindStyle() throws IOException {
      assertTrue(document.build(template, HEADER_HEIGHT).html().contains(TAILWIND_CSS));
    }
  }
}
