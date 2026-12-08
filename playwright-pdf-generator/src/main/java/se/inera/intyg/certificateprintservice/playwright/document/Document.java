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

import static se.inera.intyg.certificateprintservice.playwright.document.Constants.CONTENT;
import static se.inera.intyg.certificateprintservice.playwright.document.Constants.STYLE;
import static se.inera.intyg.certificateprintservice.playwright.document.Constants.TITLE;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.jsoup.Jsoup;
import org.jsoup.nodes.DataNode;
import org.jsoup.nodes.Element;
import org.jsoup.parser.Parser;
import org.springframework.core.io.Resource;

@Builder
@Getter
@EqualsAndHashCode
public class Document {

  Content content;
  String certificateName;
  String certificateType;
  String certificateVersion;
  String tailwindCss;
  boolean isDraft;

  public org.jsoup.nodes.Document build(Resource template, int headerHeight) throws IOException {
    final var document = document(template);
    setTailwindStyle(document);
    setPageStyle(document, headerHeight);
    setTitle(document);
    getElement(document, CONTENT).appendChild(content.create());
    return document;
  }

  private Element getElement(org.jsoup.nodes.Document document, String name) {
    return Objects.requireNonNull(document.getElementById(name));
  }

  private void setPageStyle(org.jsoup.nodes.Document document, int headerHeight) {
    final var style =
        """
        @page {
          margin: calc(%spx + 16mm) 20mm 39mm 20mm;
        }"""
            .formatted(headerHeight);
    Objects.requireNonNull(document.getElementById(STYLE)).append(style);
  }

  private void setTitle(org.jsoup.nodes.Document document) {
    final var titleElement = getElement(document, TITLE);
    final var title = "%s (%s v%s)".formatted(certificateName, certificateType, certificateVersion);
    titleElement.appendText(title);
  }

  private org.jsoup.nodes.Document document(Resource template) throws IOException {
    return Jsoup.parse(
        template.getInputStream(), StandardCharsets.UTF_8.name(), "", Parser.xmlParser());
  }

  // Before the template's own CSS, so the template's rules win over Tailwind's at equal
  // specificity.
  private void setTailwindStyle(org.jsoup.nodes.Document document) {
    getElement(document, STYLE).prependChild(new DataNode(tailwindCss));
  }
}
