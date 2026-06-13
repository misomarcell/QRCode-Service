package qrcodeapi.services;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.springframework.stereotype.Service;
import qrcodeapi.controllers.ApiController;

import java.awt.image.BufferedImage;
import java.util.Map;

@Service
public class QrImageService {

    QRCodeWriter writer = new QRCodeWriter();

    public BufferedImage getImage(int size, ErrorCorrectionLevel level, String data) {
        try {
            Map<EncodeHintType, ?> hints = Map.of(EncodeHintType.ERROR_CORRECTION, level);
            BitMatrix bitMatrix = writer.encode(data, BarcodeFormat.QR_CODE, size, size, hints);

            return MatrixToImageWriter.toBufferedImage(bitMatrix);
        } catch (WriterException e) {
            throw new ApiController.QrCodeException(e.getMessage());
        }
    }
}
