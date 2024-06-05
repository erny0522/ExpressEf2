package com.mediasoft.prestan2;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;

import com.mediasoft.prestan2.conexion.Bluetooth;
import com.mediasoft.prestan2.db.DB;
import com.mediasoft.prestan2.db.Dispositivo;


public class Dispositivos extends Activity implements View.OnClickListener {

    private Intent main;
    private Bluetooth bluetooth;
    private TextView[] txtView;
    private TextView[] txtEspacio;
    private TextView txtTitulo;
    private LinearLayout layoutDispositivos;
    private LinearLayout layoutConfig;
    private ScrollView scroll;
    private int total;
    private Button btnRefresh;
    private Button btnCerrar;
    private AlertDialog.Builder alerta;
    private AlertDialog dialogo;
    private ArrayList<Dispositivo> dispositivos;
    private DB db;
    private int index = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dispositivos);

        this.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        /*bluetooth = new Bluetooth(this);
        bluetooth.isDisponible();*/
        scroll = (ScrollView) findViewById(R.id.scrollView);
        // Desplegar dispositivos
        desplegar();

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.dispositivos, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();
        if (id == R.id.action_settings) {

            volver();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void desplegar(){

        layoutDispositivos = (LinearLayout) findViewById(R.id.layoutDispositivo);
        layoutConfig = (LinearLayout) findViewById(R.id.layoutConfig);
        layoutDispositivos.removeAllViews();
        btnRefresh = (Button) findViewById(R.id.btnRefresh);
        btnRefresh.setOnClickListener(this);

        btnCerrar = (Button)findViewById(R.id.btnCerrar);
        btnCerrar.setOnClickListener(this);

        if(layoutDispositivos.getChildCount() > 0){
            layoutDispositivos.removeAllViews();
        }

        bluetooth = new Bluetooth(this);
        if(bluetooth.isDisponible()){
            dispositivos = bluetooth.buscarDispositivo();
            total = dispositivos.size();
            if(total > 0){
                Log.i("total if", "total " + total);
                txtView = new TextView[total];
                txtEspacio = new TextView[total];
                for(int i = 0; i < total; i++){
                    txtView[i] = new TextView(this);
                    txtView[i].setBackgroundResource(R.drawable.style_color_onck_list);
                    txtView[i].setText(dispositivos.get(i).getNombre() + " " + dispositivos.get(i).getDireccion());
                    txtView[i].setTextSize(17);
                    txtView[i].setTextColor(Color.BLACK);
                    txtView[i].setOnClickListener(this);
                    layoutDispositivos.addView(txtView[i]);
                    // Espacio
                    txtEspacio[i] = new TextView(this);
                    txtEspacio[i].setTextSize(10);
                    layoutDispositivos.addView(txtEspacio[i]);
                }
            }else{
                txtView = new TextView[1];
                txtView[0] = new TextView(this);
                txtView[0].setText("El printer tiene que estar sincronizado.");
                layoutDispositivos.addView(txtView[0]);
            }
        }else{
            txtView = new TextView[1];
            txtView[0] = new TextView(this);
            txtView[0].setText("Turn on the bluetooth.");
            layoutDispositivos.addView(txtView[0]);
        }
    }

    @Override
    public void onClick(View view) {

        if(view.getId() == R.id.btnRefresh){
            desplegar();
        }else if(view.getId() == R.id.btnCerrar){
            volver();
        }else{
            for(int i = 0; i < total; i++){
                if(txtView[i].getTop() == view.getTop()){
                    index = i;
                    alerta = new AlertDialog.Builder(this);
                    alerta.setTitle("Selected Printer");
                    alerta.setMessage(txtView[i].getText());
                    alerta.setPositiveButton("Aceptar", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {

                            try{
                                db = new DB(getApplication());
                                db.abrir();
                                db.insertar(dispositivos.get(index));
                                db.close();
                                volver();
                            }catch (Exception e){
                                Log.e("Error ", "" + e.getMessage());
                            }

                            dialogo.dismiss();
                        }
                    });
                    alerta.setNegativeButton("Cancelar", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            dialogo.dismiss();
                        }
                    });
                    dialogo = alerta.create();
                    dialogo.show();
                }
            }
        }
    }

    public void volver(){

        main = new Intent(this, MainActivity.class);
        main.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(main);
        finish();
    }
}
