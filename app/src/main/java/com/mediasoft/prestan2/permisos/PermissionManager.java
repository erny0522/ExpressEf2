package com.mediasoft.prestan2.permisos;

import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.HashMap;
import java.util.Map;

public class PermissionManager {
    private final Context context;
    private final Map<Integer, PermissionCallback> callbacks = new HashMap<>();

    public PermissionManager(Context context) {
        if (!(context instanceof Activity)) {
            throw new IllegalArgumentException("El contexto debe ser una instancia de Activity");
        }
        this.context = context;
    }

    public boolean checkPermission(String permission) {
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED;
    }

    public void requestPermissions(String[] permissions, int requestCode, PermissionCallback callback) {
        callbacks.put(requestCode, callback);

        boolean shouldRequest = false;
        boolean showRationale = false;

        for (String permission : permissions) {
            if (!checkPermission(permission)) {
                shouldRequest = true;

                if (ActivityCompat.shouldShowRequestPermissionRationale((Activity) context, permission)) {
                    showRationale = true;
                }
            }
        }

        if (shouldRequest) {
            if (showRationale) {

                // Informar al usuario por qué se necesita el permiso antes de solicitarlo
                callback.onPermissionDenied();
            } else {
                // Solicitar permisos directamente
                ActivityCompat.requestPermissions((Activity) context, permissions, requestCode);
            }
        } else {
            // Todos los permisos ya están concedidos
            callback.onPermissionGranted();
        }
    }
    public void handlePermissionResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        PermissionCallback callback = callbacks.get(requestCode);
        if (callback != null) {
            callbacks.remove(requestCode);

            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (allGranted) {
                callback.onPermissionGranted();
            } else {
                callback.onPermissionDenied();
            }
        }
    }

    // Interfaz para manejar callbacks
    public interface PermissionCallback {
        void onPermissionGranted();

        void onPermissionDenied();
    }
}