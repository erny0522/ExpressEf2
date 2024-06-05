package com.mediasoft.prestan2.conexion;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;

/**
 * Created by Ezequiel on 9/23/2014.
 */
public class Conexion {

    private Context getApp;
    private ConnectivityManager verificar;
    private NetworkInfo[] info;

    public Conexion(Context app){

        getApp = app;
    }

    public boolean conectado(){

        boolean conectado = false;

        verificar = (ConnectivityManager) getApp.getSystemService(Context.CONNECTIVITY_SERVICE);
        info = verificar.getAllNetworkInfo();

        for(int i = 0; i < 2; i++){
            if(info[i].getState() == NetworkInfo.State.CONNECTED){
                conectado = true;
            }
        }

        verificar = null;
        info = null;

        return conectado;
    }
}
