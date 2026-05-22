package utils;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import javax.swing.*;
import java.awt.image.BufferedImage;

public class QRUtils {
    public static ImageIcon generateQR(String data) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            // Increased matrix to 400x400 to support dense text histories without blurring!
            BitMatrix matrix = writer.encode(data, BarcodeFormat.QR_CODE, 400, 400);
            BufferedImage image = MatrixToImageWriter.toBufferedImage(matrix);
            return new ImageIcon(image);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
