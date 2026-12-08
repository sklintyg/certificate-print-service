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
package se.inera.intyg.certificateprintservice.playwright.certificate;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import se.inera.intyg.certificateprintservice.pdfgenerator.api.general.model.Question;
import se.inera.intyg.certificateprintservice.pdfgenerator.api.general.model.value.ElementValueTable;
import se.inera.intyg.certificateprintservice.pdfgenerator.api.general.model.value.ElementValueText;

class ElementQuestionConverterTest {

  private static final String QUESTION_BLOCK_CLASS = "break-inside-avoid";

  @Test
  void shouldReturnHtmlForQuestionWithoutSubQuestions() {
    final var result =
        QuestionConverter.question(
            Question.builder()
                .id("ID")
                .name("Name Question")
                .value(ElementValueText.builder().text("Example text for value").build())
                .subQuestions(Collections.emptyList())
                .build(),
            false);

    assertEquals(
        """
            [<div class="break-inside-avoid">
             <h3 class="text-sm font-bold pt-[1mm] px-[5mm]">Name Question</h3>
             <p class="text-sm italic px-[5mm]">Example text for value</p>
            </div>]""",
        result.toString());
  }

  @Test
  void shouldReturnHtmlForQuestionWithSubQuestions() {
    final var result =
        QuestionConverter.question(
            Question.builder()
                .id("ID")
                .name("Name Question")
                .value(ElementValueText.builder().text("Example text for value").build())
                .subQuestions(
                    List.of(
                        Question.builder()
                            .id("ID 2")
                            .name("Name Question 2")
                            .value(
                                ElementValueText.builder().text("Example text for value 2").build())
                            .subQuestions(Collections.emptyList())
                            .build()))
                .build(),
            true);

    assertEquals(
        """
            [<div class="break-inside-avoid">
             <h3 class="text-sm font-bold pt-[1mm] px-[5mm] text-neutral-600">Name Question</h3>
             <p class="text-sm italic px-[5mm]">Example text for value</p>
            </div>, <div class="break-inside-avoid">
             <h3 class="text-sm font-bold pt-[1mm] px-[5mm] text-neutral-600">Name Question 2</h3>
             <p class="text-sm italic px-[5mm]">Example text for value 2</p>
            </div>]""",
        result.toString());
  }

  @Test
  void shouldReturnHtmlForQuestionAndQuestionNameAsEmptyString() {
    final var result =
        QuestionConverter.question(
            Question.builder()
                .id("ID")
                .value(ElementValueText.builder().text("Example text for value").build())
                .subQuestions(Collections.emptyList())
                .build(),
            false);

    assertEquals(
        """
            [<div class="break-inside-avoid">
             <h3 class="text-sm font-bold pt-[1mm] px-[5mm]"></h3>
             <p class="text-sm italic px-[5mm]">Example text for value</p>
            </div>]""",
        result.toString());
  }

  @Test
  void shouldWrapSubQuestionInItsOwnBlockBesideTheParentBlock() {
    final var result =
        QuestionConverter.question(
            Question.builder()
                .id("ID")
                .name("Name Question")
                .value(ElementValueText.builder().text("Example text for value").build())
                .subQuestions(
                    List.of(
                        Question.builder()
                            .id("ID 2")
                            .name("Name Sub Question")
                            .value(ElementValueText.builder().text("Example sub value").build())
                            .subQuestions(Collections.emptyList())
                            .build()))
                .build(),
            false);

    assertAll(
        () -> assertEquals(2, result.size(), "Number of question blocks"),
        () -> assertEquals(QUESTION_BLOCK_CLASS, result.get(0).className(), "Parent block class"),
        () -> assertEquals(2, result.get(0).childrenSize(), "Parent block children"),
        () -> assertEquals("Name Question", result.get(0).child(0).text(), "Parent heading"),
        () -> assertEquals(QUESTION_BLOCK_CLASS, result.get(1).className(), "Sub block class"),
        () -> assertEquals(2, result.get(1).childrenSize(), "Sub block children"),
        () -> assertEquals("Name Sub Question", result.get(1).child(0).text(), "Sub heading"));
  }

  @Test
  void shouldWrapTableValueTogetherWithItsHeading() {
    final var result =
        QuestionConverter.question(
            Question.builder()
                .id("ID")
                .name("Name Question")
                .value(
                    ElementValueTable.builder()
                        .headings(List.of("H1", "H2"))
                        .values(List.of(List.of("D1", "D2"), List.of("D11", "D21")))
                        .build())
                .subQuestions(Collections.emptyList())
                .build(),
            false);

    assertAll(
        () -> assertEquals(1, result.size(), "Number of question blocks"),
        () -> assertEquals(QUESTION_BLOCK_CLASS, result.get(0).className(), "Block class"),
        () -> assertEquals("h3", result.get(0).child(0).tagName(), "Heading tag"),
        () -> assertEquals("table", result.get(0).child(1).tagName(), "Value tag"));
  }
}
