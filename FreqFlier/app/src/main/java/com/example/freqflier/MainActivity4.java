package com.example.freqflier;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.ArrayList;
import java.util.List;

public class MainActivity4 extends AppCompatActivity {

    private String pid;
    private Spinner spinnerFlightId;
    private TextView textViewDeparture, textViewArrival, textViewMiles;
    private ListView listViewTrips;
    private List<String> flightIdsList;
    private ArrayAdapter<String> flightIdsAdapter;
    private List<String> tripsList;
    private ArrayAdapter<String> tripsAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main4);

        // Get passenger ID from intent
        pid = getIntent().getStringExtra("pid");
        if (pid == null || pid.isEmpty()) {
            Toast.makeText(this, "Error: No passenger ID provided", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Initialize UI components
        spinnerFlightId = findViewById(R.id.spinnerFlightId);
        textViewDeparture = findViewById(R.id.textViewDeparture);
        textViewArrival = findViewById(R.id.textViewArrival);
        textViewMiles = findViewById(R.id.textViewMiles);
        listViewTrips = findViewById(R.id.listViewTrips);
        Button buttonBack = findViewById(R.id.buttonBack);

        // Set up back button
        buttonBack.setOnClickListener(v -> finish());

        // Initialize lists and adapters
        flightIdsList = new ArrayList<>();
        flightIdsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, flightIdsList);
        flightIdsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFlightId.setAdapter(flightIdsAdapter);

        tripsList = new ArrayList<>();
        tripsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, tripsList);
        listViewTrips.setAdapter(tripsAdapter);

        // Set up spinner selection listener
        spinnerFlightId.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedFlightId = flightIdsList.get(position);
                getFlightDetails(selectedFlightId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                textViewDeparture.setText("Departure: ");
                textViewArrival.setText("Arrival: ");
                textViewMiles.setText("Miles: ");
                tripsList.clear();
                tripsAdapter.notifyDataSetChanged();
            }
        });

        // Fetch flight IDs
        getFlightIds();
    }

    private void getFlightIds() {
        String url = "http://10.0.2.2:8080/frequentflier/Flights.jsp?pid=" + pid;
        Log.d("MainActivity4", "Fetching flight IDs from: " + url);

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    Log.d("MainActivity4", "Flight IDs response: " + response);
                    
                    // Clear current list
                    flightIdsList.clear();
                    
                    // Check if response contains the error message
                    if (response.contains("No flight found for ID")) {
                        Toast.makeText(this, "No flights found for this passenger", Toast.LENGTH_LONG).show();
                        return;
                    }
                    
                    // Parse flight IDs from response
                    String[] flights = response.split("#");
                    for (String flight : flights) {
                        if (flight.trim().isEmpty()) continue;
                        
                        String[] flightData = flight.split(", ");
                        if (flightData.length >= 1) {
                            String flightId = flightData[0].trim();
                            flightIdsList.add(flightId);
                        }
                    }
                    
                    // Update adapter
                    flightIdsAdapter.notifyDataSetChanged();
                    
                    // If we have flight IDs, select the first one to show details
                    if (!flightIdsList.isEmpty()) {
                        spinnerFlightId.setSelection(0);
                    } else {
                        Toast.makeText(this, "No flights available", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("MainActivity4", "Error fetching flight IDs: " + error.getMessage());
                    Toast.makeText(MainActivity4.this, "Error fetching flight data", Toast.LENGTH_LONG).show();
                });

        queue.add(stringRequest);
    }

    private void getFlightDetails(String flightId) {
        String url = "http://10.0.2.2:8080/frequentflier/FlightDetails.jsp?flightid=" + flightId;
        Log.d("MainActivity4", "Fetching flight details from: " + url);

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    Log.d("MainActivity4", "Flight details response: " + response);
                    
                    // Clear trips list
                    tripsList.clear();
                    
                    // Check for error response
                    if (response.contains("Error:")) {
                        Toast.makeText(this, "Error: " + response, Toast.LENGTH_LONG).show();
                        return;
                    }
                    
                    // Parse flight details from response
                    // Format might be: departure_time, arrival_time, miles#tripid1, tripmiles1#tripid2, tripmiles2#...
                    String[] parts = response.split("#");
                    
                    if (parts.length > 0) {
                        // First part contains flight details
                        String[] flightDetails = parts[0].split(", ");
                        if (flightDetails.length >= 3) {
                            String departure = flightDetails[0].trim();
                            String arrival = flightDetails[1].trim();
                            String miles = flightDetails[2].trim();
                            
                            textViewDeparture.setText("Departure: " + departure);
                            textViewArrival.setText("Arrival: " + arrival);
                            textViewMiles.setText("Miles: " + miles);
                        }
                        
                        // Remaining parts contain trip details
                        for (int i = 1; i < parts.length; i++) {
                            if (!parts[i].trim().isEmpty()) {
                                String[] tripDetails = parts[i].split(", ");
                                if (tripDetails.length >= 2) {
                                    String tripId = tripDetails[0].trim();
                                    String tripMiles = tripDetails[1].trim();
                                    tripsList.add("Trip ID: " + tripId + "\nMiles: " + tripMiles);
                                }
                            }
                        }
                        
                        // Update trips adapter
                        tripsAdapter.notifyDataSetChanged();
                    } else {
                        // No valid response format
                        textViewDeparture.setText("Departure: N/A");
                        textViewArrival.setText("Arrival: N/A");
                        textViewMiles.setText("Miles: N/A");
                        Toast.makeText(this, "No flight details available", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("MainActivity4", "Error fetching flight details: " + error.getMessage());
                    Toast.makeText(MainActivity4.this, "Error fetching flight details", Toast.LENGTH_LONG).show();
                });

        queue.add(stringRequest);
    }
}
