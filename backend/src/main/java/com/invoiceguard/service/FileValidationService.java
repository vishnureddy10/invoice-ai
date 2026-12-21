package com.invoiceguard.service;

import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.invoiceguard.enums.InvoiceFileType;
import com.invoiceguard.exceptions.InvalidFileException;
import com.invoiceguard.exceptions.UnsupportedFileTypeException;

@Service
public class FileValidationService {

    private static final long MAX_FILE_SIZE =
            10 * 1024 * 1024;

    public void validateMetadata(MultipartFile file) {

        if (file == null || file.isEmpty()) {

            throw new InvalidFileException(
                    "Invoice file cannot be empty");
        }

        if (file.getSize() > MAX_FILE_SIZE) {

            throw new InvalidFileException(
                    "File size must not exceed 10 MB");
        }

        String filename = file.getOriginalFilename();

        if (filename == null || filename.isBlank()) {

            throw new InvalidFileException(
                    "Filename is missing");
        }

        if (filename.length() > 255) {

            throw new InvalidFileException(
                    "Filename is too long");
        }

        if (filename.contains("/")
                || filename.contains("\\")
                || filename.chars()
                           .anyMatch(Character::isISOControl)) {

            throw new InvalidFileException(
                    "Invalid filename");
        }
    }

    public InvoiceFileType validateContent(
            String filename,
            byte[] content) {

        InvoiceFileType detectedType =
                detectFileType(content);

        String lowerName =
                filename.toLowerCase(Locale.ROOT);

        boolean validExtension = switch (detectedType) {

            case PDF -> lowerName.endsWith(".pdf");

            case PNG -> lowerName.endsWith(".png");

            case JPEG -> lowerName.endsWith(".jpg")
                      || lowerName.endsWith(".jpeg");
        };

        if (!validExtension) {

            throw new UnsupportedFileTypeException(
                    "File extension does not match "
                    + "the actual file content");
        }

        return detectedType;
    }

    private InvoiceFileType detectFileType(byte[] data) {

        if (startsWith(data,
                new byte[]{0x25, 0x50, 0x44, 0x46, 0x2D})) {

            return InvoiceFileType.PDF;
        }

        if (startsWith(data,
                new byte[]{
                    (byte) 0x89, 0x50, 0x4E, 0x47,
                    0x0D, 0x0A, 0x1A, 0x0A
                })) {

            return InvoiceFileType.PNG;
        }

        if (startsWith(data,
                new byte[]{
                    (byte) 0xFF,
                    (byte) 0xD8,
                    (byte) 0xFF
                })) {

            return InvoiceFileType.JPEG;
        }

        throw new UnsupportedFileTypeException(
                "Only PDF, PNG and JPEG files are supported");
    }

    private boolean startsWith(
            byte[] data,
            byte[] signature) {

        if (data == null || data.length < signature.length) {
            return false;
        }

        for (int i = 0; i < signature.length; i++) {

            if (data[i] != signature[i]) {
                return false;
            }
        }

        return true;
    }
}