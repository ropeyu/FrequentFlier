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

        // Initialize UI components
        listViewFlights = findViewById(R.id.listViewFlights);
        Button buttonBack = findViewById(R.id.buttonBack);

        // Set up back button
        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Return to previous activity
            }
        });

        // Initialize list and adapter
        flightsList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, flightsList);
        listViewFlights.setAdapter(adapter);

        // Get passenger ID passed from MainActivity2
        String pid = getIntent().getStringExtra("pid");

        if (pid != null) {
            // Fetch flights data
            fetchFlightsData(pid);
        } else {
            Toast.makeText(this, "Error: No passenger ID provided", Toast.LENGTH_LONG).show();
        }
    }

    private void fetchFlightsData(String pid) {
        // URL for Flights.jsp with the pid
        String url = "http://10.0.2.2:8080/frequentflier/Flights.jsp?pid=" + pid;

        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("MainActivity3", "Response: " + response);

                        // Process the response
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

        // Add the request to the RequestQueue
        queue.add(stringRequest);
    }

    private void processFlightsData(String response) {
        // Clear the current list
        flightsList.clear();

        // Check if the response indicates no flights found
        if (response.contains("No flight found for ID")) {
            Toast.makeText(this, "No flights available for this passenger", Toast.LENGTH_LONG).show();
            return;
        }

        // Split the response by '#' which separates flight records
        String[] flights = response.split("#");

        if (flights.length > 0) {
            for (String flight : flights) {
                // Skip empty entries
                if (flight.trim().isEmpty()) continue;

                // Parse flight data (ID, miles, destination)
                String[] flightData = flight.split(", ");
                if (flightData.length >= 3) {
                    String flightId = flightData[0].trim();
                    String miles = flightData[1].trim();
                    String destination = flightData[2].trim();

                    // Format the flight information for display
                    String flightInfo = "Flight: " + flightId + "\nDestination: " + destination + "\nMiles: " + miles;
                    flightsList.add(flightInfo);
                }
            }

            // Notify the adapter that the data set has changed
            adapter.notifyDataSetChanged();

            if (flightsList.isEmpty()) {
                Toast.makeText(this, "No valid flight data found", Toast.LENGTH_SHORT).show();
            }
        } else {
            // If no flights found
            Toast.makeText(this, "No flights available", Toast.LENGTH_SHORT).show();
        }
    }
}