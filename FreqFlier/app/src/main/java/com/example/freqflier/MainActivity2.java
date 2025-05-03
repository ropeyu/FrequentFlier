package com.example.freqflier;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy; import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.ImageRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.Arrays; 
public class MainActivity2 extends AppCompatActivity {

        private String passengerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        TextView textViewWB = findViewById(R.id.textViewWB);
        TextView textViewName = findViewById(R.id.textViewName);
        ImageView imageView = findViewById(R.id.imageView);
        TextView textViewPoints = findViewById(R.id.textViewPoints);
        Button button2 = findViewById(R.id.button2);         Button button3 = findViewById(R.id.button3);         Button button4 = findViewById(R.id.button4);         Button button5 = findViewById(R.id.button5);         Button buttonExit = findViewById(R.id.buttonExit); 
                button2.setEnabled(false);
        button3.setEnabled(false);
        button4.setEnabled(false);
        button5.setEnabled(false);
                
                passengerId = getIntent().getStringExtra("pid"); 
        if (passengerId != null && !passengerId.trim().isEmpty()) {
            Log.d("MainActivity2", "Received pid: " + passengerId);
                        fetchUserInfo(passengerId, textViewName, textViewPoints);

                        loadPassengerPhoto(passengerId, imageView);

                        setupButtonClickListeners(passengerId);

        } else {
            Log.e("MainActivity2", "Error: No valid passenger ID received from previous activity.");
            Toast.makeText(MainActivity2.this, "Error: No user information provided", Toast.LENGTH_LONG).show();
                                }
    }

        private void setupButtonClickListeners(String pid) {
        Button button2 = findViewById(R.id.button2);
        Button button3 = findViewById(R.id.button3);
        Button button4 = findViewById(R.id.button4);
        Button button5 = findViewById(R.id.button5);
        Button buttonExit = findViewById(R.id.buttonExit);

        button2.setOnClickListener(v -> {
            Toast.makeText(MainActivity2.this, "Viewing Flight Details", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity2.this, MainActivity4.class);
            intent.putExtra("pid", pid);             startActivity(intent);
        });

        button3.setOnClickListener(v -> {
            Toast.makeText(MainActivity2.this, "Viewing Available Flights", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity2.this, MainActivity3.class);
            intent.putExtra("pid", pid);             startActivity(intent);
        });

        button4.setOnClickListener(v -> {
            Toast.makeText(MainActivity2.this, "Redeeming Points", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity2.this, MainActivity5.class);
            intent.putExtra("pid", pid);             startActivity(intent);
        });

        button5.setOnClickListener(v -> {
            Toast.makeText(MainActivity2.this, "Transferring Points", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity2.this, MainActivity6.class);
            intent.putExtra("pid", pid);             startActivity(intent);
        });

        buttonExit.setOnClickListener(v -> {
            Toast.makeText(MainActivity2.this, "Logging out", Toast.LENGTH_SHORT).show();
                        finish();         });
    }


        private void enableActionButtons() {
        findViewById(R.id.button2).setEnabled(true);
        findViewById(R.id.button3).setEnabled(true);
        findViewById(R.id.button4).setEnabled(true);
        findViewById(R.id.button5).setEnabled(true);
                Log.d("MainActivity2", "Action buttons enabled.");
    }

        private void loadPassengerPhoto(String pid, ImageView imageView) {
                if (pid == null || pid.trim().isEmpty()) {
            Log.e("MainActivity2", "Cannot load photo, PID is invalid.");
            imageView.setImageResource(android.R.drawable.ic_dialog_alert);             return;
        }

                imageView.setScaleType(ImageView.ScaleType.CENTER_INSIDE); 
                String imageUrl = "http://10.0.2.2:8080/frequentflier/images/" + pid.trim() + ".jpeg";
        Log.d("MainActivity2", "Loading image from: " + imageUrl);

        RequestQueue requestQueue = Volley.newRequestQueue(this);

                ImageRequest imageRequest = new ImageRequest(imageUrl,
                bitmap -> {                                         imageView.setImageBitmap(bitmap);
                    Log.d("MainActivity2", "Image loaded successfully for pid: " + pid);
                },
                0,                 0,                 Bitmap.Config.ARGB_8888,                 error -> {                                         Log.e("MainActivity2", "Error loading image for pid: " + pid + " from " + imageUrl + " - " + error.getMessage());
                                        if (error.networkResponse != null) {
                        Log.e("MainActivity2", "Image load error status code: " + error.networkResponse.statusCode);
                        if (error.networkResponse.statusCode == 404) {
                            Toast.makeText(MainActivity2.this, "Passenger photo not found", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(MainActivity2.this, "Could not load passenger photo (Server Error)", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(MainActivity2.this, "Could not load passenger photo (Network Error)", Toast.LENGTH_SHORT).show();
                    }
                                        imageView.setImageResource(android.R.drawable.ic_menu_gallery);                 });

                requestQueue.add(imageRequest);
    }

    private void fetchUserInfo(String pid, TextView textViewName, TextView textViewPoints) {
                if (pid == null || pid.trim().isEmpty()) {
            Log.e("MainActivity2", "fetchUserInfo called with invalid PID: empty or null");
            textViewName.setText("Error: Invalid Passenger ID");
            textViewPoints.setText("");             Toast.makeText(this, "Invalid passenger ID provided", Toast.LENGTH_LONG).show();
            return;         }

                
                String url = "http://10.0.2.2:8080/frequentflier/Info.jsp?pid=" + pid.trim();

                Log.d("MainActivity2", "Fetching user info from URL: " + url);

        RequestQueue queue = Volley.newRequestQueue(MainActivity2.this);

        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                                        Log.d("MainActivity2", "Raw response from Info.jsp: '" + response + "'");

                                        if (response == null || response.trim().isEmpty()) {
                        Log.e("MainActivity2", "Empty or null response from server for pid: " + pid);
                        textViewName.setText("Error: No response");
                        textViewPoints.setText("");
                        Toast.makeText(MainActivity2.this, "Received empty response from server", Toast.LENGTH_LONG).show();
                        return;
                    }

                                        try {
                        String cleanResponse = response.trim(); 
                                                if (cleanResponse.startsWith("Error#")) {
                            String errorMessage = cleanResponse.substring("Error#".length());
                            if (errorMessage.endsWith("#")) {
                                errorMessage = errorMessage.substring(0, errorMessage.length() - 1);
                            }
                            Log.e("MainActivity2", "Server error for pid " + pid + ": " + errorMessage);
                            textViewName.setText("Server Error");
                            textViewPoints.setText("");
                            Toast.makeText(MainActivity2.this, "Server Error: " + errorMessage, Toast.LENGTH_LONG).show();

                        } else if (cleanResponse.startsWith("None#")) {
                             String noneMessage = cleanResponse.substring("None#".length());
                             if (noneMessage.endsWith("#")) {
                                 noneMessage = noneMessage.substring(0, noneMessage.length() - 1);
                             }
                             Log.e("MainActivity2", "Passenger not found for pid " + pid + ": " + noneMessage);
                             textViewName.setText("Passenger Not Found");
                             textViewPoints.setText("");
                             Toast.makeText(MainActivity2.this, noneMessage, Toast.LENGTH_LONG).show();

                        } else {
                                                         String[] parts = cleanResponse.split("#");
                            Log.d("MainActivity2", "Split info response into parts: " + Arrays.toString(parts) + " (Length: " + parts.length + ")");

                                                        if (parts.length >= 2 && !parts[0].isEmpty() && !parts[1].isEmpty()) {
                                String name = parts[0].trim();
                                String points = parts[1].trim();
                                Log.d("MainActivity2", "Parsed Name: " + name + ", Points: " + points);

                                                                textViewName.setText(name);
                                textViewPoints.setText("Points: " + points);

                                                                enableActionButtons();
                                Toast.makeText(MainActivity2.this, "Welcome, " + name, Toast.LENGTH_SHORT).show();

                            } else {
                                                                Log.e("MainActivity2", "Response format incorrect for pid " + pid + ". Raw: '" + response + "', Split parts: " + Arrays.toString(parts));
                                textViewName.setText("Error: Bad Format");
                                textViewPoints.setText("");
                                Toast.makeText(MainActivity2.this, "Could not parse user information (Bad Format)", Toast.LENGTH_LONG).show();
                            }
                        }
                    } catch (Exception e) {
                                                Log.e("MainActivity2", "Error parsing response for pid " + pid + ": " + e.getMessage() + ". Raw response: '" + response + "'", e);
                        textViewName.setText("Error Parsing");
                        textViewPoints.setText("");
                        Toast.makeText(MainActivity2.this, "Error processing server data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                },
                error -> {
                                        Log.e("MainActivity2", "Volley error fetching info for pid " + pid + ": " + error.toString());
                    if (error.networkResponse != null) {
                        Log.e("MainActivity2", "Volley status code: " + error.networkResponse.statusCode);
                    }
                    textViewName.setText("Error: Network Issue");
                    textViewPoints.setText("");
                    Toast.makeText(MainActivity2.this, "Network error fetching user data: " + error.getMessage(), Toast.LENGTH_LONG).show();
                }) {
                                                                                            };

                stringRequest.setRetryPolicy(new DefaultRetryPolicy(
                10000,                  DefaultRetryPolicy.DEFAULT_MAX_RETRIES,                 DefaultRetryPolicy.DEFAULT_BACKOFF_MULT         ));

                queue.add(stringRequest);
    }
}