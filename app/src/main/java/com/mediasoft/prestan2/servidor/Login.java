package com.mediasoft.prestan2.servidor;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Created by EzequielDC on 3/23/2017.
 */

public class Login {

    private  HttpURLConnection con;
    private String parametros;
    private JSONObject respuesta;
    private URL obj;
    private OutputStream os;
    private int responseCode;
    private BufferedReader in;
    private String inputLine;
    private StringBuffer response;
    private Login login;
    private int tipoActivity;
    private String msj;
    private boolean entrar;
    private String data;
    private File file;
    private String ext;
    private String extCar;
    private String idUsuarioCliente;

}
