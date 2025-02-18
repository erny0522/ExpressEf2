package com.mediasoft.prestan2.control;

import android.os.Handler;
import android.util.Log;
import com.mediasoft.prestan2.MainActivity;
public class Intervalos {
    private int milisegundos =0;
    MainActivity activity;
    public  Intervalos(int milisegundos){
        this.milisegundos = milisegundos;
    }

    public void repetir_intervalor(boolean stop ){

        boolean seguir = false;

        final Handler h = new Handler();

        if(stop == true){
            h.postDelayed(new Runnable()
            {
                @Override
                public void run()
                {
                    Log.i("test_interval","probando...");

                //startNewSer   vice(); // Invoca el serivicio en segundo plano
                    h.postDelayed(this, 3000);
                }
            }, 3000); // Se llamara el servicio cada 10min

        }
        }

}
