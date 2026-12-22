package com.invoiceguard.service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.invoiceguard.dto.ProcessedDocument;
import com.invoiceguard.dto.ProcessedPage;
import com.invoiceguard.enums.DocumentType;
import com.invoiceguard.enums.PageProcessingMode;
import com.invoiceguard.exceptions.DocumentProcessingException;

@Service
public class PdfProcessingService {

    private final int maxPages;
    private final int renderDpi;
    private final long maxImagePixels;
    private final int minTextCharacters;

    public PdfProcessingService(

        @Value("${invoice.processing.max-pages:10}")
        int maxPages,

        @Value("${invoice.processing.render-dpi:150}")
        int renderDpi,

        @Value("${invoice.processing.max-image-pixels:12000000}")
        long maxImagePixels,

        @Value("${invoice.processing.min-text-characters:50}")
        int minTextCharacters

    ) {

        this.maxPages = maxPages;
        this.renderDpi = renderDpi;
        this.maxImagePixels = maxImagePixels;
        this.minTextCharacters = minTextCharacters;
    }

    public ProcessedDocument process(Path filePath) {

        try (PDDocument document =
                Loader.loadPDF(filePath.toFile())) {

            validateDocument(document);

            PDFTextStripper stripper =
                    new PDFTextStripper();

            stripper.setSortByPosition(true);

            PDFRenderer renderer =
                    new PDFRenderer(document);

            renderer.setSubsamplingAllowed(true);

            List<ProcessedPage> pages =
                    new ArrayList<>();

            for (int index = 0;
                    index < document.getNumberOfPages();
                    index++) {

                int pageNumber = index + 1;

                stripper.setStartPage(pageNumber);
                stripper.setEndPage(pageNumber);

                String text =
                        stripper.getText(document).strip();

                if (requiresVision(text)) {

                    validatePageDimensions(
                            document.getPage(index));

                    byte[] imageBytes =
                            renderPage(renderer, index);

                    pages.add(new ProcessedPage(

                        pageNumber,
                        text,
                        imageBytes,
                        "image/png",
                        PageProcessingMode.VISION
                    ));

                } else {

                    pages.add(new ProcessedPage(

                        pageNumber,
                        text,
                        null,
                        null,
                        PageProcessingMode.TEXT
                    ));
                }
            }

            return new ProcessedDocument(

                classifyDocument(pages),
                document.getNumberOfPages(),
                List.copyOf(pages)
            );

        } catch (InvalidPasswordException e) {

            throw new DocumentProcessingException(
                    "Password-protected PDF is not supported",
                    e
            );

        } catch (IOException e) {

            throw new DocumentProcessingException(
                    "Unable to process PDF document",
                    e
            );
        }
    }

    private void validateDocument(PDDocument document) {

        if (document.isEncrypted()) {

            throw new DocumentProcessingException(
                    "Encrypted PDFs are not supported");
        }

        int pageCount = document.getNumberOfPages();

        if (pageCount == 0 || pageCount > maxPages) {

            throw new DocumentProcessingException(
                    "Invalid PDF page count");
        }
    }

    private boolean requiresVision(String text) {

        long characters = text.codePoints()

                .filter(Character::isLetterOrDigit)

                .count();

        return characters < minTextCharacters;
    }

    private void validatePageDimensions(PDPage page) {

        PDRectangle cropBox = page.getCropBox();

        double width = Math.ceil(
                cropBox.getWidth() * renderDpi / 72.0);

        double height = Math.ceil(
                cropBox.getHeight() * renderDpi / 72.0);

        if (!Double.isFinite(width)
                || !Double.isFinite(height)
                || width <= 0
                || height <= 0
                || width * height > maxImagePixels) {

            throw new DocumentProcessingException(
                    "PDF page exceeds image dimension limits");
        }
    }

    private byte[] renderPage(
            PDFRenderer renderer,
            int pageIndex) throws IOException {

        BufferedImage image =
                renderer.renderImageWithDPI(

                    pageIndex,
                    renderDpi,
                    ImageType.RGB
                );

        try (ByteArrayOutputStream output =
                new ByteArrayOutputStream()) {

            if (!ImageIO.write(image, "png", output)) {

                throw new DocumentProcessingException(
                        "Unable to encode PDF page");
            }

            return output.toByteArray();

        } finally {

            image.flush();
        }
    }

    private DocumentType classifyDocument(
            List<ProcessedPage> pages) {

        long visionPages = pages.stream()

                .filter(page ->
                    page.processingMode()
                        == PageProcessingMode.VISION)

                .count();

        if (visionPages == 0) {

            return DocumentType.DIGITAL_PDF;
        }

        if (visionPages == pages.size()) {

            return DocumentType.SCANNED_PDF;
        }

        return DocumentType.MIXED_PDF;
    }
}