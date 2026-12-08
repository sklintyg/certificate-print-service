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
package se.inera.intyg.certificateprintservice.playwright.converters;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static se.inera.intyg.certificateprintservice.playwright.document.Constants.HEADER;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import se.inera.intyg.certificateprintservice.pdfgenerator.api.general.model.GeneralPrintText;
import se.inera.intyg.certificateprintservice.pdfgenerator.api.general.model.Metadata;
import se.inera.intyg.certificateprintservice.playwright.document.LeftMarginInfo;
import se.inera.intyg.certificateprintservice.playwright.document.RightMarginInfo;
import se.inera.intyg.certificateprintservice.playwright.document.Watermark;

@ExtendWith(MockitoExtension.class)
class HeaderConverterTest {

  @Mock private LeftMarginInfoConverter leftMarginInfoConverter;
  @Mock private RightMarginInfoConverter rightMarginInfoConverter;

  @InjectMocks private HeaderConverter headerConverter;

  private static final String CERTIFICATE_NAME = "certificateName";
  private static final String TYPE_ID = "typeId";
  private static final String VERSION = "version";
  private static final String PERSON_ID = "personId";
  private static final String RECIPIENT_NAME = "recipientName";
  private static final String SIGNING_DATE = "2025-01-18";
  private static final String SENT_DATE = "2025-01-18";
  private static final byte[] RECIPIENT_LOGO = "recipientLogo".getBytes();
  private static final LeftMarginInfo LEFT_MARGIN_INFO = LeftMarginInfo.builder().build();
  private static final RightMarginInfo RIGHT_MARGIN_INFO = RightMarginInfo.builder().build();
  private static final Watermark WATERMARK = Watermark.builder().build();
  private static final int HEADER_HEIGHT = 77;
  private static final String LOCKED_DRAFT_WATERMARK_TEXT = "LÅST UTKAST";

  private static final Metadata METADATA =
      Metadata.builder()
          .name(CERTIFICATE_NAME)
          .version(VERSION)
          .typeId(TYPE_ID)
          .personId(PERSON_ID)
          .recipientLogo(RECIPIENT_LOGO)
          .recipientName(RECIPIENT_NAME)
          .signingDate(SIGNING_DATE)
          .sentDate(SENT_DATE)
          .generalPrintText(
              GeneralPrintText.builder()
                  .leftMarginInfoText("leftMarginInfoText")
                  .draftAlertInfoText("draftAlertInfoText")
                  .build())
          .build();

  @Test
  void shouldSetName() {
    final var response = headerConverter.convert(METADATA);
    assertEquals(CERTIFICATE_NAME, response.getCertificateName());
  }

  @Test
  void shouldSetVersion() {
    final var response = headerConverter.convert(METADATA);
    assertEquals(VERSION, response.getCertificateVersion());
  }

  @Test
  void shouldSetTypeId() {
    final var response = headerConverter.convert(METADATA);
    assertEquals(TYPE_ID, response.getCertificateType());
  }

  @Test
  void shouldSetPersonId() {
    final var response = headerConverter.convert(METADATA);
    assertEquals(PERSON_ID, response.getPersonId());
  }

  @Test
  void shouldSetRecipientLogo() {
    final var response = headerConverter.convert(METADATA);
    assertEquals(RECIPIENT_LOGO, response.getRecipientLogo());
  }

  @Test
  void shouldSetRecipientName() {
    final var response = headerConverter.convert(METADATA);
    assertEquals(RECIPIENT_NAME, response.getRecipientName());
  }

  @Test
  void shouldSetLeftMarginInfo() {
    when(leftMarginInfoConverter.convert(METADATA)).thenReturn(LEFT_MARGIN_INFO);
    final var response = headerConverter.convert(METADATA);
    assertEquals(LEFT_MARGIN_INFO, response.getLeftMarginInfo());
  }

  @Test
  void shouldSetRightMarginInfo() {
    when(rightMarginInfoConverter.convert(METADATA)).thenReturn(RIGHT_MARGIN_INFO);
    final var response = headerConverter.convert(METADATA);
    assertEquals(RIGHT_MARGIN_INFO, response.getRightMarginInfo());
  }

  @Test
  void shouldSetWatermark() {
    final var response = headerConverter.convert(METADATA);
    assertEquals(WATERMARK, response.getWatermark());
  }

  @Test
  void shouldSetIsDraft() {
    final var response = headerConverter.convert(METADATA);
    assertFalse(response.isDraft());
  }

  @Test
  void shouldSetIsSent() {
    final var response = headerConverter.convert(METADATA);
    assertTrue(response.isSent());
  }

  @Test
  void shouldSetIsRevokedFalseByDefault() {
    final var response = headerConverter.convert(METADATA);
    assertFalse(response.isRevoked());
  }

  @Nested
  class Revoked {

    private final Metadata revokedMetadata =
        Metadata.builder()
            .name(CERTIFICATE_NAME)
            .version(VERSION)
            .typeId(TYPE_ID)
            .personId(PERSON_ID)
            .recipientLogo(RECIPIENT_LOGO)
            .recipientName(RECIPIENT_NAME)
            .signingDate(SIGNING_DATE)
            .sentDate(SENT_DATE)
            .revoked(true)
            .build();

    @Test
    void shouldSetIsRevoked() {
      final var response = headerConverter.convert(revokedMetadata);
      assertTrue(response.isRevoked());
    }

    @Test
    void shouldSetWatermarkTextToMakuleratWhenRevoked() {
      final var response = headerConverter.convert(revokedMetadata);
      assertEquals("MAKULERAT", response.getWatermark().getWatermarkText());
    }

    @Test
    void shouldSetWatermarkTextToMakuleratWhenRevokedAndWatermarkTextIsSet() {
      final var revokedWithWatermarkText =
          Metadata.builder().revoked(true).watermarkText(LOCKED_DRAFT_WATERMARK_TEXT).build();
      final var response = headerConverter.convert(revokedWithWatermarkText);
      assertEquals("MAKULERAT", response.getWatermark().getWatermarkText());
    }
  }

  @Nested
  class WatermarkText {

    @Test
    void shouldSetWatermarkTextFromMetadataWhenDraft() {
      final var draft = Metadata.builder().watermarkText(LOCKED_DRAFT_WATERMARK_TEXT).build();
      final var response = headerConverter.convert(draft);
      assertEquals(LOCKED_DRAFT_WATERMARK_TEXT, response.getWatermark().getWatermarkText());
    }

    @Test
    void shouldSetWatermarkTextToUtkastWhenWatermarkTextIsBlank() {
      final var draft = Metadata.builder().watermarkText(" ").build();
      final var response = headerConverter.convert(draft);
      assertEquals("UTKAST", response.getWatermark().getWatermarkText());
    }
  }

  @Nested
  class HeaderHeight {

    @Test
    void shouldSetHeaderHeight() {
      final var page = mock(Page.class);
      final var locator = mock(Locator.class);
      when(page.getByTitle(anyString())).thenReturn(locator);
      when(locator.evaluate("node => node.offsetHeight")).thenReturn(HEADER_HEIGHT);
      final var headerHeight = headerConverter.headerHeight(page, HEADER);
      assertEquals(HEADER_HEIGHT, headerHeight);
    }
  }
}
