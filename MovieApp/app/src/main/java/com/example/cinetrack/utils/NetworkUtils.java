package com.example.cinetrack.utils;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

public class NetworkUtils {
    public static boolean isConnected(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        
        Network net = cm.getActiveNetwork();
        if (net == null) return false;
        
        NetworkCapabilities caps = cm.getNetworkCapabilities(net);
        if (caps == null) return false;
        
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }
}
