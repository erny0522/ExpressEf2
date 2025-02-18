package com.mediasoft.prestan2.control;

import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.graphics.RectF;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.util.Base64;
import android.util.Log;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.Toast;

import com.mediasoft.prestan2.AndroidPositionProvider;
import com.mediasoft.prestan2.BuildConfig;
import com.mediasoft.prestan2.MainActivity;
import com.mediasoft.prestan2.Position;
import com.mediasoft.prestan2.PositionProvider;
import com.mediasoft.prestan2.TrackingController;
import com.mediasoft.prestan2.TrackingController2;
import com.mediasoft.prestan2.TrackingService;
import org.json.JSONObject;

import com.mediasoft.prestan2.conexion.Impresion;
import com.mediasoft.prestan2.db.DB;
import com.mediasoft.prestan2.modelo.PerTipo;


import java.net.URL;

/**
 * Created by Ezequiel on 8/2/2017.
 */

public class HandlerControl {

    MainActivity activity;
    String TAG = "JsHandler";
    WebView webView;
    private Impresion impresion;
    Base64 base64;
    private JSONObject jsonObject;
    private byte[] imgByte;
    private Bitmap decodedByte;
    private ImageView img;
    private ImageView imgLogo;
    String stringLogo;
    private DB db;
    private Uri gmmIntentUri;
    private Intent mapIntent;
    private PerTipo perTipo;
    private LocationManager managerGPS;
     private TrackingController2 trackingController;
    public HandlerControl(MainActivity _contxt, WebView _webView ) {

        activity = _contxt;
        webView = _webView;
    }


    @JavascriptInterface
    public String getCoordenadas(){
        if(activity.getCoordenadas() == null){
            return "0.00,0.00";
        }

//        Boolean radio = activity.isWithinRadius(activity.getCoordenadas().getLatitude(),activity.getCoordenadas().getLongitude(),latitudeReference,longitudeReference,20);
//        Log.i("coordenadas", "Radio: " +radio);
//

        Log.i("coordenadas", "Latitude: " + activity.getCoordenadas() );



        return activity.getCoordenadas().getLatitude() + "," + activity.getCoordenadas().getLongitude();

    }

    @JavascriptInterface
        public void testCoords(LocationCallback callback) {
        Log.i("testCoords", "entro: "  );


    }

    // Interfaz para recibir la ubicación
    public interface LocationCallback {
        void onLocationReceived(String latitude, String longitude);
    }
    @JavascriptInterface
    public void  validar_geocerca(){

    //        Boolean radio = activity.isWithinRadius(activity.getCoordenadas().getLatitude(),activity.getCoordenadas().getLongitude(),latitudeReference,longitudeReference,200);
    //        String radioString = radio ? "Esta dentro del radio" : "No esta dentro del radio";
    //        Toast.makeText(activity.getApplicationContext(), radioString, Toast.LENGTH_LONG).show();
    //
    //
    //        Log.i("coordenadasXX", "latitudeReference: " +activity.getCoordenadas() );
    //        Log.i("coordenadasXX", "longitudeReference: " +activity.getCoordenadas().getLongitude() );




    }
    @JavascriptInterface
    public String getCanalSocket(){

        return "AP" + activity.getAndroidID();
    }

    @JavascriptInterface
    public void hacerFoto(){

        try {
            activity.camara();
        }catch (Exception e){}
    }

    @JavascriptInterface

    public void tomarFoto(){
        activity.camara();
    }
    @JavascriptInterface
    public void selImg(){

        try {
            activity.tomarImagen();
        }catch (Exception e){}
    }



    @JavascriptInterface
    public String validar_version_apk(){
        int versionCode = BuildConfig.VERSION_CODE;
        String versionName = BuildConfig.VERSION_NAME;

        return versionName;
    }


    @JavascriptInterface
    public void enviarImg64(String data){

        final String webUrl = "javascript:convImg64('" + data + "')";
        // Add this to avoid android.view.windowmanager$badtokenexception unable to add window
        if(!activity.isFinishing()) {
            // loadurl on UI main thread
            activity.runOnUiThread(new Runnable() {

                @Override
                public void run() {
                    webView.loadUrl(webUrl);
                }
            });
        }
    }

    @JavascriptInterface
    public void imprimir(final String qr, String factura){

        try {
            if(stringLogo != null){
                Log.i("HANDLER_IMPRIMIR", "" + stringLogo);
                try{
                    URL url = new URL(stringLogo);

                    Bitmap image = BitmapFactory.decodeStream(url.openConnection().getInputStream());
                    //imgByte = Base64.decode(stringLogo, Base64.DEFAULT);
                    //decodedByte = BitmapFactory.decodeByteArray(imgByte, 0, imgByte.length);
                    Log.i("HANDLER_IMPRIMIR", "" + image);
                    Log.i("HANDLER_IMPRIMIR", "Alto: " + image.getHeight() + "Ancho: " + image.getWidth());

                    Bitmap.createScaledBitmap(image, 40, 30, false);
                    imgLogo.post(new Runnable() {
                        @Override
                        public void run() {
                            imgLogo.setImageBitmap(image);
                        }
                    });
                    ImagenesAimprimir.setPrintLogo(true);
                }catch (Exception e){
                    Log.e("Imagen", "" + e.getMessage());
                }
            }else{
                ImagenesAimprimir.setPrintLogo(false);
            }

            img.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        img.setImageBitmap(QR.encodeAsBitmap(qr));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });


        } catch (Exception e) {
           // Log.e("Factura", "" + e.getMessage());
        }

        try{
            db = new DB(activity);
            db.abrir();
            db.insertarFactuta(qr, factura);
            db.cerrar();
        }catch (Exception e){}
        stringLogo = null;
        activity.imprimirJS();
        activity.inicialHilo();
    }

    public static Bitmap scaleBitmapAndKeepRation(Bitmap targetBmp,int reqHeightInPixels,int reqWidthInPixels)
    {
        Matrix matrix = new Matrix();
        matrix .setRectToRect(new RectF(0, 0, targetBmp.getWidth(), targetBmp.getHeight()), new RectF(0, 0, reqWidthInPixels, reqHeightInPixels), Matrix.ScaleToFit.CENTER);
        Bitmap scaledBitmap = Bitmap.createBitmap(targetBmp, 0, 0, targetBmp.getWidth(), targetBmp.getHeight(), matrix, true);
        return scaledBitmap;
    }

    @JavascriptInterface
    public void llenar(String logo){
        if (stringLogo == null){
            stringLogo = "";
        }
        this.stringLogo = this.stringLogo + ""+ logo;
    }

    @JavascriptInterface
    public void limpiar(){

        stringLogo = null;
    }

    @JavascriptInterface
    public void dispositivos(){

        activity.settingDispositivos();
    }

    @JavascriptInterface
    public void setEmpresa(String empresa){

        activity.setEmpresa(empresa);
    }

    @JavascriptInterface
    public void salir(){

        activity.salir();
    }

    @JavascriptInterface
    public void enviarSMS(String tel, String msj){

        try{
            activity.enviarSMS(tel, msj);
        }catch (Exception e){
            Toast.makeText(activity, "Verifique si el permiso de envio esta activo", Toast.LENGTH_LONG).show();
        }
    }

    @JavascriptInterface
    public void loginFirebase(){
        activity.loginFirebase();
    }

    @JavascriptInterface
    public void logoutFirebase(){
        activity.logoutfirebase();
    }

    @JavascriptInterface
        public void gpsGoogle(String lat, String lng){
        try{
            gmmIntentUri = Uri.parse("google.navigation:q=" + lat+ "," + lng + "&mode=d");
            mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");
            Log.e("errorMaps", "entro"  );

            try {
                MainActivity.getMain().startActivity(mapIntent);
            } catch (Exception e){
                Toast.makeText(this.activity.getApplicationContext(), "Mapa no instalado", Toast.LENGTH_LONG).show();
            }

//            if (mapIntent.resolveActivity(MainActivity.getMain().getPackageManager()) != null) {
//                MainActivity.getMain().startActivity(mapIntent);
//            }
        }catch (Exception e){
            Log.e("errorMaps", "" + e.getMessage());
        }
    }

    @JavascriptInterface
    public void compartir( String asunto, String url, String esTexto,String nombre){

        new Thread(new Runnable() {
            @Override
            public void run() {
                activity.compartirPdf(asunto,url,esTexto,nombre);
            }
        }).start();

    }

    @JavascriptInterface
    public void whatsappDirectoPdf(String celular,String url, String esTexto,String recibo){
        new Thread(new Runnable() {
            @Override
            public void run() {
                activity.compartirPdfWs(celular, url,recibo, esTexto);
            }
        }).start();
    }


    @JavascriptInterface
    public void tomarImagen(String url){

        try {
            activity.tomarImagen(url);
        }catch (Exception e){}
    }

    @JavascriptInterface
    public void iuPer(String id, String nombre, String emp, String tipo, String gps){

        Log.e("Usuario", "" + id + " >>>> " + nombre + " >>> " + emp + " >> " +tipo + " > " + gps);
        try{
            perTipo = new PerTipo();
            perTipo.setIdRemote(Integer.parseInt(id));
            perTipo.setNombre(nombre);
            perTipo.setEmp(emp);
            perTipo.setTipo(Integer.parseInt(tipo));
            perTipo.setGps(Integer.parseInt(gps));

            try{
                db = new DB(activity);
                db.abrir();
                db.insertarPerTipo(perTipo);

            }catch (Exception e){}finally {
                try{
                    db.cerrar();
                }catch (Exception e){}
            }
        }catch (Exception e){
            Log.e("IUerr", "" + e.getMessage());
        }

        if(gps.equals("1")){
            habilitarGPS();
            activity.loginFirebase();
        }
    }

    @JavascriptInterface
    public int estadoDeGPS(){

        int estado = 1;
        managerGPS = (LocationManager) activity.getSystemService(Context.LOCATION_SERVICE );
        if (!managerGPS.isProviderEnabled(LocationManager.GPS_PROVIDER)) {

            estado = 0;
        }
        return estado;
    }



    @JavascriptInterface
    public void eliminarPer(){

        //Log.e("UsuarioEliminado", "Calll");
        try{
            db = new DB(activity);
            db.abrir();
            db.eliminarPerTipo();
        }catch (Exception e){}finally {
            try{
                db.cerrar();
            }catch (Exception e){}
        }
    }

    @JavascriptInterface
    public void habilitarGPS(){

        managerGPS = (LocationManager) activity.getSystemService(Context.LOCATION_SERVICE );
        if (!managerGPS.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            activity.activarGPS();
        }
    }



    public void setImg(ImageView img) {
        this.img = img;
    }

    public void setImgLogo(ImageView imgLogo) {
        this.imgLogo = imgLogo;
    }

    public void setImpresion(Impresion impresion) {
        this.impresion = impresion;
    }
}
