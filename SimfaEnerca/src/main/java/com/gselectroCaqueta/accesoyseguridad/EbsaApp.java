package com.gselectroCaqueta.accesoyseguridad;

import android.app.Application;

import com.gselectroCaqueta.moduloLicencia.VigilanteLicencia;

/** Aplicación: registra el vigilante de la licencia (revisa en cualquier pantalla mientras la app está al frente) y el de cierres inesperados. */
public class EbsaApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        CierresApp.instalar(this); // anota en DATOSDESALIDA/CIERRES.LOG y avisa a la oficina si la app se revienta
        registerActivityLifecycleCallbacks(new VigilanteLicencia());
    }
}
