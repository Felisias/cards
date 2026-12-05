package com.plag.cards;

import android.graphics.Bitmap;
import android.graphics.Color;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;

import java.util.EnumMap;
import java.util.Map;

public final class BarcodeUtils {
    private BarcodeUtils() { }

    public static String formatName(int mlKitFormat) {
        switch (mlKitFormat) {
            case 1: return "CODE_128";
            case 2: return "CODE_39";
            case 4: return "CODE_93";
            case 8: return "CODABAR";
            case 16: return "DATA_MATRIX";
            case 32: return "EAN_13";
            case 64: return "EAN_8";
            case 128: return "ITF";
            case 256: return "QR_CODE";
            case 512: return "UPC_A";
            case 1024: return "UPC_E";
            case 2048: return "PDF_417";
            case 4096: return "AZTEC";
            default: return "CODE_128";
        }
    }

    public static BarcodeFormat formatFromName(String name) {
        try {
            return BarcodeFormat.valueOf(name);
        } catch (Exception ignored) {
            return BarcodeFormat.CODE_128;
        }
    }

    public static Bitmap createBitmap(String value, String formatName, int width, int height) {
        BarcodeFormat format = formatFromName(formatName);
        if (format == BarcodeFormat.QR_CODE) {
            width = Math.min(width, height);
        }
        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.MARGIN, 2);
        try {
            BitMatrix matrix = new MultiFormatWriter().encode(value, format, width, height, hints);
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    bitmap.setPixel(x, y, matrix.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }
            return bitmap;
        } catch (Exception ignored) {
            return Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
        }
    }
}
