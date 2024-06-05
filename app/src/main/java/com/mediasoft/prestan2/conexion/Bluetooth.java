package com.mediasoft.prestan2.conexion;

import android.annotation.TargetApi;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Intent;
import android.os.Build;
import android.os.ParcelUuid;
import android.util.Log;

import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;

import com.mediasoft.prestan2.db.DB;
import com.mediasoft.prestan2.db.Dispositivo;

/**
 * Created by Ezequiel on 12/14/2014.
 */
public class Bluetooth {

    private BluetoothAdapter mBluetoothAdapter;
    private BluetoothSocket mmSocket;
    private BluetoothDevice mmDevice;
    private OutputStream mmOutputStream;
    private Set<BluetoothDevice> pairedDevices;
    private Intent enableBluetooth;
    private Activity main;
    private ArrayList<Dispositivo> dispositivos;
    private DB db;
    private UUID tempUUID;

    public Bluetooth(Activity main){

        this.main = main;
        mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
    }

    public BluetoothAdapter getmBluetoothAdapter(){

        return mBluetoothAdapter;
    }

    public boolean isDisponible(){

        if (!mBluetoothAdapter.isEnabled()) {
            enableBluetooth = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            main.startActivityForResult(enableBluetooth, 0);
        }
        return mBluetoothAdapter.isEnabled();
    }

    @TargetApi(Build.VERSION_CODES.ICE_CREAM_SANDWICH_MR1)
    public ArrayList<Dispositivo> buscarDispositivo(){

        dispositivos = new ArrayList<Dispositivo>();

        try {
            pairedDevices = mBluetoothAdapter.getBondedDevices();
            if(pairedDevices.size() > 0){
                for (BluetoothDevice device : pairedDevices) {
                    dispositivos.add(new Dispositivo(device.getName(), device.getAddress()));
//                    Log.i("pairedDevices", "pairedDevices FOR2 " + device.getUuids());
//                    if(device.getUuids()[0].getUuid().toString().equals("00001101-0000-1000-8000-00805f9b34fb")){
//
//                    }
//                    if(device.getUuids() != null){
//
//                    }
                }
            }
        } catch (NullPointerException e) {
            Log.e("ErrorDispo", "" + e.getMessage());
        } catch (Exception e) {
            Log.e("ErrorDispo2", "" + e.getMessage());
            //e.printStackTrace();
        }

        return dispositivos;
    }

    public void seleccionarDispositivo(String temp){

        try{
            if(!temp.equals("")){
                pairedDevices = mBluetoothAdapter.getBondedDevices();
                if(pairedDevices.size() > 0){
                    for (BluetoothDevice device : pairedDevices) {
                        if(device.getAddress().equals(temp)){
                            mmDevice = device;
                            break;
                        }
                    }
                }
            }
        }catch (Exception e){
            Log.e("OKkk", "" +e.getMessage());
        }
    }

    @TargetApi(Build.VERSION_CODES.ICE_CREAM_SANDWICH_MR1)
    public boolean abrir(){

        boolean conectado = true;

        if(mmSocket != null && mmSocket.isConnected()){
            return true;
        }

        try {
            // Standard SerialPortService ID
            UUID uuid = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
            //mmSocket = mmDevice.createInsecureRfcommSocketToServiceRecord(uuid);
            if(tempUUID == null){
                mmSocket = mmDevice.createRfcommSocketToServiceRecord(uuid);
            }else{
                for (ParcelUuid a : mmDevice.getUuids()){
                    Log.e("UUIIDD", "" + a.getUuid().toString().substring(0, 8));
                    if(a.getUuid().toString().substring(0, 8).equals("00001101")){
                        tempUUID = a.getUuid();
                        break;
                    }
                }
                mmSocket = mmDevice.createRfcommSocketToServiceRecord(tempUUID);
            }
            mmSocket.connect();

            if(mmSocket.isConnected()){
                mmOutputStream = mmSocket.getOutputStream();
            }else{
                conectado = false;
            }
        } catch (Exception e) {
            Log.e("EstadoBlueToothInterno", "" + e.getMessage());

            conectado = false;
        }

        return conectado;
    }



    public void enviarData(byte[] data){

        try {
            mmOutputStream.write(data);
        } catch (Exception e) {
            Log.e("Escribiendo", "" + e.getMessage());
        }
    }


    public void cerrar(){

        try{
            mmSocket.getRemoteDevice();
        }catch (Exception e){
            Log.e("BT error", "" + e.getMessage());
        }
        try {
            mmOutputStream.close();
            mmSocket.close();
            //myLabel.setText("Bluetooth Closed");
        } catch (Exception e) {
            Log.e("BT error2", "" + e.getMessage());
        }

        mmSocket = null;
        mmOutputStream = null;

    }

    public void setTempUUID(UUID tempUUID) {
        this.tempUUID = tempUUID;
    }
}
