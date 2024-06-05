package com.mediasoft.prestan2.control;

import java.security.SecureRandom;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.X509TrustManager;

public class SSL {

    public static void ssl() {
        try {

            HostnameVerifier hostnameVerifier = new HostnameVerifier() {
                @Override
                public boolean verify(String hostname, SSLSession session) {
                    //HostnameVerifier hv = HttpsURLConnection.getDefaultHostnameVerifier();
                    //Log.e("Dominio", "" + hostname);
                    if(hostname.contains("lordatech")
                            || hostname.contains("google")
                            || hostname.contains("googleapis")
                            || hostname.contains("gstatic")
                            || hostname.contains("prestan2")
                            || hostname.contains("firebaseio")){

                        return true;
                    }else{
                        return false;
                    }
                    //return hv.verify("lordatech.tech", session);
                }
            };

            HttpsURLConnection.setDefaultHostnameVerifier(hostnameVerifier);
            SSLContext context = SSLContext.getInstance("TLS");
            context.init(null, new X509TrustManager[]{new X509TrustManager(){
                public void checkClientTrusted(X509Certificate[] chain,
                                               String authType) throws CertificateException {}
                public void checkServerTrusted(X509Certificate[] chain,
                                               String authType) throws CertificateException {}
                public X509Certificate[] getAcceptedIssuers() {
                    return new X509Certificate[0];
                }}}, new SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(
                    context.getSocketFactory());
        }catch (Exception e){}
    }
}
