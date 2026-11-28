package com.example.seminar9_weatherapi;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class WeatherActivity extends AppCompatActivity {

    private static final String API_KEY = "PUNE_AICI_CHEIA_TA";

    private EditText etOras;
    private Spinner spZile;
    private Button btnCauta;
    private TextView tvRezultat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_weather);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etOras = findViewById(R.id.etOras);
        spZile = findViewById(R.id.spZile);
        btnCauta = findViewById(R.id.btnCauta);
        tvRezultat = findViewById(R.id.tvRezultat);

        btnCauta.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String oras = etOras.getText().toString().trim();
                if (oras.isEmpty()) {
                    Toast.makeText(WeatherActivity.this, "Scrie numele unui oras", Toast.LENGTH_SHORT).show();
                    return;
                }

                String metoda = "1day";
                if (spZile.getSelectedItemPosition() == 1) {
                    metoda = "5day";
                }
                String metodaFinala = metoda;

                tvRezultat.setText("Se incarca...");

                Executor executor = Executors.newSingleThreadExecutor();
                Handler handler = new Handler(Looper.getMainLooper());

                executor.execute(new Runnable() {
                    @Override
                    public void run() {
                        String link = "https://dataservice.accuweather.com/locations/v1/cities/search"
                                + "?apikey=" + API_KEY + "&q=" + oras;
                        try {
                            URL url = new URL(link);
                            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                            BufferedReader reader = new BufferedReader(
                                    new InputStreamReader(conn.getInputStream()));
                            StringBuilder builder = new StringBuilder("");
                            String linie;
                            while ((linie = reader.readLine()) != null) {
                                builder.append(linie);
                            }

                            JSONArray vector = new JSONArray(builder.toString());
                            if (vector.length() == 0) {
                                handler.post(new Runnable() {
                                    @Override
                                    public void run() {
                                        tvRezultat.setText("Orasul nu a fost gasit");
                                    }
                                });
                                return;
                            }
                            JSONObject obiect = vector.getJSONObject(0);
                            String cheieOras = obiect.getString("Key");
                            Log.d("VREME", "Cheia orasului: " + cheieOras);

                            link = "https://dataservice.accuweather.com/forecasts/v1/daily/"
                                    + metodaFinala + "/" + cheieOras
                                    + "?apikey=" + API_KEY + "&metric=true";

                            url = new URL(link);
                            conn = (HttpURLConnection) url.openConnection();
                            reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                            builder = new StringBuilder("");
                            while ((linie = reader.readLine()) != null) {
                                builder.append(linie);
                            }

                            JSONObject raspuns = new JSONObject(builder.toString());
                            JSONArray zile = raspuns.getJSONArray("DailyForecasts");

                            StringBuilder rezultat = new StringBuilder("");
                            rezultat.append("Cheia orasului: ").append(cheieOras).append("\n\n");

                            for (int i = 0; i < zile.length(); i++) {
                                JSONObject zi = zile.getJSONObject(i);
                                String data = zi.getString("Date").substring(0, 10);

                                JSONObject temperatura = zi.getJSONObject("Temperature");
                                double min = temperatura.getJSONObject("Minimum").getDouble("Value");
                                double max = temperatura.getJSONObject("Maximum").getDouble("Value");

                                rezultat.append(data)
                                        .append("\nTemperatura minima: ").append(min).append(" °C")
                                        .append("\nTemperatura maxima: ").append(max).append(" °C\n\n");
                            }

                            String text = rezultat.toString();

                            handler.post(new Runnable() {
                                @Override
                                public void run() {
                                    tvRezultat.setText(text);
                                }
                            });

                        } catch (Exception e) {
                            String eroare = "Eroare: " + e.getMessage();
                            handler.post(new Runnable() {
                                @Override
                                public void run() {
                                    tvRezultat.setText(eroare);
                                }
                            });
                        }
                    }
                });
            }
        });
    }
}
