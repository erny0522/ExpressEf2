package com.mediasoft.prestan2;

import static android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION;

import android.Manifest;
import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlarmManager;
import android.app.Dialog;
import android.app.PendingIntent;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothHeadset;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.provider.MediaStore;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.multidex.MultiDex;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.telephony.SmsManager;
import android.telephony.TelephonyManager;
import android.util.Base64;
import android.util.Log;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.Toast;
import android.provider.Settings;
import android.provider.Settings.System;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import com.dcastalia.localappupdate.DownloadApk;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;

import org.json.JSONException;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.mediasoft.prestan2.conexion.Bluetooth;
import com.mediasoft.prestan2.conexion.Impresion;
import com.mediasoft.prestan2.conexion.Servidor;
import com.mediasoft.prestan2.control.Archivos;
import com.mediasoft.prestan2.control.ExifUtil;
import com.mediasoft.prestan2.control.HandlerControl;
import com.mediasoft.prestan2.control.ImagenesAimprimir;

import com.mediasoft.prestan2.control.QR;
import com.mediasoft.prestan2.control.SSL;
import com.mediasoft.prestan2.db.DB;
import com.mediasoft.prestan2.modelo.PerTipo;



public class MainActivity extends AppCompatActivity implements View.OnTouchListener {

    private int i = 0;
    private ProgressBar progressBar;
    private CookieManager cookieManager;
    private WebView browser;
    private String[] urls;
    private Intent inDipositivos;
    private Bluetooth bluetooth;
    private DB db;
    private String dispositivo;
    private Servidor servidor;
    private File directorio;
    private Uri parametros;
    private Set<String> paramNames;
    private String value;
    private static MainActivity main;
    private String androidID;
    private LinearLayout menu;
    private LinearLayout lyoutSalir;
    private LinearLayout lyoutdispositivos;
    private Dialog dialogmenu;
    private View viewMenu;
    private ImageView imgCerrar;
    private int _xDelta;
    private int _yDelta;
    private AlarmManager alarmManager;
    private PendingIntent alarmIntent;
    private static final int ALARM_MANAGER_INTERVAL = 15000;
    private HandlerControl handlerControl;

//    protected GoogleApiClient mGoogleApiClient;
    private static Location mLastLocation;
    private LatLng latLng;
    private LocationRequest mLocationRequest;
    private long UPDATE_INTERVAL = 10 * 1000;  /* 10 secs */
    private long FASTEST_INTERVAL = 2000; /* 2 sec */
    private static LatLng latLngActual;
    public   static int doeb = 0;
    private final int REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS = 124;
    private LocationManager managerGPS;
    private AlertDialog.Builder alertBuilderGPS;
    private Dialog dialogGPS;

    private ImageView imgQR;
    private ImageView imgLogo;
    private Impresion impresion;
    private boolean modoPrint = false;
    private LinearLayout lyoutLogo;
    private LinearLayout lyoutQR;
    private ImageView imgLogoPrincipal;
    //    private static Socket socket;
    private JSONObject jsonFactura;
    private RunImpresion runImpresion;
    private Thread hilo;
    public final static int REQUEST_CODE = 10101;

    private WindowManager wmInicio;
    private WindowManager.LayoutParams paramInicio;
    private AlertDialog.Builder alertaTemp;
    private Dialog dialogTemp;

    private AlertDialog.Builder alerta;
    private AlertDialog dialogo;
    private Intent dipositivos;

    private FirebaseUser usuario;
    private FirebaseAuth mAuth;
    //private Conexion internet;
    private static String empresa;
    private Archivos archivos;
    private Bitmap bm;
    private String resultSrc;
    private static final int CAM_REQUEST = 1;
    private String urlTemp = "";
    private Intent intentServicio;
    private PerTipo perTipo;
    private static final int PERMISSIONS_REQUEST_LOCATION = 2;

    private static TrackingController serviceLocation;
    private static Position position;
    private static LocationManager locationManager;
    private FirebaseDatabase databaseFirebase;
    private DatabaseReference referenciaFirebase;


    private  ImageView imagen;

    @RequiresApi(api = Build.VERSION_CODES.R)
    @Override
    protected void onCreate(final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.activity_main);
        MultiDex.install(this);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);


        String url = "https://py-pdf-tsmfnhfyza-uc.a.run.app/";

        //Validar si el gps esta activado
        managerGPS = (LocationManager) getSystemService( Context.LOCATION_SERVICE );
        if ( !managerGPS.isProviderEnabled( LocationManager.GPS_PROVIDER ) ) {
            Toast.makeText(getApplicationContext(),"GPS Esta Desactivado",Toast.LENGTH_LONG).show();
            activarGPS();
        }
        else{
            Toast.makeText(getApplicationContext(),"GPS Esta Activado",Toast.LENGTH_LONG).show();
        }

        main = this;
        mAuth = FirebaseAuth.getInstance();
        menu = (LinearLayout) findViewById(R.id.lyoutMenu);

        alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
        alarmIntent = PendingIntent.getBroadcast(this.getApplicationContext(), 0, new Intent(main, AutostartReceiver.class), 0);


        menu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                desplegarMenu();
            }
        });


        try{
            String path =crearArchivo("prestan2_recibos");
            Log.e("CreateDir","ruta: " + path );

            if(path != null) {
                File a = new File(path);
                if (!a.exists() && !a.isDirectory()) {
                    a.mkdir();
                    // create empty directory
                    if (a.mkdirs()) {
                        Log.i("CreateDir", "App dir created");
                    } else {
                        Log.w("CreateDir", "Unable to create app dir!");
                    }

                } else {
                    Log.i("CreateDir", "App dir already exists " + a.getPath());
                }
            }
        }catch (Exception e){
            Log.e("crearDir", "" + e.getMessage());
        }

        imgLogoPrincipal = (ImageView) findViewById(R.id.imgLogoPrincipal);
        //imgLogoPrincipal.setVisibility(View.INVISIBLE);
        imgQR = (ImageView) findViewById(R.id.imgDemo);
        imgLogo = (ImageView) findViewById(R.id.imgLogo);
        lyoutLogo = (LinearLayout) findViewById(R.id.lyoutLogo);
        lyoutQR = (LinearLayout) findViewById(R.id.lyoutQR);

            try{
            deleteCache();
        }catch (Exception e){}

        try{
            directorio = new File(this.getFilesDir() + "/" + "prestan2/");
            if(!directorio.exists()){
                directorio.mkdir();
            }
            directorio = new File(this.getFilesDir() + "/" + "prestan2/logo/");
            if(!directorio.exists()){
                directorio.mkdir();
            }
            directorio = new File(this.getFilesDir() + "/" + "prestan2/qr/");
            if(!directorio.exists()){
                directorio.mkdir();
            }
        }catch (Exception e){
            Log.e("Archivo", "" + e.getMessage());
        }

        urls = new String[2];
        //prestan2.com/";

        androidID = System.getString(this.getContentResolver(), Settings.Secure.ANDROID_ID);

        //Servidor desarrollo https://dev.prestan2.com/v5/?gpp=1
        urls[0] =    "https://dev.prestan2.com/v7/?app=1";
        urls[1] = "file:///android_asset/error.html";

        actualizar_verison();
        //Ejeutar los permiso si cumple con la version de android
        if(Build.VERSION.SDK_INT>= Build.VERSION_CODES.M){
//            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
////                    && ActivityCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED)
//                    && ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED)
//                && ActivityCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED)
            {
                try{
                    insertDummyContactWrapper();

                } catch (Exception e){
                    Log.e("permisos", "" + e.getMessage());
                }
            }
        }

        try{
            SSL.ssl();
        }catch (Exception e){}

        browser = (WebView) findViewById(R.id.webkit);

        browser.getSettings().setDisplayZoomControls(false);

        //habilitamos javascript y el zoom

        try{
            SSL.ssl();
        }catch (Exception e){}
        WebSettings webSettings = browser.getSettings();
        webSettings.setJavaScriptEnabled(true);
        handlerControl = new HandlerControl(main, browser);
        handlerControl.setImg(imgQR);
        handlerControl.setImgLogo(imgLogo);
        browser.addJavascriptInterface(handlerControl, "Android");
        browser.getSettings().setBuiltInZoomControls(false);
        browser.getSettings().setDatabaseEnabled(true);
        browser.getSettings().setDomStorageEnabled(true);
        browser.getSettings().setRenderPriority(WebSettings.RenderPriority.HIGH);
        browser.getSettings().setCacheMode(WebSettings.LOAD_CACHE_ELSE_NETWORK);
        cookieManager = CookieManager.getInstance();
        browser.loadUrl(urls[0]);

        browser.setWebChromeClient(new WebChromeClient());

        browser.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                super.onReceivedError(view, errorCode, description, failingUrl);

                if (errorCode < 0) {
                    view.loadUrl(urls[1]);
                }
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);

                imgLogoPrincipal.setVisibility(View.INVISIBLE);
            }


            // evita que los enlaces se abran fuera nuestra app en el navegador de android
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {

                try{
                    boolean ver = true;
                    String[] filtro = url.split("/");
                    String parametros = "";
                    //view.loadUrl(url);

                    for(int i = 0; i < filtro.length; i++){
                        if(filtro[i].equals("print")){
                            parametros = filtro[i];

                            ver = false;
                            imprimir(url);
                            break;
                        }
                    }

                    if(ver){
                        view.loadUrl(url);
                    }
                }catch (Exception e){
                    Log.e("ErrorOK", "" + e.getMessage());
                }

                return true;
            }
        });

    }
    public void update_app(){
        //url de las actualizaciones de los apks
        String url = "https://dev.prestan2.com/v7/apk_versions/app.apk";
        DownloadApk downloadApk = new DownloadApk(MainActivity.this);
        // With standard fileName 'App Update.apk'
        downloadApk.startDownloadingApk(url);

        // With custom fileName, e.g. 'Update 2.0'
        downloadApk.startDownloadingApk(url, "app_prestan2");
    }

    public void postJsonObject(JSONObject jsonObject, String url) {
        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.POST, url, jsonObject,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {


                        try {
                            Log.i("response22", ""+ response.getString("url"));
//                            compartirPdfWs("1",response.getString("url"), "maicol");

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Manejar el error de la respuesta del servidor
                    }
                });
        queue.add(jsonObjectRequest);
    }

    public void compartirPdf(String celular, String urlRecibo,  String esTexto,String nombre){
        if( esTexto.equals("0")){

            if (urlRecibo != null){
                try {
                    URL url = new URL(urlRecibo);
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                    connection.setDoInput(true);
                    connection.connect();
                    InputStream input = connection.getInputStream();
                    File file = new File(getCacheDir(), nombre + ".pdf");
                    FileOutputStream fos = new FileOutputStream(file);
                    byte[] buffer = new byte[1024];
                    int len;
                    while ((len = input.read(buffer)) != -1) {
                        fos.write(buffer, 0, len);
                    }
                    fos.flush();
                    fos.close();
                    input.close();
                    Intent intent = new Intent(Intent.ACTION_SEND);
                    intent.addFlags(FLAG_GRANT_READ_URI_PERMISSION);
                    intent.setType("application/pdf");
                    Uri uri = FileProvider.getUriForFile(this, "com.mediasoft.prestan2.provider", file);
                    intent.putExtra(Intent.EXTRA_STREAM, uri);
                    startActivity(Intent.createChooser(intent, "Compartir PDF"));
                } catch (IOException e) {
                    Log.e("errorCompartir", "" + e.getMessage());
                    Toast.makeText(getApplication(), "Error al compartir el PDF", Toast.LENGTH_LONG).show();
                }

            } else {
                Toast.makeText(getApplication(), "Error al compartir el recibo",Toast.LENGTH_LONG).show();
            }

        } else if (esTexto.equals("1")) {
            Intent sharingIntent = new Intent(Intent.ACTION_SEND);
            sharingIntent.setType("text/plain");
            sharingIntent.putExtra(Intent.EXTRA_TEXT, urlRecibo);
            startActivity(Intent.createChooser(sharingIntent, "Compartir via"));
        }
        else if(esTexto.equals("4")){
            try {
                URL url = new URL(urlRecibo);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setDoInput(true);
                connection.connect();
                InputStream input = connection.getInputStream();
                File file = new File(getCacheDir(), nombre + ".png"); // Cambia la extensión según el formato de la imagen
                FileOutputStream fos = new FileOutputStream(file);
                byte[] buffer = new byte[1024];
                int len;
                while ((len = input.read(buffer)) != -1) {
                    fos.write(buffer, 0, len);
                }
                fos.flush();
                fos.close();
                input.close();

                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                intent.setType("image/*"); // Cambia el tipo MIME a image/*
                Uri uri = FileProvider.getUriForFile(this, "com.mediasoft.prestan2.provider", file);
                intent.putExtra(Intent.EXTRA_STREAM, uri);
                startActivity(Intent.createChooser(intent, "Compartir Imagen"));
            } catch (IOException e) {
                Log.e("errorCompartir", "" + e.getMessage());
                Toast.makeText(getApplication(), "Error al compartir la imagen", Toast.LENGTH_LONG).show();
            }
        }

    }

    public void compartirPdfWs(String celular, String pdfUrl,String nombre, String esTexto) {
        if (pdfUrl != null) {
            if (appInstalada("com.whatsapp")) {

                if(esTexto.equals("0")){
                    try {
                        URL url = new URL(pdfUrl);
                        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                        connection.setDoInput(true);
                        connection.connect();
                        InputStream input = connection.getInputStream();
                        File file = new File(getCacheDir(), nombre + ".pdf");
                        FileOutputStream fos = new FileOutputStream(file);
                        byte[] buffer = new byte[1024];
                        int len;
                        while ((len = input.read(buffer)) != -1) {
                            fos.write(buffer, 0, len);
                        }
                        fos.flush();
                        fos.close();
                        input.close();
                        Intent intent = new Intent(Intent.ACTION_SEND);
                        intent.addFlags(FLAG_GRANT_READ_URI_PERMISSION);
                        intent.putExtra("jid", celular + "@s.whatsapp.net");
                        intent.setPackage("com.whatsapp");
                        intent.setType("application/pdf");
                        Uri uri = FileProvider.getUriForFile(this, "com.mediasoft.prestan2.provider", file);
                        intent.putExtra(Intent.EXTRA_STREAM, uri);
                        startActivity(Intent.createChooser(intent, "Compartir PDF"));
                    } catch (IOException e) {
                        Log.e("errorCompartir", "" + e.getMessage());
                        Toast.makeText(getApplication(), "Error al compartir el PDF", Toast.LENGTH_LONG).show();
                    }

                }
                else if(esTexto.equals("1")){
                    try {
                        Intent intent = new Intent(Intent.ACTION_SEND);
                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        intent.putExtra("jid", celular + "@s.whatsapp.net"); // Número de teléfono al que se enviará el mensaje
                        intent.setPackage("com.whatsapp");
                        intent.setType("text/plain"); // Especificar el tipo MIME como texto plano
                        intent.putExtra(Intent.EXTRA_TEXT, pdfUrl); // Aquí agregas el mensaje de texto
                        startActivity(Intent.createChooser(intent, "Compartir Texto"));
                    } catch (ActivityNotFoundException e) {
                        // Manejar la excepción si WhatsApp no está instalado
                        Toast.makeText(getApplicationContext(), "WhatsApp no está instalado", Toast.LENGTH_SHORT).show();
                    }

                }
                else if (esTexto.equals("4")){
                    try {
                        URL url = new URL(pdfUrl); // URL de la imagen
                        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                        connection.setDoInput(true);
                        connection.connect();
                        InputStream input = connection.getInputStream();
                        File file = new File(getCacheDir(), nombre + ".png"); // Cambia la extensión según el formato de la imagen
                        FileOutputStream fos = new FileOutputStream(file);
                        byte[] buffer = new byte[1024];
                        int len;
                        while ((len = input.read(buffer)) != -1) {
                            fos.write(buffer, 0, len);
                        }
                        fos.flush();
                        fos.close();
                        input.close();

                        Intent intent = new Intent(Intent.ACTION_SEND);
                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        intent.putExtra("jid", celular + "@s.whatsapp.net"); // Número de teléfono al que se enviará la imagen
                        intent.setPackage("com.whatsapp");
                        intent.setType("image/*"); // Cambia el tipo MIME a image/*
                        Uri uri = FileProvider.getUriForFile(this, "com.mediasoft.prestan2.provider", file);
                        intent.putExtra(Intent.EXTRA_STREAM, uri);
                        startActivity(Intent.createChooser(intent, "Compartir Imagen"));
                    } catch (IOException e) {
                        Log.e("errorCompartir", "" + e.getMessage());
                        Toast.makeText(getApplication(), "Error al compartir la imagen", Toast.LENGTH_LONG).show();
                    }


                }



            } else {
                Toast.makeText(getApplication(), "WhatsApp no instalado", Toast.LENGTH_LONG).show();
            }

        } else {
            Toast.makeText(getApplication(), "Error al compartir el PDF", Toast.LENGTH_LONG).show();
        }
    }

    public void compartirImagenWs(String celular, String urlLink,  String esTexto){
        if( esTexto.equals("0")){

            if (urlLink != null){
                if(appInstalada("com.whatsapp")){
                    try {
                        URL url = new URL(urlLink);
                        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                        connection.setDoInput(true);
                        connection.connect();
                        InputStream input = connection.getInputStream();
                        Bitmap bitmap = BitmapFactory.decodeStream(input);
                        File file = new File(getCacheDir(), "imagen_temporal.png");

                        Log.e("error", "" + file);
                        FileOutputStream fos = new FileOutputStream(file);
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
                        fos.flush();
                        fos.close();
                        input.close();
                        Intent intent = new Intent(Intent.ACTION_SEND);
                        intent.addFlags(FLAG_GRANT_READ_URI_PERMISSION);
                        intent.putExtra("jid", celular + "@s.whatsapp.net");
                        intent.setPackage("com.whatsapp");
                        intent.setType("image/*");
                        Uri uri = FileProvider.getUriForFile(this, "com.mediasoft.prestan2.provider", new File(getCacheDir(), "imagen_temporal.png"));
                        intent.putExtra(Intent.EXTRA_STREAM, uri);
                        startActivity(Intent.createChooser(intent, "Compartir imagen"));
                    } catch (IOException e) {
                        Log.e("errorCompartir", "" + e.getMessage());
                    }

                }else {
                    Toast.makeText(getApplication(), "Whatsaap no instalado",Toast.LENGTH_LONG).show();
                    cacheLimpiar();
                }

            } else {
                Toast.makeText(getApplication(), "Error al compartir el recibo",Toast.LENGTH_LONG).show();
            }

        } else if (esTexto.equals("1")) {
            Intent sharingIntent = new Intent(Intent.ACTION_SEND);
            sharingIntent.setType("text/plain");
            sharingIntent.putExtra(Intent.EXTRA_TEXT, urlLink);
            startActivity(Intent.createChooser(sharingIntent, "Compartir via"));
        }

    }



    @RequiresApi(api = Build.VERSION_CODES.R)
    public String crearArchivo(String archivo){
        String ruta = null;
        try{
            if(Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState())){
                File[] fileExterno = getExternalMediaDirs();
                if(fileExterno != null && fileExterno.length > 0){
                    for(File temp: fileExterno){
                        String[] tempStorage = temp.getParentFile().getParentFile().getParentFile().toString().split("/");
                        if(tempStorage.length > 0 && tempStorage.length < 4){
                            String nombreTemp = tempStorage[tempStorage.length - 1];
                            String storage = Environment.getStorageDirectory().toString();
                            if(storage.endsWith("/") == true){
                                storage = storage.substring(0, storage.length() - 1);

                            }
                            File nuevoArhivo = new File(storage + "/" + nombreTemp + "/"+archivo);
                            if(!nuevoArhivo.exists()){
                                if(nuevoArhivo.mkdir()){
                                    ruta = nuevoArhivo.getAbsolutePath() + "/";
                                }
                            }else{
                                ruta = nuevoArhivo.getAbsolutePath() + "/";
                            }
                        }
                    }
                }
            }
        }catch (Exception e){
            e.fillInStackTrace();
        }
        return ruta;
    }

    public boolean appInstalada(String paquete)  {
        PackageManager pm = getPackageManager();

        try {
            pm.getPackageInfo(paquete, PackageManager.GET_ACTIVITIES);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }


    }



   /* private void startForegroundLocation(){
        Intent serviceIntent = new Intent(this, ServicioGPS.class);
        serviceIntent.putExtra("inputExtra", input);
        ContextCompat.startForegroundService(this, serviceIntent);
    }
*/
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        Log.e("KeyPower", "" + event.getKeyCode());
        return super.dispatchKeyEvent(event);
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        return super.onKeyUp(keyCode, event);
    }

    public boolean checkDrawOverlayPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return true;
        }
        if (!Settings.canDrawOverlays(this)) {
            /** if not construct intent to request permission */
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            /** request permission via start activity for result */
            startActivityForResult(intent, REQUEST_CODE);
            return false;
        } else {
            return true;
        }
    }

    private void imprimir(String url){
        try {
            if(bluetooth == null){
                bluetooth = new Bluetooth(MainActivity.this);
            }
            if(bluetooth.isDisponible()){
                try{
                    db = new DB(getApplication());
                    db.abrir();
                    dispositivo = db.getDispositivo();
                    db.cerrar();
                }catch (Exception e){}

                if(!dispositivo.equals("")){
                    bluetooth.seleccionarDispositivo(dispositivo);
                    if(bluetooth.abrir()){
                        Toast.makeText(main, "Imprimiendo", Toast.LENGTH_SHORT).show();
                        servidor = new Servidor(url, bluetooth);
                        servidor.setUbicacion(this.getFilesDir() + "/" + "prestan2");
                        servidor.execute();
                    }else{
                        new AlertDialog.Builder(MainActivity.this)
                                .setTitle("Lo setimos!")
                                .setMessage(":( Verifique la impresora e Intente nuevamente.")
                                .setPositiveButton("Aceptar", new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialogInterface, int i) {
                                    }
                                }).setOnDismissListener(new DialogInterface.OnDismissListener() {
                            @Override
                            public void onDismiss(DialogInterface dialogInterface) {

                            }
                        }).show();
                    }
                }else{
                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle("Sorry!")
                            .setMessage(":( Try again.")
                            .setPositiveButton("Aceptar", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialogInterface, int i) {
                                }

                            }).setOnDismissListener(new DialogInterface.OnDismissListener() {
                        @Override
                        public void onDismiss(DialogInterface dialogInterface) {
                            //viewInicio.setVisibility(View.VISIBLE);
                        }
                    }).show();
                }
            }
        } catch (Exception e) { }

    }

    @SuppressLint("ServiceCast")
    public  Position getCoordenadas(){
        return TrackingController.getPosition();

    }
    @Override
    public void onBackPressed() {
        //super.onBackPressed();
        this.moveTaskToBack(true);
    }

    @JavascriptInterface
    public void imprimirJS(){

        modoPrint = true;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return false;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        return super.onOptionsItemSelected(item);
    }

    @TargetApi(Build.VERSION_CODES.M)
    private void insertDummyContactWrapper() {
        List<String> permissionsNeeded = new ArrayList<String>();
        final List<String> permissionsList = new ArrayList<String>();

        if (!addPermission(permissionsList, Manifest.permission.ACCESS_FINE_LOCATION)) {
            permissionsNeeded.add("GPS");
        }
        if (!addPermission(permissionsList, Manifest.permission.ACCESS_COARSE_LOCATION)) {
            permissionsNeeded.add("Location");
        }
        if (!addPermission(permissionsList, Manifest.permission.READ_EXTERNAL_STORAGE)){
            permissionsNeeded.add("STORAGE");
        }
        if (!addPermission(permissionsList, Manifest.permission.WRITE_EXTERNAL_STORAGE)){
            permissionsNeeded.add("STORAGE_WRITE");
        }


        if (permissionsList.size() > 0) {
            if (permissionsNeeded.size() > 0) {
                // Need Rationale
                String message = "Necesitas darle permiso a " + permissionsNeeded.get(0);
                for (int i = 1; i < permissionsNeeded.size(); i++)
                    message = message + ", " + permissionsNeeded.get(i);
                showMessageOKCancel(message,
                        new DialogInterface.OnClickListener() {
                            @TargetApi(Build.VERSION_CODES.M)
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                requestPermissions(permissionsList.toArray(new String[permissionsList.size()]),
                                        REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS);
                            }
                        });
                return;
            }
            requestPermissions(permissionsList.toArray(new String[permissionsList.size()]),
                    REQUEST_CODE_ASK_MULTIPLE_PERMISSIONS);
            return;
        }
    }

    public static File savebitmap(Bitmap bmp, String path) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.JPEG, 60, bytes);
        File f = new File(path
                + File.separator + "Recibo.jpg");
        f.createNewFile();
        FileOutputStream fo = new FileOutputStream(f);
        fo.write(bytes.toByteArray());
        fo.close();
        return f;
    }

    private void showMessageOKCancel(String message, DialogInterface.OnClickListener okListener) {
        alertaTemp = new AlertDialog.Builder(this)
                .setMessage(message)
                .setPositiveButton("OK", okListener);

        alertaTemp.setNegativeButton("Cancelar", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int id) {
                java.lang.System.exit(0); //Salir de la app
            }
        });
        dialogTemp = alertaTemp.create();
        dialogTemp.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {

            }
        });
        dialogTemp.show();
    }

    @TargetApi(Build.VERSION_CODES.M)
    private boolean addPermission(List<String> permissionsList, String permission) {
        if (checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
            permissionsList.add(permission);
            // Check for Rationale Option
            if (!shouldShowRequestPermissionRationale(permission))
                return false;
        }
        return true;
    }

    public String md5(String s) {
        try {
            // Create MD5 Hash
            MessageDigest digest = java.security.MessageDigest.getInstance("MD5");
            digest.update(s.getBytes());
            byte messageDigest[] = digest.digest();

            // Create Hex String
            StringBuffer hexString = new StringBuffer();
            for (int i=0; i<messageDigest.length; i++)
                hexString.append(Integer.toHexString(0xFF & messageDigest[i]));
            return hexString.toString();

        } catch (Exception e) {
            //e.printStackTrace();
        }
        return "";
    }

    protected void desplegarMenu(){

        if(dialogmenu == null){
            viewMenu = main.getLayoutInflater().inflate(R.layout.ventana, null);
            lyoutSalir = (LinearLayout) viewMenu.findViewById(R.id.lyoutSalir);
            lyoutSalir.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dialogmenu.dismiss();
                    java.lang.System.exit(0);
                }
            });
            lyoutdispositivos = (LinearLayout) viewMenu.findViewById(R.id.lyoutDispositivos);
            lyoutdispositivos.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dialogmenu.dismiss();

                    inDipositivos = new Intent(main, Dispositivos.class);
                    startActivity(inDipositivos);
                }
            });

            imgCerrar = (ImageView) viewMenu.findViewById(R.id.imgCerrar);
            imgCerrar.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    dialogmenu.dismiss();
                }
            });

            dialogmenu = new Dialog(main,R.style.alert_solicitud);
            dialogmenu.setContentView(viewMenu);
            dialogmenu.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialogmenu.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;
            dialogmenu.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface dialogInterface) {
                    dialogmenu = null;
                }
            });
            dialogmenu.show();
        }
    }

    public boolean onTouch(View view, MotionEvent event) {
        final int X = (int) event.getRawX();
        final int Y = (int) event.getRawY();
        switch (event.getAction() & MotionEvent.ACTION_MASK) {
            case MotionEvent.ACTION_DOWN:
                RelativeLayout.LayoutParams lParams = (RelativeLayout.LayoutParams) view.getLayoutParams();
                _xDelta = X - lParams.leftMargin;
                _yDelta = Y - lParams.topMargin;
                break;
            case MotionEvent.ACTION_UP:
                break;
            case MotionEvent.ACTION_POINTER_DOWN:
                break;
            case MotionEvent.ACTION_POINTER_UP:
                break;
            case MotionEvent.ACTION_MOVE:
                RelativeLayout.LayoutParams layoutParams = (RelativeLayout.LayoutParams) view.getLayoutParams();
                //layoutParams.leftMargin = X - _xDelta;
                layoutParams.topMargin = Y - _yDelta;
                /*layoutParams.rightMargin = 0 - 250;
                layoutParams.bottomMargin = 0 - 250;*/
                view.setLayoutParams(layoutParams);
                break;
        }
        return false;
    }

    public void actualizar_verison(){
        RequestQueue queue = Volley.newRequestQueue(this);
        String url ="https://app.prestan2.com/v7/apk_versions/app_version.php";
        String versionName = BuildConfig.VERSION_NAME;

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.i("Server",  ""+ response);
                        try {
                            JSONObject respObj = new JSONObject(response);
                            if(respObj.getString("actualizar") =="true"){
                               update_app();
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.i("Server",  "error: "+ error.getMessage());

            }
        }){
            protected Map<String, String> getParams(){
                Map<String, String> postData = new HashMap<>();
                postData.put("app_version", versionName );
                return postData;
            }
        };
        queue.add(stringRequest);
    }


    private void startNewService(){
        boolean checkPermission = true;
        boolean permission = true;
        if (checkPermission) {
            Set<String> requiredPermissions = new HashSet<>();
            if (ContextCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                requiredPermissions.add(Manifest.permission.ACCESS_FINE_LOCATION);
            }
            permission = requiredPermissions.isEmpty();
            if (!permission) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    requestPermissions(requiredPermissions.toArray(new String[requiredPermissions.size()]), PERMISSIONS_REQUEST_LOCATION);
                }
                return;
            }
        }

        if (permission) {
            ContextCompat.startForegroundService(getApplicationContext(), new Intent(main, TrackingService.class));
            alarmManager.setInexactRepeating(AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    ALARM_MANAGER_INTERVAL, ALARM_MANAGER_INTERVAL, alarmIntent);
           Log.i("startNewService","ENTRO");
        }

    }


    @Override
    protected void onResume() {
        super.onResume();
        try{
            try{
                db = new DB(main);
                db.abrir();
                perTipo = db.getPerTipo();
            }catch (Exception e){}finally {
                try{
                    db.cerrar();
                }catch (Exception e){}
            }
        }catch (Exception e){
            Log.e("IUerr", "" + e.getMessage());
            Log.e("IUerr", "" + e.getMessage());
        }
        if(perTipo != null && perTipo.getGps() == 1){
            managerGPS = (LocationManager) getSystemService( Context.LOCATION_SERVICE );
            if ( !managerGPS.isProviderEnabled( LocationManager.GPS_PROVIDER ) ) {
                activarGPS();
            }
        }
    }

    @Override
    protected void onPause() {

        super.onPause();
    }

    @Override
    protected void onDestroy() {
//        startForegroundLocation();
        super.onDestroy();
    }

    public void activarGPS() {

        if(dialogGPS == null){
            alertBuilderGPS = new AlertDialog.Builder(this);
            alertBuilderGPS.setMessage("El GPS esta desactividado. Debe de activarlo para continuar");
            alertBuilderGPS.setCancelable(false);
            alertBuilderGPS.setPositiveButton("" +
                    "Si", new DialogInterface.OnClickListener() {
                public void onClick(@SuppressWarnings("unused") final DialogInterface dialog, @SuppressWarnings("unused") final int id) {
                    startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS));
                    dialogGPS.dismiss();
                }
            });
            alertBuilderGPS.setNegativeButton("No", new DialogInterface.OnClickListener() {
                public void onClick(final DialogInterface dialog, @SuppressWarnings("unused") final int id) {
                    dialogGPS.dismiss();
                    dialog.cancel();
                    java.lang.System.exit(0);
                }
            });
            dialogGPS = alertBuilderGPS.create();
            dialogGPS.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override
                public void onDismiss(DialogInterface dialogInterface) {
                    dialogGPS = null;
                }
            });
            dialogGPS.show();
        }
    }


    public static String getDeviceImei(Context ctx) {
        TelephonyManager telephonyManager = (TelephonyManager) ctx.getSystemService(Context.TELEPHONY_SERVICE);
        if (android.os.Build.VERSION.SDK_INT >= 26) {

            return telephonyManager.getImei();
        }
        return telephonyManager.getDeviceId();
    }

    private  String carpeta(){
        String sSDpath = null;
        File   fileCur = null;
        for( String sPathCur : Arrays.asList( "ext_card", "external_sd", "ext_sd", "external", "extSdCard",  "externalSdCard")) // external sdcard
        {
            fileCur = new File( "/mnt/", sPathCur);
            if( fileCur.isDirectory() && fileCur.canWrite())
            {
                sSDpath = fileCur.getAbsolutePath();
                break;
            }
        }
        fileCur = null;
        if( sSDpath == null)  sSDpath = Environment.getExternalStorageDirectory().getAbsolutePath();
        Log.i("carpeta", "" + sSDpath);

        return sSDpath;

    }


    public ImageView getImgQR() {
        return imgQR;
    }

    public Impresion getImpresion() {
        return impresion;
    }

    public boolean isModoPrint() {
        return modoPrint;
    }

    public void setModoPrint(boolean modoPrint) {
        this.modoPrint = modoPrint;
    }

    public String getAndroidID() {
        return androidID;
    }

    public static String getEmpresa() {
        return empresa;
    }

    public static  void setEmpresa(String empresa) {
        MainActivity.empresa = empresa;
    }


    private final class RunImpresion implements Runnable{

        private String[] factura;

        @Override
        public void run() {
            //synchronized (this){

            //while(true){

            try{
                deleteCache();
            }catch (Exception e){}
            try {
                try{
                    db = new DB(main);
                    db.abrir();
                    dispositivo = db.getDispositivo();
                    factura = db.getColas();
                    db.cerrar();
                }catch (Exception e){}

                main.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {

                        if(factura != null && modoPrint){
                            modoPrint = false;
                            if(bluetooth == null){
                                bluetooth = new Bluetooth(MainActivity.this);
                            }/*else{
                                bluetooth.cerrar();
                                bluetooth = null;
                                bluetooth = new Bluetooth(Main.this);

                            }*/
                            //bluetooth.setTempUUID(TEST_UUID);
                            if(bluetooth.isDisponible()){
                                if(!dispositivo.equals("")){
                                    bluetooth.seleccionarDispositivo(dispositivo);
                                    if(bluetooth.abrir()){
                                        Toast.makeText(main, "Imprimiendo", Toast.LENGTH_SHORT).show();
                                        impresion = new Impresion(bluetooth);

                                        if(!factura[0].equals("")){
                                            try {
                                                imgQR.setImageBitmap(QR.encodeAsBitmap
                                                        (factura[0]));
                                            } catch (Exception e) {
                                                e.printStackTrace();
                                            }
                                            ImagenesAimprimir.setPrintQR(true);
                                        }else{
                                            ImagenesAimprimir.setPrintQR(false);
                                        }
                                        impresion.setMain(main);
                                        impresion.setImgLogo(imgLogo);
                                        impresion.setImgQR(imgQR);
                                        impresion.setLyoutLogo(lyoutLogo);
                                        impresion.setLyoutQR(lyoutQR);
                                        impresion.setFactura(factura[1]);
                                        impresion.execute();
                                        factura = null;
                                        try{
                                            db = new DB(main);
                                            db.abrir();
                                            db.eliminarColas();
                                            db.cerrar();
                                        }catch (Exception e){}
                                    }else{
                                        new AlertDialog.Builder(main)
                                                .setTitle("Lo setimos!")
                                                .setMessage(":( Verifique la impresora e Intente nuevamente.")
                                                .setPositiveButton("Aceptar", new DialogInterface.OnClickListener() {
                                                    @Override
                                                    public void onClick(DialogInterface dialogInterface, int i) {
                                                    }
                                                })
                                                .show();
                                    }
                                }else{
                                    new AlertDialog.Builder(MainActivity.this)
                                            .setTitle("Sorry!")
                                            .setMessage(":( Try again.")
                                            .setPositiveButton("Aceptar", new DialogInterface.OnClickListener() {
                                                @Override
                                                public void onClick(DialogInterface dialogInterface, int i) {
                                                }
                                            })
                                            .show();
                                }
                            }
                        }
                    }
                });

            } catch (Exception e) {
                //Log.e("FacturaError", "" + e.getMessage());
            }
        }
    }

    public void settingDispositivos(){

        if(bluetooth != null){
            bluetooth.cerrar();
            bluetooth = null;
        }

        inDipositivos = new Intent(main, Dispositivos.class);
        startActivity(inDipositivos);
    }

    public static boolean isBluetoothHeadsetConnected() {

        BluetoothAdapter mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        return mBluetoothAdapter != null && mBluetoothAdapter.isEnabled()
                && mBluetoothAdapter.getProfileConnectionState(BluetoothHeadset.HEADSET) == BluetoothHeadset.STATE_CONNECTED;
    }

    public void salir(){

        if(bluetooth != null){
            bluetooth.cerrar();
            bluetooth = null;
        }

        java.lang.System.exit(0);
    }

    @Override
    protected void onStart() {
        //startNewService();
        super.onStart();
        cacheLimpiar();
    }

    public void deleteCache() {
        try {
            File dir = main.getCacheDir();
            Log.e("cacheDir", "" + dir);
            deleteDir(dir);
        } catch (Exception e) {}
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

    public void inicialHilo(){

        runImpresion = new RunImpresion();
        hilo = new Thread(runImpresion);
        hilo.start();
    }

    public void terminarHilo(){

        //Log.e("AbrirCerrar", "HiloCerrar");
        try{
            hilo.interrupt();
            hilo = null;
        }catch (Exception e){
            Log.e("AbrirCerrarHi", "" + e.getMessage());
        }
    }

    public void enviarSMS(String phoneNumber, String message)
    {
        String SENT = "SMS_SENT";
        String DELIVERED = "SMS_DELIVERED";

        PendingIntent sentPI = PendingIntent.getBroadcast(this, 0, new Intent(SENT), 0);

        PendingIntent deliveredPI = PendingIntent.getBroadcast(this, 0, new Intent(DELIVERED), 0);

        //---when the SMS has been sent---
        registerReceiver(new BroadcastReceiver(){
            @Override
            public void onReceive(Context arg0, Intent arg1) {
                switch (getResultCode())
                {
                    case Activity.RESULT_OK:
                        Toast.makeText(getBaseContext(), "Mensaje enviado.", Toast.LENGTH_SHORT).show();
                        break;
                    case SmsManager.RESULT_ERROR_GENERIC_FAILURE:
                        Toast.makeText(main, "Se ha producido un error al enviar.", Toast.LENGTH_SHORT).show();
                        break;
                    case SmsManager.RESULT_ERROR_NO_SERVICE:
                        Toast.makeText(main, "Sin servicio", Toast.LENGTH_SHORT).show();
                        break;
                    case SmsManager.RESULT_ERROR_NULL_PDU:
                        Toast.makeText(main, "Se ha producido un error al enviar.", Toast.LENGTH_SHORT).show();
                        break;
                    case SmsManager.RESULT_ERROR_RADIO_OFF:
                        Toast.makeText(main, "Se ha producido un error al enviar.", Toast.LENGTH_SHORT).show();
                        break;
                }
            }
        }, new IntentFilter(SENT));

        //---when the SMS has been delivered---
        registerReceiver(new BroadcastReceiver(){
            @Override
            public void onReceive(Context arg0, Intent arg1) {
                switch (getResultCode())
                {
                    case Activity.RESULT_OK:
                        Toast.makeText(main, "SMS Liverado", Toast.LENGTH_SHORT).show();
                        break;
                    case Activity.RESULT_CANCELED:
                        Toast.makeText(main, "El mensaje no pudo ser enviado.", Toast.LENGTH_SHORT).show();
                        break;
                }
            }
        }, new IntentFilter(DELIVERED));

        SmsManager sms = SmsManager.getDefault();
        sms.sendTextMessage(phoneNumber, null, message, sentPI, deliveredPI);
    }

    /*   public void limpiarCache(){

           try{
               FileUtils.deleteQuietly(main.getCacheDir());
           }catch (Exception e){
               Log.e("ErrorC", "" + e.getMessage());
           }
       }
   */
    public void cacheLimpiar(){

        try{
            deleteDir(main.getCacheDir());
        }catch (Exception e){
            Log.e("CacheEr", "" + e.getMessage());
        }
    }

    public void loginFirebase(){ //final String usuario, final String clave
        mAuth.signInWithEmailAndPassword("permon@prestan2.com", "Prestan2123456.")
                .addOnCompleteListener(main, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            databaseFirebase= FirebaseDatabase.getInstance();
                            Log.i("FIREBASE_LOGOUT","LOG IN : SIGO LOGEADO");

                            try{
                                db = new DB(main);
                                db.abrir();
                                perTipo = db.getPerTipo();
                                if(perTipo != null){

                                    referenciaFirebase = databaseFirebase.getReference( "coordenadas2");
                                    Log.i("REFERENCE","refere: " + referenciaFirebase);
                                    Log.i("FIREBASE_USER","Usuario : " + perTipo.getNombre());
                                    startNewService(); //llamar servicio en segundo plano cuando hay login
                                    intervalo_GPS(1000); // 1 segu
                                }
                            }catch (Exception e){
                                Log.e("EXCEPCIONFIRE","" + e.getMessage());
                            }
                            finally {
                                try {
                                    db.cerrar();
                                } catch (Exception e){
                                }
                            }

                        } else {
                            try{
                                try{
                                    throw task.getException();
                                }catch (FirebaseNetworkException e){
                                    //  lblError.setText("Verifique su conexion a internet.");
                                }catch (FirebaseAuthInvalidUserException e){
                                    // lblError.setText("Usuario invalido.");
                                }catch (Exception e){
                                    //lblError.setText("La clave es incorrecta.");
                                }
                            }catch (Exception e){
                                //lblError.setText("Intentelo nuevomente..");
                            }
                        }
                    }
                });
    }

    public void logoutfirebase(){ //final String usuario, final String clave

        try{
            if(isMyServiceRunning(TrackingService.class)){
                try{
                    db = new DB(main);
                    db.abrir();
                    db.eliminarPerTipo();
                }catch (Exception e){}finally {
                    try{
                        db.cerrar();
                    }catch (Exception e){}
                }
                try {
                    mAuth.getInstance().signOut();
                    Log.i("FIREBASE_LOGOUT"," entro: " );
                    intentServicio = new Intent(this, TrackingService.class);
                    stopService(intentServicio);
                    stopHandler();
                }catch (Exception e){
                    Log.i("FIREBASE_LOGOUT","No entro: " + e.getMessage());
                }

            }
        }catch (Exception e){}
    }

    public void intervalo_GPS( int milsec){
        final Handler h = new Handler();
        h.postDelayed(new Runnable()
        {
            @Override
            public void run()
            {
                Log.i("test_interval","probando...");
//                startNewService(); // Invoca el serivicio en segundo plano
                h.postDelayed(this, milsec);
            }
        }, milsec); // Se llamara el servicio cada 10min
    }

    public void stopHandler() {

    }
    public static MainActivity getMain(){

        return main;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);
        Cursor cursor = null;
        int idx = 0;
        //String result = null;
        try {
            switch (requestCode) {
                case 0:
                    bm = MediaStore.Images.Media.getBitmap(main.getContentResolver(), data.getData());
                    cursor = getContentResolver()
                            .query(data.getData(), null, null, null, null);
                    cursor.moveToFirst();
                    idx = cursor.getColumnIndex(MediaStore.Audio.Media.DATA);
                    resultSrc = cursor.getString(idx);
                    cursor.close();
                    bm = ExifUtil.rotateBitmap(resultSrc, bm);
                    break;
                case 1:
                    bm = MediaStore.Images.Media.getBitmap(main.getContentResolver(), data.getData());
                    cursor = getContentResolver()
                            .query(data.getData(), null, null, null, null);
                    cursor.moveToFirst();
                    idx = cursor.getColumnIndex(MediaStore.Audio.Media.DATA);
                    resultSrc = cursor.getString(idx);
                    cursor.close();
                    bm = ExifUtil.rotateBitmap(resultSrc, bm);
                    break;
            }

            BitmapFactory.Options bmOptions = new BitmapFactory.Options();
            bmOptions.inJustDecodeBounds = true;
            bmOptions.inSampleSize = 1;
            bmOptions.inPreferredConfig = Bitmap.Config.ARGB_8888;
            bmOptions.inJustDecodeBounds = false;

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bm.compress(Bitmap.CompressFormat.JPEG, 50, baos); //80
            final byte[] foto = baos.toByteArray();
            final String imageString = Base64.encodeToString(foto, Base64.DEFAULT);

            if (urlTemp != null) {
                StringRequest request = new StringRequest(Request.Method.POST, urlTemp, new Response.Listener<String>() {
                    @Override
                    public void onResponse(String s) {

                        //Log.e("RespIMagen", "" + s);
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError volleyError) {
                        //Toast.makeText(MainActivity.this, "Some error occurred -> "+volleyError, Toast.LENGTH_LONG).show();;
                    }
                }) {
                    //adding parameters to send
                    @Override
                    protected Map<String, String> getParams() {
                        Map<String, String> parameters = new HashMap<String, String>();
                        parameters.put("image", imageString);
                        return parameters;
                    }
                };

                RequestQueue rQueue = Volley.newRequestQueue(main);
                rQueue.add(request);
            } else {
                handlerControl.enviarImg64(imageString);
            }
            //try{
            //sending image to server
        } catch (Exception e) {
        }

        // }catch (Exception e){
        //   Log.e("ErorFoto", "" + e.getMessage());
        //}
    }

        public void tomarImagen(String url){

        urlTemp = url;
        try{
            /*archivos = new Archivos(main);
            Intent camara_intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            camara_intent.putExtra(MediaStore.EXTRA_OUTPUT, Uri.fromFile(archivos.getFile("tlc_pf.jpg")));
            startActivityForResult(camara_intent, CAM_REQUEST);*/

            Intent pickPhoto = new Intent(Intent.ACTION_PICK,
                    android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(pickPhoto , 0);
        }catch (Exception e){
            Log.e("Camara", "" + e.getMessage());
        }
    }

    // Base64
    public void tomarImagen(){

        urlTemp = null;
        try{
            Intent pickPhoto = new Intent(Intent.ACTION_PICK,
                    android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(pickPhoto , 0);
        }catch (Exception e){
            Log.e("Camara", "" + e.getMessage());
        }
    }

    // Base64
    public void camara(){

        urlTemp = null;
        try{
            archivos = new Archivos(main);
            Intent camara_intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            startActivityForResult(camara_intent, CAM_REQUEST);
        }catch (Exception e){
            Log.e("Camara", "" + e.getMessage());
        }
    }

    private boolean isMyServiceRunning(Class<?> serviceClass) {
        ActivityManager manager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (serviceClass.getName().equals(service.service.getClassName())) {
                return true;
            }
        }
        return false;
    }
    protected static double getBatteryLevel(Context context) {
        Intent batteryIntent = context.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (batteryIntent != null) {
            int level = batteryIntent.getIntExtra(BatteryManager.EXTRA_LEVEL, 0);
            int scale = batteryIntent.getIntExtra(BatteryManager.EXTRA_SCALE, 1);
            return (level * 100.0) / scale;
        }
        return 0;
    }



}
