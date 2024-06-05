package com.mediasoft.prestan2.control;

import android.content.Context;

import java.io.File;

/**
 * Created by ezequieldc on 12/29/17.
 */

public class Archivos {

    private Context context;
    private String nombreDeArchivo;
    private File file;
    private String path;

    public Archivos(Context context){

        this.context = context;
        //path = this.context.getFilesDir() + "/" + Parametros.getPath();
        path = "sdcard/picture_demo";
    }


    public String getPath(){

        try{
            file = new File(path);

            if(!file.exists()){
                file.mkdirs();
            }
        }catch (Exception e){}

        return path;
    }


    public File getFile(String temp){

        file = new File(getPath(), temp);

        return file;
    }

    public File getFileSRC(String temp){

        file = new File(temp);

        return file;
    }
}
