package com.example.freqflier;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.ArrayList;
import java.util.List;

public class MainActivity6 extends AppCompatActivity {

    private String pid;
    private TextView textViewCurrentPoints, textViewTransferResult;
    private Spinner spinnerPassengerId;
    private EditText editTextPoints;
    private Button buttonTransfer, buttonBack;
    private List<String> passengerIdsList;
    private ArrayAdapter<String> passengerIdsAdapter;
    private String currentPoints = "0";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main6);

        // Get passenger ID from intent
        pid = getIntent().getStringExtra("pid");
        if (pid == null || pid.isEmpty()) {
            Toast.makeText(this, "Error: No passenger ID provided", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Initialize UI components
        textViewCurrentPoints = findViewById(R.id.textViewCurrentPoints);
        textViewTransferResult = findViewById(R.id.textViewTransferResult);
        spinnerPassengerId = findViewById(R.id.spinnerPassengerId);
        editTextPoints = findViewById(R.id.editTextPoints);
        buttonTransfer = findViewById(R.id.buttonTransfer);
        buttonBack = findViewById(R.id.buttonBack);

        // Set up back button
        buttonBack.setOnClickListener(v -> finish());

        // Initialize list and adapter for spinner
        passengerIdsList = new ArrayList<>();
        passengerIdsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, passengerIdsList);
        passengerIdsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPassengerId.setAdapter(passengerIdsAdapter);

        // Set up transfer button
        buttonTransfer.setOnClickListener(v -> {
            // Get selected passenger ID and points to transfer
            String selectedPid = (String) spinnerPassengerId.getSelectedItem();
            String pointsStr = editTextPoints.getText().toString().trim();
            
            // Validate input
            if (selectedPid == null || selectedPid.isEmpty()) {
                Toast.makeText(MainActivity6.this, "Please select a passenger", Toast.LENGTH_SHORT).show();
                return;
            }
            
            if (pointsStr.isEmpty()) {
                Toast.makeText(MainActivity6.this, "Please enter points to transfer", Toast.LENGTH_SHORT).show();
                return;
            }
            
            int points;
            try {
                points = Integer.parseInt(pointsStr);
                if (points <= 0) {
                    Toast.makeText(MainActivity6.this, "Points must be a positive number", Toast.LENGTH_SHORT).show();
                    return;
                }
            } catch (NumberFormatException e) {
                Toast.makeText(MainActivity6.this, "Invalid points value", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // Perform the transfer
            transferPoints(selectedPid, points);
        });

        // Fetch passenger info to get current points
        fetchCurrentPoints();
        
        // Fetch other passenger IDs
        fetchPassengerIds();
    }

    private void fetchCurrentPoints() {
        String url = "http://10.0.2.2:8080/frequentflier/Info.jsp?pid=" + pid;
        Log.d("MainActivity6", "Fetching current points from: " + url);

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    Log.d("MainActivity6", "Info response: " + response);
                    
                    // Clean up response by removing the # character if it exists
                    String cleanResponse = response.trim();
                    if (cleanResponse.endsWith("#")) {
                        cleanResponse = cleanResponse.substring(0, cleanResponse.length() - 1);
                    }
                    
                    // Parse to get points
                    String[] parts = cleanResponse.split(", ");
                    if (parts.length >= 2) {
                        String name = parts[0].trim();
                        currentPoints = parts[1].trim();
                        
                        textViewCurrentPoints.setText("Your current points: " + currentPoints);
                        Log.d("MainActivity6", "Current points: " + currentPoints);
                    } else {
                        textViewCurrentPoints.setText("Your current points: Unknown");
                        Log.e("MainActivity6", "Failed to parse points from response: " + response);
                    }
                },
                error -> {
                    Log.e("MainActivity6", "Error fetching current points: " + error.getMessage());
                    textViewCurrentPoints.setText("Your current points: Error");
                    Toast.makeText(MainActivity6.this, "Error fetching your points", Toast.LENGTH_LONG).show();
                });

        queue.add(stringRequest);
    }

    private void fetchPassengerIds() {
        String url = "http://10.0.2.2:8080/frequentflier/GetPassengerids.jsp?pid=" + pid;
        Log.d("MainActivity6", "Fetching passenger IDs from: " + url);

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    Log.d("MainActivity6", "Passenger IDs response: " + response);
                    
                    // Clear current list
                    passengerIdsList.clear();
                    
                    // Check for error
                    if (response.contains("Error:")) {
                        Toast.makeText(this, "Error retrieving passenger IDs: " + response, Toast.LENGTH_LONG).show();
                        return;
                    }
                    
                    // Parse passenger IDs
                    String[] passengers = response.split("#");
                    for (String passenger : passengers) {
                        if (!passenger.trim().isEmpty()) {
                            passengerIdsList.add(passenger.trim());
                        }
                    }
                    
                    // Update adapter
                    passengerIdsAdapter.notifyDataSetChanged();
                    
                    if (passengerIdsList.isEmpty()) {
                        buttonTransfer.setEnabled(false);
                        Toast.makeText(this, "No other passengers available for transfer", Toast.LENGTH_LONG).show();
                    } else {
                        buttonTransfer.setEnabled(true);
                    }
                },
                error -> {
                    Log.e("MainActivity6", "Error fetching passenger IDs: " + error.getMessage());
                    Toast.makeText(MainActivity6.this, "Error fetching passenger data", Toast.LENGTH_LONG).show();
                    buttonTransfer.setEnabled(false);
                });

        queue.add(stringRequest);
    }

    private void transferPoints(String destinationPid, int points) {
        String url = "http://10.0.2.2:8080/frequentflier/TransferPoints.jsp?spid=" + pid + "&dpid=" + destinationPid + "&npoints=" + points;
        Log.d("MainActivity6", "Transferring points using URL: " + url);

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    Log.d("MainActivity6", "Transfer response: " + response);
                    
                    // Update UI based on response
                    textViewTransferResult.setText(response.trim());
                    
                    if (response.contains("Transfer Successful")) {
                        Toast.makeText(MainActivity6.this, "Points transferred successfully!", Toast.LENGTH_LONG).show();
                        
                        // Refresh current points
                        fetchCurrentPoints();
                    } else {
                        Toast.makeText(MainActivity6.this, "Transfer failed: " + response, Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                    Log.e("MainActivity6", "Error transferring points: " + error.getMessage());
                    textViewTransferResult.setText("Error: " + error.getMessage());
                    Toast.makeText(MainActivity6.this, "Error during transfer", Toast.LENGTH_LONG).show();
                });

        queue.add(stringRequest);
    }
}
