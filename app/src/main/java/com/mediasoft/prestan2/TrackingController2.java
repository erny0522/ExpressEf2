package com.mediasoft.prestan2;

import static com.mediasoft.prestan2.MainActivity.REQUEST_CODE;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.telephony.CellInfo;
import android.telephony.CellInfoCdma;
import android.telephony.CellInfoGsm;
import android.telephony.CellInfoLte;
import android.telephony.CellInfoWcdma;
import android.telephony.CellSignalStrengthCdma;
import android.telephony.CellSignalStrengthGsm;
import android.telephony.CellSignalStrengthLte;
import android.telephony.CellSignalStrengthWcdma;
import android.telephony.TelephonyManager;
import android.util.Log;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.mediasoft.prestan2.db.DB;
import com.mediasoft.prestan2.modelo.PerTipo;
import com.mediasoft.prestan2.servidor.FirebaseServices;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
public class TrackingController2 implements PositionProvider.PositionListener, NetworkManager.NetworkHandler {

    private static final String TAG = TrackingController2.class.getSimpleName();
    private static final int RETRY_DELAY = 30 * 1000;
    private static final long MIN_TIME_BETWEEN_UPDATES = 2 * 1000; // 5 segundos
    private static final float MIN_DISTANCE_CHANGE_FOR_UPDATES = 0; // 5 metros
    private Handler handler;
    private static Context context;
    private TrackingController2 trackingController;
    private FirebaseDatabase databaseFirebase;
    private DatabaseReference referenciaFirebase;
    private PerTipo perTipo;
    private DB db;
    private LocationManager locationManager;
    private boolean isServiceRunning;
    private LocationListener locationListener;

    private  Position position;


    private List<LocationUpdateListener> listeners = new ArrayList<>();

    public void addLocationListener(LocationUpdateListener listener) {
        Log.d(TAG, "Listener agregado: " + listener.hashCode());
        listeners.add(listener);
    }

    public void removeLocationListener(LocationUpdateListener listener) {
        listeners.remove(listener);
    }

    public interface LocationUpdateListener {
        void onLocationUpdated(Position position);
        void onLocationError(String error);
    }

    public TrackingController2(Context context) {
        this.context = context;
        this.handler = new Handler(Looper.getMainLooper());
        this.locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);

        try {
            databaseFirebase = FirebaseDatabase.getInstance();
            referenciaFirebase = databaseFirebase.getReference("coordenadas");
        } catch (Exception e) {
            Log.e(TAG, "Error al inicializar Firebase: " + e.getMessage());
        }
    }

        public void startTracking() {

        if (!isServiceRunning) {

            isServiceRunning = true;
            startForegroundService();
            startLocationUpdates();
        }
    }

    public void stopTracking() {
        isServiceRunning = false;
        stopForegroundService();
        stopLocationUpdates();
        listeners.clear();
    }

    private void startLocationUpdates() {
        Log.i(TAG, "Iniciando actualizaciones de ubicación...");
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Log.e(TAG, "Permisos de ubicación no concedidos.");
            return; // Detener la ejecución si no hay permisos
        }

        // Obtener última ubicación conocida antes de comenzar las actualizaciones
        Location lastKnownLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
        if (lastKnownLocation != null) {
            Log.i(TAG, "Última ubicación conocida: " + lastKnownLocation);
            updatePosition(lastKnownLocation);
            sendDataToFirebase(lastKnownLocation);
        }


        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                Log.i(TAG, "Nueva ubicación recibida: " + location);
                updatePosition(location);
                sendDataToFirebase(location);
            }

            @Override
            public void onStatusChanged(String provider, int status, Bundle extras) {}

            @Override
            public void onProviderEnabled(String provider) {}

            @Override
            public void onProviderDisabled(String provider) {}
        };
        locationManager.requestLocationUpdates(
                LocationManager.NETWORK_PROVIDER,
                MIN_TIME_BETWEEN_UPDATES,
                MIN_DISTANCE_CHANGE_FOR_UPDATES,
                locationListener
        );

        locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                MIN_TIME_BETWEEN_UPDATES,
                MIN_DISTANCE_CHANGE_FOR_UPDATES,
                locationListener
        );
    }


    private void stopLocationUpdates() {
        if (locationListener != null) {
            locationManager.removeUpdates(locationListener);
            locationListener = null;
        }
    }

    private void startForegroundService() {
        Intent intent = new Intent(context, TrackingService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent);
        }
    }

    private void stopForegroundService() {
        Intent intent = new Intent(context, TrackingService.class);
        context.stopService(intent);
    }

    private static int getSignalDbm(Context context) {
        int dbm = -1;
        int level = 0;
        try {
            TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
            List<CellInfo> cellInfoList;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                if (tm == null) {
                    return 0;
                }
                cellInfoList = tm.getAllCellInfo();
                if (null != cellInfoList) {
                    for (CellInfo cellInfo : cellInfoList) {
                        if (cellInfo instanceof CellInfoGsm) {
                            Log.i("CELL_INFO","ES GSM");
                            CellSignalStrengthGsm cellSignalStrengthGsm = ((CellInfoGsm) cellInfo).getCellSignalStrength();
                            dbm = cellSignalStrengthGsm.getDbm();
                            level = cellSignalStrengthGsm.getLevel();
                        } else if (cellInfo instanceof CellInfoCdma) {
                            Log.i("CELL_INFO","ES CDMA");
                            CellSignalStrengthCdma cellSignalStrengthCdma =
                                    ((CellInfoCdma) cellInfo).getCellSignalStrength();
                            dbm = cellSignalStrengthCdma.getDbm();
                            level = cellSignalStrengthCdma.getLevel();
                        } else if (cellInfo instanceof CellInfoLte) {
                            Log.i("CELL_INFO","ES LTE");
                            CellSignalStrengthLte cellSignalStrengthLte = ((CellInfoLte) cellInfo).getCellSignalStrength();
                            dbm = cellSignalStrengthLte.getDbm();
                            level = cellSignalStrengthLte.getLevel();

                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
                            if (cellInfo instanceof CellInfoWcdma) {
                                   /* Log.i("CELL_INFO","ES WDCMA");
                                    Log.i("CELL_INFO","DBM: " + dbm);*/
                                CellSignalStrengthWcdma cellSignalStrengthWcdma =
                                        ((CellInfoWcdma) cellInfo).getCellSignalStrength();
                                dbm = cellSignalStrengthWcdma.getDbm();
                                level = cellSignalStrengthWcdma.getLevel();
                            }
                        }
                    }
                }
            }

        } catch (Exception e) {
            Log.i(TAG, e.toString());
        }
        Log.i("CELL_INFO","LEVEL: " + level);
        Log.i("CELL_INFO","DBM: "+ dbm);
        return level;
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

    public static String getDeviceImei(Context ctx) {

        String deviceId;
        if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            deviceId = Settings.Secure.getString(
                    context.getContentResolver(),
                    Settings.Secure.ANDROID_ID);
        } else {
            final TelephonyManager mTelephony = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
            if (mTelephony.getImei() != null) {
                deviceId = mTelephony.getImei();
            } else {
                deviceId = Settings.Secure.getString(
                        context.getContentResolver(),
                        Settings.Secure.ANDROID_ID);
            }
        }
        return deviceId;
    }

    public Position getCurrentPosition() {
        return position;
    }

    private void updatePosition(Location location) {
        // Actualiza los datos de la ubicación aquí
        Log.i(TAG, "Actualizando ubicación: " + location);
        position = new Position();

        if (location != null) {
            Log.d(TAG, "Notificando a " + listeners.size() + " listeners");

            position.setLatitude(location.getLatitude());
            position.setLongitude(location.getLongitude());
            position.setAltitude(location.getAltitude());
            position.setAccuracy(location.getAccuracy());
            position.setSpeed((int) location.getSpeed() * 3600 / 1000);
            position.setBattery(getBatteryLevel(context));
            position.setTimestamp(ServerValue.TIMESTAMP);
            position.setSenal(getSignalDbm(context));
            try {
                position.setImei(getDeviceImei(context));
            } catch (Exception e) {
                Log.e("IMEI_ERROR", "" + e.getMessage());
            }
            try {
                db = new DB(context);
                db.abrir();
                perTipo = db.getPerTipo();
                if (perTipo != null) {
                    position.setId(perTipo.getIdRemote());
                    position.setDispositivo(perTipo.getNombre());
                }
            } catch (Exception e) {
                Log.e(TAG, "Error al obtener datos de la base de datos local", e);
            } finally {
                try {
                    if (db != null) db.cerrar();
                } catch (Exception e) {
                    Log.e(TAG, "Error al cerrar la base de datos local", e);
                }
            }

            // Notifica a todos los listeners registrados
            for (LocationUpdateListener listener : listeners) {
                Log.i(TAG, "Listener ubicación: " + location);
                listener.onLocationUpdated(position);
            }
        }
    }

    private void sendDataToFirebase(Location location) {
        if (position != null && perTipo != null) {
            try {
                FirebaseServices.enviarCoordenadas(position, perTipo);
            } catch (Exception e) {
                Log.e(TAG, "Error al enviar coordenadas a Firebase", e);
            }
        }
    }

    @Override
    public void onNetworkUpdate(boolean isOnline) {

    }

    @Override
    public void onPositionUpdate(Position position) {
        Log.i(TAG, "Actualizando ubicación: " + position);

    }

    @Override
    public void onPositionError(Throwable error) {

    }
}