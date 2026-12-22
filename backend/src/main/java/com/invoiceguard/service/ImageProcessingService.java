package com.invoiceguard.service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.invoiceguard.dto.ProcessedDocument;
import com.invoiceguard.dto.ProcessedPage;
import com.invoiceguard.enums.DocumentType;
import com.invoiceguard.enums.PageProcessingMode;
import com.invoiceguard.exceptions.DocumentProcessingException;

@Service
public class ImageProcessingService {

    private final long maxImagePixels;

    public ImageProcessingService(

        @Value("${invoice.processing.max-image-pixels:12000000}")
        long maxImagePixels

    ) {

        this.maxImagePixels = maxImagePixels;
    }

    public ProcessedDocument process(Path filePath) {

        try (ImageInputStream input =
                ImageIO.createImageInputStream(
                        filePath.toFile())) {

            if (input == null) {

                throw new DocumentProcessingException(
                        "Unable to open invoice image");
            }

            Iterator<ImageReader> readers =
                    ImageIO.getImageReaders(input);

            if (!readers.hasNext()) {

                throw new DocumentProcessingException(
                        "Invalid invoice image");
            }

            ImageReader reader = readers.next();

            try {

                reader.setInput(input, true, true);

                int width = reader.getWidth(0);
                int height = reader.getHeight(0);

                long pixels = (long) width * height;

                if (width <= 0
                        || height <= 0
                        || pixels > maxImagePixels) {

                    throw new DocumentProcessingException(
                            "Image exceeds permitted dimensions");
                }

                BufferedImage image = reader.read(0);

                try (ByteArrayOutputStream output =
                        new ByteArrayOutputStream()) {

                    if (!ImageIO.write(image, "png", output)) {

                        throw new DocumentProcessingException(
                                "Unable to encode image");
                    }

                    ProcessedPage page =
                            new ProcessedPage(

                                1,
                                "",
                                output.toByteArray(),
                                "image/png",
                                PageProcessingMode.VISION
                            );

                    return new ProcessedDocument(

                        DocumentType.IMAGE,
                        1,
                        List.of(page)
                    );

                } finally {

                    image.flush();
                }

            } finally {

                reader.dispose();
            }

        } catch (IOException e) {

            throw new DocumentProcessingException(
                    "Unable to process invoice image",
                    e
            );
        }
    }
}