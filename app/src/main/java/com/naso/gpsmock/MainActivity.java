package com.naso.gpsmock;

import android.app.Activity;
import android.content.Context;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.SystemClock;
import android.widget.Button;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.view.Gravity;
import android.widget.Toast;

public class MainActivity extends Activity {
    private LocationManager lm;
    private static final String PROVIDER = LocationManager.GPS_PROVIDER;

    // Tokyo coordinates
    private static final double TOKYO_LAT = 35.6812;
    private static final double TOKYO_LNG = 139.7671;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 80, 40, 40);
        layout.setGravity(Gravity.CENTER);

        TextView status = new TextView(this);
        status.setText("GPS Mock\nTap to set Tokyo");
        status.setTextSize(18);
        status.setGravity(Gravity.CENTER);
        layout.addView(status);

        Button btnTokyo = new Button(this);
        btnTokyo.setText("Set Tokyo (35.6812, 139.7671)");
        btnTokyo.setTextSize(16);
        btnTokyo.setOnClickListener(v -> {
            setLocation(TOKYO_LAT, TOKYO_LNG);
            status.setText("Location set to Tokyo!\n35.6812, 139.7671");
            Toast.makeText(this, "Tokyo location set", Toast.LENGTH_SHORT).show();
        });
        layout.addView(btnTokyo);

        // Also start immediately
        setLocation(TOKYO_LAT, TOKYO_LNG);
        status.setText("Started! Tokyo\n35.6812, 139.7671");

        setContentView(layout);
    }

    private void setLocation(double lat, double lng) {
        try {
            lm.addTestProvider(PROVIDER, false, false, false, false,
                true, true, true, 0, 5);
            lm.setTestProviderEnabled(PROVIDER, true);

            Location loc = new Location(PROVIDER);
            loc.setLatitude(lat);
            loc.setLongitude(lng);
            loc.setAccuracy(5.0f);
            loc.setTime(System.currentTimeMillis());
            loc.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());
            lm.setTestProviderLocation(PROVIDER, loc);

        } catch (SecurityException e) {
            Toast.makeText(this, "Need mock location permission in Developer Options", 
                Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (lm != null) {
                lm.clearTestProviderEnabled(PROVIDER);
                lm.removeTestProvider(PROVIDER);
            }
        } catch (Exception ignored) {}
    }
}
