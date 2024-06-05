/*
 * Copyright (C) 2013 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.mediasoft.prestan2;

import android.annotation.SuppressLint;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.location.LocationManager;
import android.os.PowerManager;
import android.util.Log;
import android.util.SparseArray;
import android.location.LocationManager;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.mediasoft.prestan2.db.DB;
import com.mediasoft.prestan2.modelo.PerTipo;
import com.mediasoft.prestan2.servidor.FirebaseServices;

import java.util.HashMap;
import java.util.Map;

public abstract class WakefulBroadcastReceiver extends BroadcastReceiver {
    private static final String EXTRA_WAKE_LOCK_ID = "android.support.content.wakelockid";
    private static final SparseArray<PowerManager.WakeLock> mActiveWakeLocks = new SparseArray<>();
    private static int mNextId = 1;
    private static Task firebaseVerificacion;
    private static TrackingController servicioCoordenada;
    private static PerTipo perTipo;
    private static DB db;
    private static Position position;
    private static FirebaseDatabase databaseFirebase;
    private static DatabaseReference referenciaFirebase;
    private static Context context;
    private static LocationManager locationManager;
    public static void startWakefulForegroundService(Context context, Intent intent) {
        synchronized (mActiveWakeLocks) {
            int id = mNextId;
            mNextId++;
            if (mNextId <= 0) {
                mNextId = 1;
            }
            intent.putExtra(EXTRA_WAKE_LOCK_ID, id);
            ContextCompat.startForegroundService(context, intent);
            PowerManager pm = (PowerManager)context.getSystemService(Context.POWER_SERVICE);
            PowerManager.WakeLock wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,
                    WakefulBroadcastReceiver.class.getSimpleName());
            wl.setReferenceCounted(false);
            wl.acquire(60*1000);
            Log.i("wakelockerny","Entro a la clase wakelock");

        /*    try {

                if(FirebaseServices.getDatabaseFirebase() != null && FirebaseServices.getReferenciaFirebase() != null){
                    Map<String, Object> temp = new HashMap<>();
                    temp.put("fecha", ServerValue.TIMESTAMP);
                    FirebaseServices.getReferenciaFirebase().getRoot().child("actualizacion").updateChildren(temp, new DatabaseReference.CompletionListener() {
                        @Override
                        public void onComplete(DatabaseError databaseError, DatabaseReference databaseReference) {
                            if(databaseError != null){
                                Log.i("Actualizacion_FBError", "" + databaseError.getMessage());
                            }else{
                                Log.i("Actualizacion", "Correcta");
                            }
                        }
                    });
                }else{
                    Log.i("Actualizacion Nuulo", "");
                }
            }
            catch (Exception e)
            {
                Log.i("Actualizacion", "Error: " + e.getMessage());
            }*/


            mActiveWakeLocks.put(id, wl);
        }
    }

    public static boolean completeWakefulIntent(Intent intent) {
        final int id = intent.getIntExtra(EXTRA_WAKE_LOCK_ID, 0);
        if (id == 0) {
            return false;
        }
        synchronized (mActiveWakeLocks) {
            PowerManager.WakeLock wl = mActiveWakeLocks.get(id);
            if (wl != null) {
                wl.release();
                mActiveWakeLocks.remove(id);
                return true;
            }
            return true;
        }
    }


}
