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

import java.util.Arrays;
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

                pid = getIntent().getStringExtra("pid");
        if (pid == null || pid.isEmpty()) {
            Toast.makeText(this, "Error: No passenger ID provided", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

                spinnerFlightId = findViewById(R.id.spinnerFlightId);
        textViewDeparture = findViewById(R.id.textViewDeparture);
        textViewArrival = findViewById(R.id.textViewArrival);
        textViewMiles = findViewById(R.id.textViewMiles);
        listViewTrips = findViewById(R.id.listViewTrips);
        Button buttonBack = findViewById(R.id.buttonBack);

                buttonBack.setOnClickListener(v -> finish());

                flightIdsList = new ArrayList<>();
        flightIdsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, flightIdsList);
        flightIdsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFlightId.setAdapter(flightIdsAdapter);

        tripsList = new ArrayList<>();
        tripsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, tripsList);
        listViewTrips.setAdapter(tripsAdapter);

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

                getFlightIds();
    }

    private void getFlightIds() {
                if (pid == null || pid.isEmpty()) {
            Log.e("MainActivity4", "getFlightIds - PID is null or empty.");
            return;         }
        String url = "http://10.0.2.2:8080/frequentflier/Flights.jsp?pid=" + pid;
        Log.d("MainActivity4", "Fetching flight IDs from: " + url);

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    Log.d("MainActivity4", "Flight IDs response: " + response);

                                        flightIdsList.clear();

                    if (response == null || response.trim().isEmpty()) {
                        Log.e("MainActivity4", "Received null or empty response for flight IDs.");
                        Toast.makeText(this, "No flight data received", Toast.LENGTH_LONG).show();
                        flightIdsAdapter.notifyDataSetChanged();                         return;
                    }

                    String cleanResponse = response.trim();

                    if (cleanResponse.startsWith("None#")) {
                        String msg = cleanResponse.substring("None#".length()).replace("#","");
                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                        Log.d("MainActivity4", "No flights found: " + msg);
                    } else if (cleanResponse.startsWith("Error#")) {
                        String errorMsg = cleanResponse.substring("Error#".length()).replace("#","");
                        Toast.makeText(this, "Server Error: " + errorMsg, Toast.LENGTH_LONG).show();
                        Log.e("MainActivity4", "Server error fetching flight IDs: " + errorMsg);
                    } else {
                                                String[] parts = cleanResponse.split("#");
                        Log.d("MainActivity4", "Split flight ID parts: " + Arrays.toString(parts));

                                                for (int i = 0; i < parts.length; i += 3) {
                                                        if (!parts[i].trim().isEmpty()) {
                                String flightId = parts[i].trim();
                                flightIdsList.add(flightId);
                                Log.d("MainActivity4", "Added flight ID: " + flightId);
                            } else if (i + 2 >= parts.length) {
                                                                Log.w("MainActivity4", "Skipping potentially incomplete/empty flight ID at end of list.");
                            }
                        }
                    }

                                        flightIdsAdapter.notifyDataSetChanged();

                                                            if (!flightIdsList.isEmpty()) {
                        spinnerFlightId.setSelection(0);                     } else {
                                                textViewDeparture.setText("Departure: ");
                        textViewArrival.setText("Arrival: ");
                        textViewMiles.setText("Miles: ");
                        tripsList.clear();
                        tripsAdapter.notifyDataSetChanged();
                        if (!cleanResponse.startsWith("None#") && !cleanResponse.startsWith("Error#")) {
                                                      Toast.makeText(this, "No flights available to select", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                error -> {
                    Log.e("MainActivity4", "Volley error fetching flight IDs: " + error.toString());
                    Toast.makeText(MainActivity4.this, "Network error fetching flight data", Toast.LENGTH_LONG).show();
                                        flightIdsList.clear();
                    flightIdsAdapter.notifyDataSetChanged();
                    textViewDeparture.setText("Departure: ");
                    textViewArrival.setText("Arrival: ");
                    textViewMiles.setText("Miles: ");
                    tripsList.clear();
                    tripsAdapter.notifyDataSetChanged();
                });

        queue.add(stringRequest);
    }

    private void getFlightDetails(String flightId) {
        if (flightId == null || flightId.trim().isEmpty()) {
            Log.e("MainActivity4", "getFlightDetails called with invalid flightId.");
            return;
        }
        String url = "http://10.0.2.2:8080/frequentflier/FlightDetails.jsp?flightid=" + flightId.trim();
        Log.d("MainActivity4", "Fetching flight details for " + flightId + " from: " + url);

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    Log.d("MainActivity4", "Flight details response for " + flightId + ": " + response);

                                        tripsList.clear();

                    if (response == null || response.trim().isEmpty()) {
                        Log.e("MainActivity4", "Received null or empty response for flight details.");
                        Toast.makeText(this, "No flight details received", Toast.LENGTH_LONG).show();
                        textViewDeparture.setText("Departure: Error");
                        textViewArrival.setText("Arrival: Error");
                        textViewMiles.setText("Miles: Error");
                        tripsAdapter.notifyDataSetChanged();                         return;
                    }

                    String cleanResponse = response.trim();

                    if (cleanResponse.startsWith("None#")) {
                        String msg = cleanResponse.substring("None#".length()).replace("#","");
                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                        Log.d("MainActivity4", "Flight not found: " + msg);
                        textViewDeparture.setText("Departure: N/A");
                        textViewArrival.setText("Arrival: N/A");
                        textViewMiles.setText("Miles: N/A");
                    } else if (cleanResponse.startsWith("Error#")) {
                        String errorMsg = cleanResponse.substring("Error#".length()).replace("#","");
                        Toast.makeText(this, "Server Error: " + errorMsg, Toast.LENGTH_LONG).show();
                        Log.e("MainActivity4", "Server error fetching flight details: " + errorMsg);
                        textViewDeparture.setText("Departure: Error");
                        textViewArrival.setText("Arrival: Error");
                        textViewMiles.setText("Miles: Error");
                    } else {
                                                String[] parts = cleanResponse.split("#");
                        Log.d("MainActivity4", "Split flight detail parts: " + Arrays.toString(parts));

                                                if (parts.length >= 3) {
                            String departure = parts[0].trim();
                            String arrival = parts[1].trim();
                            String miles = parts[2].trim();

                            textViewDeparture.setText("Departure: " + (departure.equals("N/A") ? "N/A" : departure));
                            textViewArrival.setText("Arrival: " + (arrival.equals("N/A") ? "N/A" : arrival));
                            textViewMiles.setText("Miles: " + miles);

                                                        if (parts.length > 3) {
                                if (parts[3].trim().equals("NoTrips")) {
                                    Log.d("MainActivity4", "No associated trips found for flight " + flightId);
                                    tripsList.add("No associated trips found.");
                                } else {
                                                                                                            for (int i = 3; i + 1 < parts.length; i += 2) {
                                        if (parts[i].isEmpty() || parts[i+1].isEmpty()) {
                                            Log.w("MainActivity4", "Skipping incomplete trip data at index " + i);
                                            continue;
                                        }
                                        String tripId = parts[i].trim();
                                        String tripMiles = parts[i + 1].trim();
                                        tripsList.add("Trip ID: " + tripId + "\nMiles: " + tripMiles);
                                        Log.d("MainActivity4", "Added Trip: ID=" + tripId + ", Miles=" + tripMiles);
                                    }
                                }
                            } else {
                                                                Log.d("MainActivity4", "No trip data section found in response for flight " + flightId);
                                tripsList.add("No associated trips found.");
                            }
                        } else {
                                                        Log.e("MainActivity4", "Unexpected flight details format: " + response);
                            Toast.makeText(this, "Could not parse flight details", Toast.LENGTH_SHORT).show();
                            textViewDeparture.setText("Departure: Parse Error");
                            textViewArrival.setText("Arrival: Parse Error");
                            textViewMiles.setText("Miles: Parse Error");
                        }
                    }
                                        tripsAdapter.notifyDataSetChanged();
                },
                error -> {
                    Log.e("MainActivity4", "Volley error fetching flight details for " + flightId + ": " + error.toString());
                    Toast.makeText(MainActivity4.this, "Network error fetching flight details", Toast.LENGTH_LONG).show();
                                         textViewDeparture.setText("Departure: Network Error");
                    textViewArrival.setText("Arrival: Network Error");
                    textViewMiles.setText("Miles: Network Error");
                    tripsList.clear();
                    tripsAdapter.notifyDataSetChanged();
                });

        queue.add(stringRequest);
    }
}
