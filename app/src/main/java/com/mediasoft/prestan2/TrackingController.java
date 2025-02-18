    /*
     * Copyright 2015 - 2019 Anton Tananaev (anton@traccar.org)
     *
     * Licensed under the Apache License, Version 2.0 (the "License");
     * you may not use this file except in compliance with the License.
     * You may obtain a copy of the License at
     *
     *     http://www.apache.org/licenses/LICENSE-2.0
     *
     * Unless required by applicable law or agreed to in writing, software
     * distributed under the License is distributed on an "AS IS" BASIS,
     * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
     * See the License for the specific language governing permissions and
     * limitations under the License.
     */
    package com.mediasoft.prestan2;

    import android.annotation.SuppressLint;
    import android.content.Context;
    import android.content.Intent;
    import android.content.IntentFilter;
    import android.content.SharedPreferences;
    import android.content.pm.PackageManager;
    import android.location.Location;
    import android.location.LocationManager;
    import android.net.wifi.WifiManager;
    import android.os.BatteryManager;
    import android.os.Build;
    import android.os.Handler;
    import android.os.Looper;
    import android.preference.PreferenceManager;
    import android.provider.Settings;
    import android.telephony.CellIdentityGsm;
    import android.telephony.CellIdentityLte;
    import android.telephony.CellInfo;
    import android.telephony.CellInfoCdma;
    import android.telephony.CellInfoGsm;
    import android.telephony.CellInfoLte;
    import android.telephony.CellInfoWcdma;
    import android.telephony.CellSignalStrength;
    import android.telephony.CellSignalStrengthCdma;
    import android.telephony.CellSignalStrengthGsm;
    import android.telephony.CellSignalStrengthLte;
    import android.telephony.CellSignalStrengthWcdma;
    import android.telephony.TelephonyManager;
    import android.util.Log;

    import androidx.annotation.NonNull;
    import androidx.core.app.ActivityCompat;

    import com.google.android.gms.maps.model.LatLng;
    import com.google.android.gms.tasks.OnCompleteListener;
    import com.google.android.gms.tasks.Task;
    import com.google.firebase.database.DatabaseReference;
    import com.google.firebase.database.FirebaseDatabase;
    import com.google.firebase.database.ServerValue;
    import com.mediasoft.prestan2.control.HandlerControl;
    import com.mediasoft.prestan2.db.DB;
    import com.mediasoft.prestan2.modelo.PerTipo;
    import com.mediasoft.prestan2.servidor.FirebaseServices;

    import org.json.JSONArray;
    import org.json.JSONObject;

    import java.util.HashMap;
    import java.util.List;
    import java.util.Map;

    import android.Manifest;
    import android.location.LocationListener;
    import android.os.Bundle;

    public class TrackingController implements PositionProvider.PositionListener, NetworkManager.NetworkHandler {

        private static final String TAG = TrackingController.class.getSimpleName();
        private static final int RETRY_DELAY = 30 * 1000;
        private boolean isOnline;
        private boolean isWaiting;
        private static Context context;
        private Handler handler;
        private SharedPreferences preferences;
        private String url;
        private boolean buffer;
        private PositionProvider positionProvider;
        private DatabaseHelper databaseHelper;
        private NetworkManager networkManager;
        private static Position position;
        private static LocationManager locationManager;
        public static Double latitud;
        public static TrackingController main;
        private FirebaseDatabase databaseFirebase;
        private DatabaseReference referenciaFirebase;
        private PerTipo perTipo;
        private DB db;

        private HandlerControl control;
        //CONSTANTE PARA EL TIPO DE SEÑAL
        private static final int SIGNAL_STRENGTH_GOOD = 3;
        private static final int SIGNAL_STRENGTH_GREAT = 4;
        private static final int SIGNAL_STRENGTH_MODERATE = 2;
        private static final int SIGNAL_STRENGTH_NONE_OR_UNKNOWN = 0;
        private static final int SIGNAL_STRENGTH_POOR = 1;

        private float latitud_referencia;
        private float longitud_referencia;

        public float getLongitud_referencia() {
            return longitud_referencia;
        }

        public  void setLongitud_referencia(float longitud_referencia) {
            this.longitud_referencia = longitud_referencia;
        }


        private static final long MIN_TIME_BETWEEN_UPDATES = 5000; // 1 segundo
        private static final float MIN_DISTANCE_CHANGE_FOR_UPDATES = 5; // 1 metro
        public TrackingController(Context context) {

            this.context = context;
            handler = new Handler();
            preferences = PreferenceManager.getDefaultSharedPreferences(context);
            positionProvider = PositionProviderFactory.create(context, this);
            databaseHelper = new DatabaseHelper(context);
            networkManager = new NetworkManager(context, this);
            isOnline = networkManager.isOnline();



            main = this;
            url = "https://app.prestan2.com/desarrollo/gps";
            buffer = false;
            //url = preferences.getString(MainFragment.KEY_URL, context.getString(R.string.settings_url_default_value));
            //buffer = preferences.getBoolean(MainFragment.KEY_BUFFER, true);
        }


        public void start() {

            if (isOnline) {
                read();
            }
            try {
                Log.e("START_READ", "startUpdate: Inicio ");
//                positionProvider.startUpdates();
                try{
//                    getCoordenadas();
                    startLocationUpdates();

                } catch (Exception e){
                    Log.e("START_READ", "EXCEPCION: " + e.getMessage());

                };
                Log.e("START_READ", "startUpdate: ");
            } catch (SecurityException e) {
                Log.w(TAG, e);
                Log.e("START_READ", "EXCEPCION: " + e.getMessage());
            }
            networkManager.start();
        }

        public void stop() {
            networkManager.stop();
            try {
                positionProvider.stopUpdates();
            } catch (SecurityException e) {
                Log.w(TAG, e);
            }
            handler.removeCallbacksAndMessages(null);
        }

        @Override
        public void onPositionUpdate(Position position) {
            StatusActivity.addMessage(context.getString(R.string.status_location_update));
            Log.i("ONPOSITION", "" + position.getLongitude());
            Log.i("ONPOSITIONxx", "a" + position.getId());
//            getCoordenadas();
        }

        @Override
        public void onPositionError(Throwable error) {
        }

        @Override
        public void onNetworkUpdate(boolean isOnline) {
            int message = isOnline ? R.string.status_network_online : R.string.status_network_offline;
            StatusActivity.addMessage(context.getString(message));
            if (!this.isOnline && isOnline) {
                read();
            }
            this.isOnline = isOnline;
        }

        //
        // State transition examples:
        //
        // write -> read -> send -> delete -> read
        //
        // read -> send -> retry -> read -> send
        //

        private void log(String action, Position position) {
            if (position != null) {
                action += " (" +
                        "id:" + position.getId() +
                        " time:" + position.getTime().getTime() / 1000 +
                        " lat:" + position.getLatitude() +
                        " lon:" + position.getLongitude() + ")";
            }
            Log.d(TAG, action);
        }

        private void write(Position position) {
            log("write", position);
            databaseHelper.insertPositionAsync(position, new DatabaseHelper.DatabaseHandler<Void>() {
                @Override
                public void onComplete(boolean success, Void result) {
                    if (success) {
                        if (isOnline && isWaiting) {
                            read();
                            isWaiting = false;
                        }
                    }
                }
            });
        }

        private void read() {
            log("read", null);

            databaseHelper.selectPositionAsync(new DatabaseHelper.DatabaseHandler<Position>() {
                @Override
                public void onComplete(boolean success, Position result) {
                    if (success) {
                        if (result != null) {
                            if (result.getDeviceId().equals(preferences.getString(MainFragment.KEY_DEVICE, null))) {
                                send(result);
                            } else {
                                delete(result);
                            }
                        } else {
                            isWaiting = true;
                        }
                    } else {
                        retry();
                    }
                }
            });
        }


        private void delete(Position position) {
            log("delete", position);
            databaseHelper.deletePositionAsync(position.getId(), new DatabaseHelper.DatabaseHandler<Void>() {
                @Override
                public void onComplete(boolean success, Void result) {
                    if (success) {
                        read();
                    } else {
                        retry();
                    }
                }
            });
        }

        private void send(final Position position) {
            log("send", position);
            String request = ProtocolFormatter.formatRequest(url, position);
            RequestManager.sendRequestAsync(request, new RequestManager.RequestHandler() {
                @Override
                public void onComplete(boolean success) {
                 ;
                    if (success) {
                        if (buffer) {
                            delete(position);
                        }
                    } else {
                        StatusActivity.addMessage(context.getString(R.string.status_send_fail));
                        if (buffer) {
                            retry();
                        }
                    }
                }
            });
        }

        private void retry() {
            log("retry", null);
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (isOnline) {
                        read();
                    }
                }
            }, RETRY_DELAY);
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

        private void updatePosition(Location location) {
            if (location != null) {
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
            }
        }

        private void sendDataToFirebase(){
            if (databaseFirebase == null) {
                databaseFirebase = FirebaseDatabase.getInstance();
            }
            if (referenciaFirebase == null) {
                referenciaFirebase = databaseFirebase.getReference("coordenadas");
            }
            if (databaseFirebase != null && referenciaFirebase != null && perTipo != null) {
                Map<String, Position> coordenadaUser = new HashMap<>();

                coordenadaUser.put("coordenada", position);
                try {
                    FirebaseServices.enviarCoordenadas(position, perTipo);
                } catch (Exception e) {
                    Log.e(TAG, "Error al enviar coordenadas a Firebase", e);
                }
            }
        }
        public void startLocationUpdates() {
            position = new Position();
            locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);

            // Verifica permisos antes de solicitar actualizaciones
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                    ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                Log.e(TAG, "Permisos de ubicación no concedidos.");
                return; // Salir si no hay permisos
            }

            LocationListener locationListener = new LocationListener() {
                public void onLocationChanged(Location location) {
                    // Se llama a este método cada vez que se recibe una nueva ubicación
                    Log.i(TAG, "onLocationChanged: " + location);

                    updatePosition(location);
                    sendDataToFirebase(); // Enviar datos actualizados a Firebase
                }

                public void onStatusChanged(String provider, int status, Bundle extras) {}

                public void onProviderEnabled(String provider) {}

                public void onProviderDisabled(String provider) {}
            };

            locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    MIN_TIME_BETWEEN_UPDATES,
                    MIN_DISTANCE_CHANGE_FOR_UPDATES,
                    locationListener);

            locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, MIN_TIME_BETWEEN_UPDATES, MIN_DISTANCE_CHANGE_FOR_UPDATES, locationListener);
        }
        public  Position getCoordenadas() {

            position = new Position();
            locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
            @SuppressLint("MissingPermission")
            Location location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            Log.i(TAG, "getCoordenadas: " + location);
            //validar si location es diferente de null
            if(location != null){
                position.setLatitude(location.getLatitude());
                position.setLongitude(location.getLongitude());
                position.setAltitude(location.getAltitude());
                position.setAccuracy(location.getAccuracy());
                position.setSpeed((int) location.getSpeed()*3600 /1000);

            }

            position.setBattery(getBatteryLevel(context));
//            position.setCourse(location.getBearing());
            position.setTimestamp(ServerValue.TIMESTAMP);
            position.setSenal(getSignalDbm(context));
            try {
                position.setImei(getDeviceImei(context));
            } catch (Exception e) {
                Log.e("IMEI_ERROR", "" + e.getMessage());
            }
//            position.setImei(getDeviceImei(context));

            try {
                db = new DB(context);
                db.abrir();
                perTipo = db.getPerTipo();
                if (perTipo != null) {
                    position.setId(perTipo.getIdRemote());
                    position.setDispositivo(perTipo.getNombre());
                }
            } catch (Exception e) {
            } finally {
                try {
                    db.cerrar();

                } catch (Exception e) {

                }
            }

            //       Envio a Firebase
            if (databaseFirebase == null) {
                databaseFirebase = FirebaseDatabase.getInstance();
            }
            if (referenciaFirebase == null) {
                referenciaFirebase = databaseFirebase.getReference("coordenadas");
            }
            if (databaseFirebase != null && referenciaFirebase != null && perTipo != null) {
                Map<String, Position> coordenadaUser = new HashMap<>();

                coordenadaUser.put("coordenada", position);
                try {
                    FirebaseServices.enviarCoordenadas(position, perTipo);
                } catch (Exception e) {
                    Log.i("TRACKING_CONTROLLER", "NO ENTRO: ");
                }
            }

            return position;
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

        @SuppressLint("MissingPermission")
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

        public static Position getPosition(){

            Log.i("position_coordenadas", "latitude: " + position.getLatitude());
            Log.i("position_coordenadas", "longitude: " + position.getLongitude());


            return position;
        }
    }
