package com.mediasoft.prestan2.conexion;

import android.os.AsyncTask;
import android.util.Log;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;

import com.mediasoft.prestan2.impresora.Impresora;
import com.mediasoft.prestan2.json.Factura;

/**
 * Created by Ezequiel on 1/10/2016.
 */

public class Servidor extends AsyncTask<Void, Void, Void> {

    private String ubicacion = "bancadom";
    private String url;

    private String getRespServer;
    private HttpURLConnection con;
    private URL obj;
    private OutputStream os;
    private int responseCode;
    private BufferedReader in;
    private String inputLine;
    private StringBuffer response;

    private Factura facturas;

    private Impresora impresora;
    private Bluetooth bluetooth;

    public Servidor(String url, Bluetooth bluetooth){

        this.url = url;
        this.bluetooth = bluetooth;
    }

    @Override
    protected Void doInBackground(Void... params) {

        impresora = new Impresora();

        try{
            facturas = new Factura(obtenerJson(url));
            JSONObject factura = null;
            int cantidadLogo = 0;

            for(int i = 0; i < facturas.getCantidad(); i++) {
                cantidadLogo += 1;
                try {
                    factura = facturas.getFacturas().getJSONObject(i);
                    try {
                        if (cantidadLogo == 1) {
                            //optenerImagen("logo.png", factura.getString("logo"));
                            downloadFile(factura.getString("logo"), new File(ubicacion+ "/logo", "logo.png"), "logo");
                        }
                        bluetooth.enviarData(impresora.printImage(ubicacion+"/logo/"+"logo.png"));
                        if (cantidadLogo == facturas.getCantidad()) {
                            eliminarImagen("logo.png");
                        }
                        //optenerImagen("qr.png", factura.getString("qr"));
                        downloadFile(factura.getString("qr"), new File(ubicacion+"/firma", "qr.png"), "firma");
                        bluetooth.enviarData(impresora.printImage(ubicacion+"/firma/"+"qr.png"));
                        eliminarImagen("qr.png");
                        bluetooth.enviarData(factura.getString("factura").getBytes());
                    } catch (Exception e) {
                        Log.e("Jso", "" + e.getMessage());
                    }
                    System.gc();

                } catch (Exception e) {}
            }

            bluetooth.cerrar();
        }catch (Exception e){}

		cancel(true);
        return null;
    }

    // Almacenar imagen
    private void downloadFile(String url, File outputFile, String carpeta) {

        try {
            File directorio = new File(ubicacion+"/" + carpeta);
            if(!directorio.exists()){
                directorio.mkdir();
            }

            if(directorio.list() != null){
                for (String temp : directorio.list()){
                    new File(ubicacion+"/"+carpeta+"/" + temp).deleteOnExit();
                }
            }
            URL u = new URL(url);
            URLConnection conn = u.openConnection();
            int contentLength = conn.getContentLength();

            DataInputStream stream = new DataInputStream(u.openStream());

            byte[] buffer = new byte[contentLength];
            stream.readFully(buffer);
            stream.close();

            DataOutputStream fos = new DataOutputStream(new FileOutputStream(outputFile));
            fos.write(buffer);
            fos.flush();
            fos.close();
        } catch(Exception e) {
            Log.e("ImagenError", "" +e.getMessage());
        }
    }

    private void eliminarImagen(String imagen){

        File existe = new File(ubicacion + "/" + imagen);
        if(existe.exists()){
            existe.delete();
        }
    }

    private String obtenerJson(String url){

        try{
            obj = new URL(url);
            con = (HttpURLConnection) obj.openConnection();
            con.setRequestMethod("GET");

            responseCode = con.getResponseCode();
            responseCode = con.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                in = new BufferedReader(new InputStreamReader(con.getInputStream()));
                response = new StringBuffer();

                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();
                getRespServer = response.toString();
            }
        }catch (Exception e){}

        return getRespServer;
    }

    public void setUbicacion(String ubicacion){

        this.ubicacion = ubicacion;

    }
}