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
import java.util.Arrays;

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

                pid = getIntent().getStringExtra("pid");
        if (pid == null || pid.isEmpty()) {
            Toast.makeText(this, "Error: No passenger ID provided", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

                spinnerAwardId = findViewById(R.id.spinnerAwardId);
        textViewAwardDescription = findViewById(R.id.textViewAwardDescription);
        textViewPointsNeeded = findViewById(R.id.textViewPointsNeeded);
        listViewRedemptions = findViewById(R.id.listViewRedemptions);
        Button buttonBack = findViewById(R.id.buttonBack);

                buttonBack.setOnClickListener(v -> finish());

                awardIdsList = new ArrayList<>();
        awardIdsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, awardIdsList);
        awardIdsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAwardId.setAdapter(awardIdsAdapter);

        redemptionsList = new ArrayList<>();
        redemptionsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, redemptionsList);
        listViewRedemptions.setAdapter(redemptionsAdapter);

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

                getAwardIds();
    }

    private void getAwardIds() {
                if (pid == null || pid.isEmpty()) {
             Log.e("MainActivity5", "getAwardIds - PID is null or empty.");
             return;
        }
        String url = "http://10.0.2.2:8080/frequentflier/AwardIds.jsp?pid=" + pid;
        Log.d("MainActivity5", "Fetching award IDs from: " + url);

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    Log.d("MainActivity5", "Award IDs response: " + response);

                                        awardIdsList.clear();

                     if (response == null || response.trim().isEmpty()) {
                        Log.e("MainActivity5", "Received null or empty response for award IDs.");
                        Toast.makeText(this, "No award ID data received", Toast.LENGTH_LONG).show();
                        awardIdsAdapter.notifyDataSetChanged();                         return;
                    }

                    String cleanResponse = response.trim();

                    if (cleanResponse.startsWith("None#")) {
                        String msg = cleanResponse.substring("None#".length()).replace("#","");
                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                        Log.d("MainActivity5", "No award IDs found: " + msg);
                    } else if (cleanResponse.startsWith("Error#")) {
                        String errorMsg = cleanResponse.substring("Error#".length()).replace("#","");
                        Toast.makeText(this, "Server Error: " + errorMsg, Toast.LENGTH_LONG).show();
                        Log.e("MainActivity5", "Server error fetching award IDs: " + errorMsg);
                    } else {
                                                String[] awards = cleanResponse.split("#");
                        Log.d("MainActivity5", "Split award IDs: " + Arrays.toString(awards));

                        for (String award : awards) {
                            String trimmedAward = award.trim();
                            if (!trimmedAward.isEmpty()) {                                 awardIdsList.add(trimmedAward);
                                Log.d("MainActivity5", "Added award ID: " + trimmedAward);
                            }
                        }
                    }

                                        awardIdsAdapter.notifyDataSetChanged();

                                        if (!awardIdsList.isEmpty()) {
                        spinnerAwardId.setSelection(0);                     } else {
                        textViewAwardDescription.setText("Description: ");
                        textViewPointsNeeded.setText("Points Needed: ");
                        redemptionsList.clear();
                        redemptionsAdapter.notifyDataSetChanged();
                         if (!cleanResponse.startsWith("None#") && !cleanResponse.startsWith("Error#")) {
                            Toast.makeText(this, "No awards available to select", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                error -> {
                    Log.e("MainActivity5", "Volley error fetching award IDs: " + error.toString());
                    Toast.makeText(MainActivity5.this, "Network error fetching award data", Toast.LENGTH_LONG).show();
                                        awardIdsList.clear();
                    awardIdsAdapter.notifyDataSetChanged();
                    textViewAwardDescription.setText("Description: ");
                    textViewPointsNeeded.setText("Points Needed: ");
                    redemptionsList.clear();
                    redemptionsAdapter.notifyDataSetChanged();
                });

        queue.add(stringRequest);
    }

    private void getRedemptionDetails(String awardId) {
                 if (pid == null || pid.isEmpty() || awardId == null || awardId.isEmpty()) {
            Log.e("MainActivity5", "getRedemptionDetails - PID or AwardID is null or empty.");
            return;
        }
        String url = "http://10.0.2.2:8080/frequentflier/RedemptionDetails.jsp?awardid=" + awardId.trim() + "&pid=" + pid.trim();
        Log.d("MainActivity5", "Fetching redemption details for award " + awardId + " from: " + url);

        RequestQueue queue = Volley.newRequestQueue(this);
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    Log.d("MainActivity5", "Redemption details response for " + awardId + ": " + response);

                                        redemptionsList.clear();

                    if (response == null || response.trim().isEmpty()) {
                        Log.e("MainActivity5", "Received null or empty response for redemption details.");
                        Toast.makeText(this, "No redemption details received", Toast.LENGTH_LONG).show();
                        textViewAwardDescription.setText("Description: Error");
                        textViewPointsNeeded.setText("Points Needed: Error");
                        redemptionsAdapter.notifyDataSetChanged();                         return;
                    }

                    String cleanResponse = response.trim();

                    if (cleanResponse.startsWith("None#")) {
                        String msg = cleanResponse.substring("None#".length()).replace("#","");
                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                        Log.d("MainActivity5", "Redemption not found: " + msg);
                                                textViewAwardDescription.setText("Description: N/A");
                        textViewPointsNeeded.setText("Points Needed: N/A");
                        redemptionsList.add("No redemption details found for this award.");                     } else if (cleanResponse.startsWith("Error#")) {
                        String errorMsg = cleanResponse.substring("Error#".length()).replace("#","");
                        Toast.makeText(this, "Server Error: " + errorMsg, Toast.LENGTH_LONG).show();
                        Log.e("MainActivity5", "Server error fetching redemption details: " + errorMsg);
                        textViewAwardDescription.setText("Description: Error");
                        textViewPointsNeeded.setText("Points Needed: Error");
                        redemptionsList.add("Error loading details.");                     } else {
                                                String[] parts = cleanResponse.split("#");
                        Log.d("MainActivity5", "Split redemption detail parts: " + Arrays.toString(parts));

                                                if (parts.length >= 4) {
                            String description = parts[0].trim();
                            String pointsNeeded = parts[1].trim();
                            String redemptionDate = parts[2].trim();                             String centerName = parts[3].trim();

                            textViewAwardDescription.setText("Description: " + description);
                            textViewPointsNeeded.setText("Points Needed: " + pointsNeeded);

                                                                                                                                            redemptionsList.add("Date: " + redemptionDate + "\nExchange Center: " + centerName);
                            Log.d("MainActivity5", "Added Redemption: Date=" + redemptionDate + ", Center=" + centerName);

                                                                                    
                        } else {
                                                        Log.e("MainActivity5", "Unexpected redemption details format: " + response);
                            Toast.makeText(this, "Could not parse redemption details", Toast.LENGTH_SHORT).show();
                            textViewAwardDescription.setText("Description: Parse Error");
                            textViewPointsNeeded.setText("Points Needed: Parse Error");
                            redemptionsList.add("Could not parse details.");                         }
                    }
                                        redemptionsAdapter.notifyDataSetChanged();
                },
                error -> {
                    Log.e("MainActivity5", "Volley error fetching redemption details for " + awardId + ": " + error.toString());
                    Toast.makeText(MainActivity5.this, "Network error fetching redemption details", Toast.LENGTH_LONG).show();
                                        textViewAwardDescription.setText("Description: Network Error");
                    textViewPointsNeeded.setText("Points Needed: Network Error");
                    redemptionsList.clear();
                    redemptionsList.add("Network error loading details.");                     redemptionsAdapter.notifyDataSetChanged();
                });

        queue.add(stringRequest);
    }
}
