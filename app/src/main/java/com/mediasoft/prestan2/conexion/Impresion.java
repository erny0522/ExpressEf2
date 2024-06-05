package com.mediasoft.prestan2.conexion;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.os.AsyncTask;
import android.os.Build;
import android.util.Log;
import android.widget.ImageView;
import android.widget.LinearLayout;
import com.mediasoft.prestan2.MainActivity;
import java.io.File;
import java.io.FileOutputStream;
import com.mediasoft.prestan2.control.ImagenesAimprimir;
import com.mediasoft.prestan2.impresora.Impresora;


/**
 * Created by Ezequiel on 1/10/2016.
 */
public class Impresion extends AsyncTask<Void, Void, Void> {

    private String ubicacion = "/mnt/sdcard/prestan2";
    private Impresora impresora;
    private static Bluetooth bluetooth;
    public Bitmap bm = null;
    private ImageView imgLogo;
    private ImageView imgQR;
    private String factura;
    private LinearLayout lyoutLogo;
    private LinearLayout lyoutQR;
    private boolean printLogo;
    private boolean printQR;
    private MainActivity main;

    public Impresion(Bluetooth bluetooth){
        this.bluetooth = bluetooth;
    }

    @Override
    protected Void doInBackground(Void... params) {
        ubicacion = MainActivity.getMain().getFilesDir() + "/prestan2";
        impresora = new Impresora();
        byte[] byLogo = null;
        byte[] byT = "\t".getBytes();

        if(Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP){
            ImagenesAimprimir.setPrintQR(false);
            ImagenesAimprimir.setPrintLogo(false);
        }
        if(ImagenesAimprimir.isPrintLogo()){
            try{
                lyoutLogo.setDrawingCacheEnabled(true);
                lyoutLogo.buildDrawingCache();
                bm = lyoutLogo.getDrawingCache();
               // bm = getResizedBitmap(bm, 380, 100); // Size de imagen logo
                bm = getResizedBitmap(bm, 380, 100); // Size de imagen logo
                guardar(bm, "imgLogo");
                bluetooth.enviarData(impresora.printImage(ubicacion+"/imgs/imgLogo.png"));
            }catch (Exception e){
                Log.e("printErrorLOGO", "" + e.getMessage());
            }
        }

        try{
            bluetooth.enviarData((factura+"\n").getBytes());
        }catch (Exception e){}

        try{
            bluetooth.enviarData(("\n").getBytes());
        }catch (Exception e){}

        if(ImagenesAimprimir.isPrintQR()){
            //Log.e("printQRerr", "Entro");
            try{
                //bm = ((BitmapDrawable)imgQR.getDrawable()).getBitmap();
                lyoutQR.setDrawingCacheEnabled(true);
                lyoutQR.buildDrawingCache();
                bm = lyoutQR.getDrawingCache();
                bm = getResizedBitmap(bm, 380, 125);
                guardar(bm, "imgQR");
                bluetooth.enviarData(impresora.printImage(ubicacion+"/imgs/imgQR.png"));
            }catch (Exception e){
                //Log.e("printQRerr", "" + e.getMessage());
            }
        }

        try{
            bluetooth.enviarData(("\n\n").getBytes());
        }catch (Exception e){}

        ImagenesAimprimir.setPrintLogo(false);
        ImagenesAimprimir.setPrintQR(false);
        System.gc();

        /*try{
            bluetooth.cerrar();
        }catch (Exception e){}

        try{
            main.terminarHilo();
        }catch (Exception e){}*/

        if(Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP){
            try{
                bluetooth.enviarData(("\n\n\n").getBytes());
            }catch (Exception e){}

            /*try{
                try {
                    File dir = main.getCacheDir();
                    deleteDir(dir);
                } catch (Exception e) {}
            }catch (Exception e){
                Log.e("ErrorCache", "" + e.getMessage());
            }*/
        }

        /*try{
            main.limpiarCache();
        }catch (Exception e){
            //Log.e("Limpiar", "" + e.getMessage());
        }*/

        //cancel(true);
        return null;
    }

    public void cerrar(){

        try{
            bluetooth.cerrar();
        }catch (Exception e){}

        try{
            main.terminarHilo();
        }catch (Exception e){}

        try{
            try {
                File dir = main.getCacheDir();
                deleteDir(dir);
            } catch (Exception e) {}
        }catch (Exception e){
            Log.e("ErrorCache", "" + e.getMessage());
        }


       /* try{
            main.limpiarCache();
        }catch (Exception e){
            //Log.e("Limpiar", "" + e.getMessage());
        }*/
    }

    public boolean deleteDir(File dir) {

        boolean bolean = false;

        try{
            if (dir != null && dir.isDirectory()) {
                String[] children = dir.list();
                for (int i = 0; i < children.length; i++) {
                    boolean success = deleteDir(new File(dir, children[i]));
                    if (!success) {
                        bolean = false;
                    }
                }
                bolean = dir.delete();
            } else if(dir!= null && dir.isFile()) {
                bolean = dir.delete();
            } else {
                bolean =  false;
            }
        }catch (Exception e){}

        return bolean;
    }

    public Bitmap getResizedBitmap(Bitmap bmm, int newWidth, int newHeight) {
        int width = bmm.getWidth();
        int height = bmm.getHeight();
        float scaleWidth = ((float) newWidth) / width;
        float scaleHeight = ((float) newHeight) / height;
        // CREATE A MATRIX FOR THE MANIPULATION
        Matrix matrix = new Matrix();
        // RESIZE THE BIT MAP
        matrix.postScale(scaleWidth, scaleHeight);

        // "RECREATE" THE NEW BITMAP
        Bitmap resizedBitmap = Bitmap.createBitmap(
                bmm, 0, 0, width, height, matrix, false);
        /*try{
            bmm.recycle();
        }catch (Exception e){}*/
        return resizedBitmap;
    }

    // Almacenar imagen
    private void guardar(Bitmap bm, String nombre) {

        try {
            File directorio = new File(ubicacion+"/imgs/");
            if(!directorio.exists()){
                directorio.mkdirs();
                Log.e("directorio", "Creado");
            }else{
                Log.e("directorio", "Existe");
            }

            /*if(directorio.list() != null){
                for (String temp : directorio.list()){
                    new File(ubicacion+"/imgs/" + temp).deleteOnExit();
                }
            }*/

            FileOutputStream out = null;
            try {
                out = new FileOutputStream(MainActivity.getMain().getFilesDir() + "/prestan2/imgs/" + nombre + ".png");
                bm.compress(Bitmap.CompressFormat.PNG, 85, out); // bmp is your Bitmap instance
                // PNG is a lossless format, the compression factor (100) is ignored
                out.flush();
                out.close();
            } catch (Exception e) {
                Log.e("ErrorPrint", "" + e.getMessage());
            } finally {
                try {
                    if (out != null) {
                        out.close();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        } catch(Exception e) {
            Log.e("ImagenError", "" +e.getMessage());
        }
    }

    public void setImgLogo(ImageView imgLogo) {
        this.imgLogo = imgLogo;
    }

    public void setImgQR(ImageView imgQR) {
        this.imgQR = imgQR;
    }

    public void setFactura(String factura) {
        this.factura = factura;
    }

    public void setLyoutLogo(LinearLayout lyoutLogo) {
        this.lyoutLogo = lyoutLogo;
    }

    public void setLyoutQR(LinearLayout lyoutQR) {
        this.lyoutQR = lyoutQR;
    }

    public void setPrintLogo(boolean printLogo) {
        this.printLogo = printLogo;
    }

    public void setPrintQR(boolean printQR) {
        this.printQR = printQR;
    }

    public void setMain(MainActivity main) {
        this.main = main;
    }
}