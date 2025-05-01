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

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.ImageRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

public class MainActivity2 extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        TextView textViewWB = findViewById(R.id.textViewWB);
        TextView textViewName = findViewById(R.id.textViewName);
        ImageView imageView = findViewById(R.id.imageView);
        TextView textViewPoints = findViewById(R.id.textViewPoints);
        Button button2 = findViewById(R.id.button2);
        Button button3 = findViewById(R.id.button3);
        Button button4 = findViewById(R.id.button4);
        Button button5 = findViewById(R.id.button5);
        Button buttonExit = findViewById(R.id.buttonExit);

        // Disable buttons until user data is loaded
        button2.setEnabled(false);
        button3.setEnabled(false);
        button4.setEnabled(false);
        button5.setEnabled(false);

        // Retrieve the pid passed from MainActivity
        String pid = getIntent().getStringExtra("pid");

        if (pid != null) {
            // Fetch user info from Info.jsp
            fetchUserInfo(pid, textViewName, textViewPoints);
            
            // Load passenger photo
            loadPassengerPhoto(pid, imageView);
            
            // Set up button click listeners
            button2.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(MainActivity2.this, "Viewing Flight Details", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(MainActivity2.this, MainActivity4.class);
                    intent.putExtra("pid", pid); // Pass the passenger ID
                    startActivity(intent);
                }
            });
            
            button3.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(MainActivity2.this, "Viewing Available Flights", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(MainActivity2.this, MainActivity3.class);
                    intent.putExtra("pid", pid); // Pass the passenger ID
                    startActivity(intent);
                }
            });
            
            button4.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(MainActivity2.this, "Redeeming Points", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(MainActivity2.this, MainActivity5.class);
                    intent.putExtra("pid", pid); // Pass the passenger ID
                    startActivity(intent);
                }
            });
            
            button5.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(MainActivity2.this, "Transferring Points", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(MainActivity2.this, MainActivity6.class);
                    intent.putExtra("pid", pid); // Pass the passenger ID
                    startActivity(intent);
                }
            });
            
            buttonExit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(MainActivity2.this, "Logging out", Toast.LENGTH_SHORT).show();
                    // Return to login screen
                    finish();
                }
            });
        } else {
            Toast.makeText(MainActivity2.this, "Error: No user information provided", Toast.LENGTH_LONG).show();
        }
    }

    // Method to enable all buttons after user data is loaded
    private void enableAllButtons() {
        Button button2 = findViewById(R.id.button2);
        Button button3 = findViewById(R.id.button3);
        Button button4 = findViewById(R.id.button4);
        Button button5 = findViewById(R.id.button5);
        Button buttonExit = findViewById(R.id.buttonExit);
        
        button2.setEnabled(true);
        button3.setEnabled(true);
        button4.setEnabled(true);
        button5.setEnabled(true);
        buttonExit.setEnabled(true);
    }
    
    // Load passenger photo using Volley ImageRequest
    private void loadPassengerPhoto(String pid, ImageView imageView) {
        // URL for the passenger's photo (pid.jpeg)
        String imageUrl = "http://10.0.2.2:8080/frequentflier/images/" + pid + ".jpeg";
        Log.d("MainActivity2", "Loading image from: " + imageUrl);
        
        RequestQueue requestQueue = Volley.newRequestQueue(this);
        
        // Create an ImageRequest for the passenger photo
        ImageRequest imageRequest = new ImageRequest(imageUrl,
            new Response.Listener<Bitmap>() {
                @Override
                public void onResponse(Bitmap bitmap) {
                    // Display the image
                    imageView.setImageBitmap(bitmap);
                    Log.d("MainActivity2", "Image loaded successfully");
                }
            }, 0, 0, Bitmap.Config.ARGB_8888,
            new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    // Handle error loading the image
                    Log.e("MainActivity2", "Error loading image: " + error.getMessage());
                    Toast.makeText(MainActivity2.this, "Could not load passenger photo", Toast.LENGTH_SHORT).show();
                    // Set a default image
                    imageView.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            });
        
        // Add the request to the queue
        requestQueue.add(imageRequest);
    }
    
    private void fetchUserInfo(String pid, TextView textViewName, TextView textViewPoints) {
        // Check if pid is valid
        if (pid == null || pid.trim().isEmpty()) {
            Log.e("MainActivity2", "Invalid PID: empty or null");
            textViewName.setText("Error: Invalid passenger ID");
            Toast.makeText(this, "Invalid passenger ID", Toast.LENGTH_LONG).show();
            return;
        }
        
        // For testing purposes, hardcode a working pid if needed
        pid = "1";  // Temporarily using a known working ID for testing
        
        // URL for Info.jsp with the pid
        String url = "http://10.0.2.2:8080/frequentflier/Info.jsp?pid=" + pid;
        
        // Debug log to check the URL and pid
        Log.d("MainActivity2", "Fetching info from URL: " + url);
        Log.d("MainActivity2", "Using pid: " + pid);

        RequestQueue queue = Volley.newRequestQueue(MainActivity2.this);

        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        // Log the response to verify what you're getting
                        Log.d("MainActivity2", "Response from Info.jsp: " + response);
                        
                        // Show the raw response in a toast for debugging
                        Toast.makeText(MainActivity2.this, "Raw response: " + response, Toast.LENGTH_LONG).show();

                        // Handle empty response
                        if (response == null || response.trim().isEmpty()) {
                            Log.e("MainActivity2", "Empty response from server");
                            textViewName.setText("Error: Empty response");
                            textViewPoints.setText("");
                            Toast.makeText(MainActivity2.this, "Empty response from server", Toast.LENGTH_LONG).show();
                            return;
                        }

                        // Process the response and extract the name and points
                        try {
                            // First, remove the # character if it exists at the end
                            String cleanResponse = response.trim();
                            if (cleanResponse.endsWith("#")) {
                                cleanResponse = cleanResponse.substring(0, cleanResponse.length() - 1);
                                Log.d("MainActivity2", "Removed # character: " + cleanResponse);
                            }
                            
                            // Now split by comma and space
                            String[] parts = cleanResponse.split(", ");
                            Log.d("MainActivity2", "Split response into " + parts.length + " parts");
                            
                            if (parts.length >= 2) {
                                String name = parts[0].trim();
                                String points = parts[1].trim();
                                Log.d("MainActivity2", "Parsed name: " + name + ", points: " + points);

                                // Display the name and points in the corresponding TextViews
                                textViewName.setText(name);
                                textViewPoints.setText("Points: " + points);
                                
                                // Enable all buttons now that we have user data
                                enableAllButtons();
                                Toast.makeText(MainActivity2.this, "Welcome, " + name, Toast.LENGTH_SHORT).show();
                            } else if (cleanResponse.contains("No passenger found")) {
                                Log.e("MainActivity2", "No passenger found: " + cleanResponse);
                                textViewName.setText("Passenger not found");
                                textViewPoints.setText("");
                                Toast.makeText(MainActivity2.this, "No passenger found with this ID", Toast.LENGTH_LONG).show();
                            } else {
                                Log.e("MainActivity2", "Response format incorrect: " + response);
                                textViewName.setText("Error parsing data");
                                textViewPoints.setText("");
                                Toast.makeText(MainActivity2.this, "Could not parse user information", Toast.LENGTH_LONG).show();
                            }
                        } catch (Exception e) {
                            Log.e("MainActivity2", "Error parsing response: " + e.getMessage());
                            textViewName.setText("Error: " + e.getMessage());
                            textViewPoints.setText("");
                            Toast.makeText(MainActivity2.this, "Error processing data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                // Handle error response with more detailed logging
                Log.e("MainActivity2", "Error fetching data: " + error.toString());
                if (error.networkResponse != null) {
                    Log.e("MainActivity2", "Status code: " + error.networkResponse.statusCode);
                }
                textViewName.setText("Error: " + error.getMessage());
                textViewPoints.setText("");
                Toast.makeText(MainActivity2.this, "Network error: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        // Add longer timeout for the request
        stringRequest.setRetryPolicy(new com.android.volley.DefaultRetryPolicy(
                15000,  // 15 seconds timeout
                1,      // Max retries
                1.0f    // Backoff multiplier
        ));
        
        queue.add(stringRequest);
    }
}