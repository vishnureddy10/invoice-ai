package com.invoiceguard.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.invoiceguard.enums.InvoiceFileType;
import com.invoiceguard.exceptions.FileStorageException;

import jakarta.annotation.PostConstruct;

@Service
public class FileStorageService {

    private final Path storageDirectory;

    public FileStorageService(
            @Value("${invoice.storage.directory}")
            String directory) {

        this.storageDirectory = Paths.get(directory)
                .toAbsolutePath()
                .normalize();
    }

    @PostConstruct
    public void initializeStorage() {

        try {

            Files.createDirectories(storageDirectory);

        } catch (IOException e) {

            throw new FileStorageException(
                    "Could not initialize invoice storage", e);
        }
    }

    public String store(
            byte[] content,
            InvoiceFileType fileType) {

        String generatedFilename =
                UUID.randomUUID().toString()
                + "."
                + fileType.getExtension();

        Path destination = storageDirectory
                .resolve(generatedFilename)
                .normalize();

        try {

            Files.write(
                    destination,
                    content,
                    StandardOpenOption.CREATE_NEW,
                    StandardOpenOption.WRITE
            );

            return generatedFilename;

        } catch (IOException e) {

            throw new FileStorageException(
                    "Could not store invoice file", e);
        }
    }

    public void delete(String storedFilename) {

        Path destination = storageDirectory
                .resolve(storedFilename)
                .normalize();

        if (!storageDirectory.equals(
                destination.getParent())) {

            throw new IllegalArgumentException(
                    "Invalid storage path");
        }

        try {

            Files.deleteIfExists(destination);

        } catch (IOException e) {

            throw new FileStorageException(
                    "Could not delete stored file", e);
        }
    }
    
    public Path getFilePath(String storedFilename) {

        Path destination = storageDirectory
                .resolve(storedFilename)
                .normalize();

        if (!storageDirectory.equals(
                destination.getParent())) {

            throw new IllegalArgumentException(
                    "Invalid storage path");
        }

        if (!Files.isRegularFile(
                destination,
                java.nio.file.LinkOption.NOFOLLOW_LINKS)) {

            throw new FileStorageException(

                "Stored invoice file is missing",

                new java.io.FileNotFoundException()
            );
        }

        return destination;
    }
}