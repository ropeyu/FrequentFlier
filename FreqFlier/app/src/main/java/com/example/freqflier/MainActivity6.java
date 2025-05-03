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
import java.util.Arrays;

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

                pid = getIntent().getStringExtra("pid");
        if (pid == null || pid.isEmpty()) {
            Toast.makeText(this, "Error: No passenger ID provided", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

                textViewCurrentPoints = findViewById(R.id.textViewCurrentPoints);
        textViewTransferResult = findViewById(R.id.textViewTransferResult);
        spinnerPassengerId = findViewById(R.id.spinnerPassengerId);
        editTextPoints = findViewById(R.id.editTextPoints);
        buttonTransfer = findViewById(R.id.buttonTransfer);
        buttonBack = findViewById(R.id.buttonBack);

                buttonBack.setOnClickListener(v -> finish());

                passengerIdsList = new ArrayList<>();
        passengerIdsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, passengerIdsList);
        passengerIdsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPassengerId.setAdapter(passengerIdsAdapter);

                buttonTransfer.setOnClickListener(v -> {
                        String selectedPid = (String) spinnerPassengerId.getSelectedItem();
            String pointsStr = editTextPoints.getText().toString().trim();
            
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
            
                        transferPoints(selectedPid, points);
        });

                fetchCurrentPoints();
        
                fetchPassengerIds();
    }

    private void fetchCurrentPoints() {
                if (pid == null || pid.isEmpty()) {
            Log.e("MainActivity6", "fetchCurrentPoints - PID is null or empty.");
            textViewCurrentPoints.setText("Your current points: Error (Invalid ID)");
            return;
        }
        String url = "http://10.0.2.2:8080/frequentflier/Info.jsp?pid=" + pid;
        Log.d("MainActivity6", "Fetching current points from: " + url);

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    Log.d("MainActivity6", "Info response for points: " + response);

                    if (response == null || response.trim().isEmpty()) {
                         Log.e("MainActivity6", "Received null or empty response for current points.");
                         textViewCurrentPoints.setText("Your current points: Error (No Response)");
                         return;
                    }

                    String cleanResponse = response.trim();

                    if (cleanResponse.startsWith("None#") || cleanResponse.startsWith("Error#")) {
                        String msg = cleanResponse.contains("#") ? cleanResponse.substring(cleanResponse.indexOf("#") + 1).replace("#","") : cleanResponse;
                        Log.e("MainActivity6", "Error/None fetching points: " + msg);
                        textViewCurrentPoints.setText("Your current points: Error");
                        Toast.makeText(MainActivity6.this, "Could not fetch current points: " + msg, Toast.LENGTH_LONG).show();
                    } else {
                                                String[] parts = cleanResponse.split("#");
                        Log.d("MainActivity6", "Split info parts for points: " + Arrays.toString(parts));

                                                if (parts.length >= 2 && !parts[1].isEmpty()) {
                                                        currentPoints = parts[1].trim();                             textViewCurrentPoints.setText("Your current points: " + currentPoints);
                            Log.d("MainActivity6", "Successfully fetched current points: " + currentPoints);
                        } else {
                            Log.e("MainActivity6", "Failed to parse points from response: " + response);
                            textViewCurrentPoints.setText("Your current points: Error (Parse Failed)");
                            Toast.makeText(MainActivity6.this, "Could not parse points data", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                error -> {
                    Log.e("MainActivity6", "Volley error fetching current points: " + error.toString());
                    textViewCurrentPoints.setText("Your current points: Error (Network)");
                    Toast.makeText(MainActivity6.this, "Network error fetching your points", Toast.LENGTH_LONG).show();
                });

        queue.add(stringRequest);
    }

    private void fetchPassengerIds() {
                if (pid == null || pid.isEmpty()) {
            Log.e("MainActivity6", "fetchPassengerIds - PID is null or empty.");
            buttonTransfer.setEnabled(false);             return;
        }
        String url = "http://10.0.2.2:8080/frequentflier/GetPassengerids.jsp?pid=" + pid;
        Log.d("MainActivity6", "Fetching passenger IDs from: " + url);

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    Log.d("MainActivity6", "Passenger IDs response: " + response);

                                        passengerIdsList.clear();

                    if (response == null || response.trim().isEmpty()) {
                        Log.e("MainActivity6", "Received null or empty response for passenger IDs.");
                        Toast.makeText(this, "No passenger ID data received", Toast.LENGTH_LONG).show();
                        buttonTransfer.setEnabled(false);
                        passengerIdsAdapter.notifyDataSetChanged();                         return;
                    }

                    String cleanResponse = response.trim();

                    if (cleanResponse.startsWith("None#")) {
                         String msg = cleanResponse.substring("None#".length()).replace("#","");
                         Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                         Log.d("MainActivity6", "No other passengers found: " + msg);
                         buttonTransfer.setEnabled(false);                     } else if (cleanResponse.startsWith("Error#")) {
                        String errorMsg = cleanResponse.substring("Error#".length()).replace("#","");
                        Toast.makeText(this, "Server Error: " + errorMsg, Toast.LENGTH_LONG).show();
                        Log.e("MainActivity6", "Server error fetching passenger IDs: " + errorMsg);
                        buttonTransfer.setEnabled(false);                     } else {
                                                String[] passengers = cleanResponse.split("#");
                         Log.d("MainActivity6", "Split passenger IDs: " + Arrays.toString(passengers));

                        for (String passenger : passengers) {
                            String trimmedPid = passenger.trim();
                            if (!trimmedPid.isEmpty()) {                                 passengerIdsList.add(trimmedPid);
                                Log.d("MainActivity6", "Added passenger ID: " + trimmedPid);
                            }
                        }
                                                buttonTransfer.setEnabled(!passengerIdsList.isEmpty());
                        if (passengerIdsList.isEmpty()) {
                             Toast.makeText(this, "No other passengers available for transfer", Toast.LENGTH_LONG).show();
                        }
                    }

                                        passengerIdsAdapter.notifyDataSetChanged();

                },
                error -> {
                    Log.e("MainActivity6", "Volley error fetching passenger IDs: " + error.toString());
                    Toast.makeText(MainActivity6.this, "Network error fetching passenger data", Toast.LENGTH_LONG).show();
                    buttonTransfer.setEnabled(false);                     passengerIdsList.clear();                     passengerIdsAdapter.notifyDataSetChanged();
                });

        queue.add(stringRequest);
    }

    private void transferPoints(String destinationPid, int points) {
                 if (pid == null || pid.isEmpty() || destinationPid == null || destinationPid.isEmpty() || points <= 0) {
            Log.e("MainActivity6", "transferPoints - Invalid parameters provided.");
            Toast.makeText(MainActivity6.this, "Invalid input for transfer.", Toast.LENGTH_SHORT).show();
            return;
        }

        String url = "http://10.0.2.2:8080/frequentflier/TransferPoints.jsp?spid=" + pid
                     + "&dpid=" + destinationPid + "&npoints=" + points;
        Log.d("MainActivity6", "Transferring points using URL: " + url);

                textViewTransferResult.setText("Transferring...");
        textViewTransferResult.setVisibility(View.VISIBLE); 
        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    Log.d("MainActivity6", "Transfer response: " + response);

                    if (response == null || response.trim().isEmpty()) {
                        Log.e("MainActivity6", "Received null or empty response for transfer.");
                        textViewTransferResult.setText("Transfer Status: Error (No Response)");
                        Toast.makeText(MainActivity6.this, "No response from server during transfer", Toast.LENGTH_LONG).show();
                        return;
                    }

                    String cleanResponse = response.trim();
                    String message = ""; 
                                        if (cleanResponse.contains("#")) {
                         message = cleanResponse.substring(cleanResponse.indexOf("#") + 1);
                         if (message.endsWith("#")) {
                             message = message.substring(0, message.length() - 1);
                         }
                    } else {
                        message = cleanResponse;                     }


                    if (cleanResponse.startsWith("Success#")) {
                        textViewTransferResult.setText("Status: " + message);                         Toast.makeText(MainActivity6.this, "Points transferred successfully!", Toast.LENGTH_LONG).show();
                        editTextPoints.setText("");                                                 fetchCurrentPoints();
                    } else if (cleanResponse.startsWith("Error#")) {
                         textViewTransferResult.setText("Status: Failed - " + message);                          Toast.makeText(MainActivity6.this, "Transfer failed: " + message, Toast.LENGTH_LONG).show();
                         Log.e("MainActivity6", "Transfer error: " + message);
                    } else {
                                                 textViewTransferResult.setText("Status: Unexpected Response - " + cleanResponse);
                         Toast.makeText(MainActivity6.this, "Unexpected server response: " + cleanResponse, Toast.LENGTH_LONG).show();
                         Log.e("MainActivity6", "Unexpected transfer response: " + cleanResponse);
                    }
                },
                error -> {
                    Log.e("MainActivity6", "Volley error transferring points: " + error.toString());
                    textViewTransferResult.setText("Status: Error - " + error.getMessage());
                    Toast.makeText(MainActivity6.this, "Network error during transfer", Toast.LENGTH_LONG).show();
                });

                stringRequest.setRetryPolicy(new com.android.volley.DefaultRetryPolicy(
                15000,                 0,                     com.android.volley.DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));

        queue.add(stringRequest);
    }
}
