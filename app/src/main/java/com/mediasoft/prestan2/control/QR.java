package com.mediasoft.prestan2.control;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.util.Log;
import android.widget.ImageView;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;

/**
 * Created by Ezequiel on 10/2/2017.
 */

public class QR {

    public static int white = 0xFFFFFFFF;
    public static int black = 0xFF000000;
    public final static int WIDTH = 500;

    public QR(ImageView imgView){

        try
        {
            Bitmap bmp =  encodeAsBitmap("Probando QR");
            imgView.setImageBitmap(bmp);
        } catch (Exception e) {
            Log.e("Error", "" + e.getMessage());
            //e.printStackTrace();
        }

    }

    public static Bitmap encodeAsBitmap(String str) throws WriterException {
        BitMatrix result;
        Bitmap bitmap=null;
        try
        {
            result = new MultiFormatWriter().encode(str,
                    BarcodeFormat.QR_CODE, WIDTH, WIDTH, null);

            int w = result.getWidth();
            int h = result.getHeight();
            int[] pixels = new int[w * h];
            for (int y = 0; y < h; y++) {
                int offset = y * w;
                for (int x = 0; x < w; x++) {
                    pixels[offset + x] = result.get(x, y) ? black: Color.alpha(Color.TRANSPARENT);
                }
            }
            bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_4444);
            bitmap.setPixels(pixels, 0, 500, 0, 0, w, h);
        } catch (Exception e) {
            Log.e("ErrorPQR", "" + e.getMessage());
            return null;
        }
        return bitmap;
    }
}
