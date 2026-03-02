package fr.ul.demomobile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;
import java.util.Date;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;

import androidx.core.app.ActivityCompat;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import org.json.JSONObject;

public class  Page2 extends AppCompatActivity {

    private static final int CODE_RETOUR_PAGE2 = 2;
    private TextView tvLoc;

    private TextView tvInfo;
    private Button btnRetour;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_page2);

        tvLoc = findViewById(R.id.textView3);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvInfo = findViewById(R.id.textView2);
        btnRetour = findViewById(R.id.bntRetour);

        Intent intent = getIntent();
        String info = intent.getStringExtra("info");
        int val = intent.getIntExtra("val", 0);

        tvInfo.setText(info + " " + val);

        btnRetour.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Date d = Calendar.getInstance().getTime();

                Intent data = new Intent();
                data.putExtra("date", d);

                setResult(CODE_RETOUR_PAGE2, data);
                finish();
            }
        });
    }

    public void onLocalisation(View v) {

        LocationManager lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            tvLoc.setText("Localisation non disponible");
            return;
        }

        if (!lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
                && !lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            tvLoc.setText("Localisation non disponible");
            return;
        }

        tvLoc.setText("Localisation en cours...");

        LocationListener listener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
                if (location != null) {
                    double lat = location.getLatitude();
                    double lon = location.getLongitude();
                    tvLoc.setText(lat + ", " + lon);

                    demanderMeteo(lat, lon);
                } else {
                    tvLoc.setText("Localisation non disponible");
                }
                lm.removeUpdates(this);
            }
        };

        lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0, 0, listener);
    }

    private void demanderMeteo(double lat, double lon) {

        new Thread(new Runnable() {
            @Override
            public void run() {

                try {
                    String url =
                            "https://api.open-meteo.com/v1/forecast?latitude=" + lat
                                    + "&longitude=" + lon
                                    + "&current=temperature_2m,precipitation_probability,cloud_cover,wind_speed_10m,wind_direction_10m";

                    InputStream is = new URL(url).openStream();

                    BufferedReader br = new BufferedReader(new InputStreamReader(is));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        sb.append(line);
                    }
                    br.close();
                    is.close();

                    String jsonText = sb.toString();

                    JSONObject obj = new JSONObject(jsonText);

                    JSONObject current = obj.getJSONObject("current");
                    JSONObject units = obj.getJSONObject("current_units");

                    double temperature = current.getDouble("temperature_2m");
                    String uTemp = units.getString("temperature_2m");

                    double pluie = current.getDouble("precipitation_probability");
                    String uPluie = units.getString("precipitation_probability");

                    double nuages = current.getDouble("cloud_cover");
                    String uNuages = units.getString("cloud_cover");

                    double ventV = current.getDouble("wind_speed_10m");
                    String uVentV = units.getString("wind_speed_10m");

                    double ventD = current.getDouble("wind_direction_10m");
                    String uVentD = units.getString("wind_direction_10m");

                    final String txt =
                            "Température : " + temperature + " " + uTemp + "\n"
                                    + "Probabilité de pluie : " + pluie + " " + uPluie + "\n"
                                    + "Couverture nuageuse : " + nuages + " " + uNuages + "\n"
                                    + "Vitesse du vent : " + ventV + " " + uVentV + "\n"
                                    + "Direction du vent : " + ventD + " " + uVentD;

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            tvLoc.setText(txt);
                        }
                    });

                } catch (Exception e) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            tvLoc.setText("Localisation non disponible");
                        }
                    });
                }
            }
        }).start();
    }

}
