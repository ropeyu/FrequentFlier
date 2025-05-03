package com.example.freqflier;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MainActivity3 extends AppCompatActivity {

    private ListView listViewFlights;
    private List<String> flightsList;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main3);

                listViewFlights = findViewById(R.id.listViewFlights);
        Button buttonBack = findViewById(R.id.buttonBack);

                buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();             }
        });

                flightsList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, flightsList);
        listViewFlights.setAdapter(adapter);

                String pid = getIntent().getStringExtra("pid");

        if (pid != null) {
                        fetchFlightsData(pid);
        } else {
            Toast.makeText(this, "Error: No passenger ID provided", Toast.LENGTH_LONG).show();
        }
    }

    private void fetchFlightsData(String pid) {
                String url = "http://10.0.2.2:8080/frequentflier/Flights.jsp?pid=" + pid;

        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("MainActivity3", "Response: " + response);

                                                processFlightsData(response);
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.e("MainActivity3", "Error fetching flights: " + error.getMessage());
                Toast.makeText(MainActivity3.this,
                        "Error fetching flights data", Toast.LENGTH_LONG).show();
            }
        });

                queue.add(stringRequest);
    }

    private void processFlightsData(String response) {
                flightsList.clear();
        Log.d("MainActivity3", "Processing response: " + response);

        if (response == null || response.trim().isEmpty()) {
            Log.e("MainActivity3", "Received null or empty response");
            Toast.makeText(this, "Received empty response from server", Toast.LENGTH_LONG).show();
            adapter.notifyDataSetChanged();             return;
        }

        String cleanResponse = response.trim();

                if (cleanResponse.startsWith("None#")) {
            String msg = cleanResponse.substring("None#".length()).replace("#","");             Log.d("MainActivity3", "No flights found: " + msg);
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
        } else if (cleanResponse.startsWith("Error#")) {
            String errorMsg = cleanResponse.substring("Error#".length()).replace("#","");             Log.e("MainActivity3", "Server error: " + errorMsg);
            Toast.makeText(this, "Server Error: " + errorMsg, Toast.LENGTH_LONG).show();
        } else {
                        String[] parts = cleanResponse.split("#");
            Log.d("MainActivity3", "Split flight parts: " + Arrays.toString(parts));

                                    for (int i = 0; i + 2 < parts.length; i += 3) {
                                if (parts[i].isEmpty() || parts[i+1].isEmpty() || parts[i+2].isEmpty()) {
                     Log.w("MainActivity3", "Skipping incomplete flight data at index " + i);
                     continue;
                }

                String flightId = parts[i].trim();
                String miles = parts[i + 1].trim();
                String destination = parts[i + 2].trim();

                                String flightInfo = "Flight: " + flightId + "\nDestination: " + destination + "\nMiles: " + miles;
                flightsList.add(flightInfo);
                Log.d("MainActivity3", "Added flight: " + flightInfo);
            }

            if (flightsList.isEmpty() && parts.length > 0 && !parts[0].isEmpty()) {
                                Log.w("MainActivity3", "Response received but no complete flight data parsed: " + response);
                Toast.makeText(this, "Received data, but couldn't parse flight info", Toast.LENGTH_SHORT).show();
            } else if (flightsList.isEmpty()) {
                                Toast.makeText(this, "No flights available", Toast.LENGTH_SHORT).show();
            }
        }

                adapter.notifyDataSetChanged();
    }
}