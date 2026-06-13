package qrcodeapi.controllers;

import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;
import qrcodeapi.services.QrImageService;

import org.springframework.web.bind.annotation.ExceptionHandler;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

@RestController()
@RequestMapping("/api")
public class ApiController {

    private final QrImageService qrImageService;

    public ApiController(QrImageService qrImageService) {
        this.qrImageService = qrImageService;
    }

    @GetMapping("/health")
    public ResponseEntity<Void> health() {
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @GetMapping("/qrcode")
    public ResponseEntity<byte[]> qrcode(
            @RequestParam(value = "contents", required = false) String contents,
            @RequestParam(value = "correction", defaultValue = "L") char correction,
            @RequestParam(value = "size", defaultValue = "250") int size,
            @RequestParam(value = "type", defaultValue = "png") String type
    ) {
        if (contents == null || contents.trim().isEmpty()) {
            throw new QrCodeException("Contents cannot be null or blank");
        }

        if (size < 150 || size > 350) {
            throw new QrCodeException("Image size must be between 150 and 350 pixels");
        }

        ErrorCorrectionLevel level = switch (correction) {
            case 'L' -> ErrorCorrectionLevel.L;
            case 'M' -> ErrorCorrectionLevel.M;
            case 'H' -> ErrorCorrectionLevel.H;
            case 'Q' -> ErrorCorrectionLevel.Q;
            default -> throw new QrCodeException("Permitted error correction levels are L, M, Q, H");
        };

        MediaType contentType = switch (type) {
            case "png" -> MediaType.IMAGE_PNG;
            case "jpeg" -> MediaType.IMAGE_JPEG;
            case "gif" -> MediaType.IMAGE_GIF;
            default -> throw new QrCodeException("Only png, jpeg and gif image types are supported");
        };


        BufferedImage bufferedImage = this.qrImageService.getImage(size, level, contents);

        try (var byteArrayOutputStream = new ByteArrayOutputStream()) {
            ImageIO.write(bufferedImage, type, byteArrayOutputStream);
            byte[] bytes = byteArrayOutputStream.toByteArray();
            return ResponseEntity
                    .ok()
                    .contentType(contentType)
                    .body(bytes);
        } catch (IOException e) {
            System.out.println("Error while generating QR code image: " + e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }

    @ExceptionHandler(QrCodeException.class)
    public ResponseEntity<ErrorResponse> handleQrCodeException(QrCodeException e) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(e.getMessage()));
    }

    public record ErrorResponse(String error) {
    }

    public static class QrCodeException extends RuntimeException {
        public QrCodeException(String message) {
            super(message);
        }
    }
}



