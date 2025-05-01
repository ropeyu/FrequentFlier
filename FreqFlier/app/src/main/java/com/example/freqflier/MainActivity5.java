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

public class MainActivity5 extends AppCompatActivity {

    private String pid;
    private Spinner spinnerAwardId;
    private TextView textViewAwardDescription, textViewPointsNeeded;
    private ListView listViewRedemptions;
    private List<String> awardIdsList;
    private ArrayAdapter<String> awardIdsAdapter;
    private List<String> redemptionsList;
    private ArrayAdapter<String> redemptionsAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main5);

        // Get passenger ID from intent
        pid = getIntent().getStringExtra("pid");
        if (pid == null || pid.isEmpty()) {
            Toast.makeText(this, "Error: No passenger ID provided", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Initialize UI components
        spinnerAwardId = findViewById(R.id.spinnerAwardId);
        textViewAwardDescription = findViewById(R.id.textViewAwardDescription);
        textViewPointsNeeded = findViewById(R.id.textViewPointsNeeded);
        listViewRedemptions = findViewById(R.id.listViewRedemptions);
        Button buttonBack = findViewById(R.id.buttonBack);

        // Set up back button
        buttonBack.setOnClickListener(v -> finish());

        // Initialize lists and adapters
        awardIdsList = new ArrayList<>();
        awardIdsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, awardIdsList);
        awardIdsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAwardId.setAdapter(awardIdsAdapter);

        redemptionsList = new ArrayList<>();
        redemptionsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, redemptionsList);
        listViewRedemptions.setAdapter(redemptionsAdapter);

        // Set up spinner selection listener
        spinnerAwardId.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedAwardId = awardIdsList.get(position);
                getRedemptionDetails(selectedAwardId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                textViewAwardDescription.setText("Description: ");
                textViewPointsNeeded.setText("Points Needed: ");
                redemptionsList.clear();
                redemptionsAdapter.notifyDataSetChanged();
            }
        });

        // Fetch award IDs
        getAwardIds();
    }

    private void getAwardIds() {
        String url = "http://10.0.2.2:8080/frequentflier/AwardIds.jsp?pid=" + pid;
        Log.d("MainActivity5", "Fetching award IDs from: " + url);

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    Log.d("MainActivity5", "Award IDs response: " + response);
                    
                    // Clear current list
                    awardIdsList.clear();
                    
                    // Check for error response
                    if (response.contains("Error:")) {
                        Toast.makeText(this, "Error retrieving award IDs: " + response, Toast.LENGTH_LONG).show();
                        return;
                    }
                    
                    // Parse award IDs from response
                    // Format expected: awardid1#awardid2#awardid3#...
                    String[] awards = response.split("#");
                    for (String award : awards) {
                        if (!award.trim().isEmpty()) {
                            awardIdsList.add(award.trim());
                        }
                    }
                    
                    // Update adapter
                    awardIdsAdapter.notifyDataSetChanged();
                    
                    // If we have award IDs, select the first one to show details
                    if (!awardIdsList.isEmpty()) {
                        spinnerAwardId.setSelection(0);
                    } else {
                        Toast.makeText(this, "No awards available", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("MainActivity5", "Error fetching award IDs: " + error.getMessage());
                    Toast.makeText(MainActivity5.this, "Error fetching award data", Toast.LENGTH_LONG).show();
                });

        queue.add(stringRequest);
    }

    private void getRedemptionDetails(String awardId) {
        String url = "http://10.0.2.2:8080/frequentflier/RedemptionDetails.jsp?awardid=" + awardId + "&pid=" + pid;
        Log.d("MainActivity5", "Fetching redemption details from: " + url);

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    Log.d("MainActivity5", "Redemption details response: " + response);
                    
                    // Clear redemptions list
                    redemptionsList.clear();
                    
                    // Check for error response
                    if (response.contains("Error:")) {
                        Toast.makeText(this, "Error: " + response, Toast.LENGTH_LONG).show();
                        return;
                    }
                    
                    // Parse redemption details from response
                    // Format might be: award_description, points_needed#redemption_date1, center_name1#redemption_date2, center_name2#...
                    String[] parts = response.split("#");
                    
                    if (parts.length > 0) {
                        // First part contains award details
                        String[] awardDetails = parts[0].split(", ");
                        if (awardDetails.length >= 2) {
                            String description = awardDetails[0].trim();
                            String pointsNeeded = awardDetails[1].trim();
                            
                            textViewAwardDescription.setText("Description: " + description);
                            textViewPointsNeeded.setText("Points Needed: " + pointsNeeded);
                        }
                        
                        // Remaining parts contain redemption details
                        for (int i = 1; i < parts.length; i++) {
                            if (!parts[i].trim().isEmpty()) {
                                String[] redemptionDetails = parts[i].split(", ");
                                if (redemptionDetails.length >= 2) {
                                    String redemptionDate = redemptionDetails[0].trim();
                                    String centerName = redemptionDetails[1].trim();
                                    redemptionsList.add("Date: " + redemptionDate + "\nExchange Center: " + centerName);
                                }
                            }
                        }
                        
                        // Update redemptions adapter
                        redemptionsAdapter.notifyDataSetChanged();
                    } else {
                        // No valid response format
                        textViewAwardDescription.setText("Description: N/A");
                        textViewPointsNeeded.setText("Points Needed: N/A");
                        Toast.makeText(this, "No redemption details available", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    Log.e("MainActivity5", "Error fetching redemption details: " + error.getMessage());
                    Toast.makeText(MainActivity5.this, "Error fetching redemption details", Toast.LENGTH_LONG).show();
                });

        queue.add(stringRequest);
    }
}
