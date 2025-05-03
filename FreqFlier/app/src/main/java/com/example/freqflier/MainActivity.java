package com.example.freqflier;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        TextView textView = findViewById(R.id.textView);
        TextView textView2 = findViewById(R.id.textView2);
        TextView textView3 = findViewById(R.id.textView3);
        EditText editText = findViewById(R.id.editTextUser);
        EditText editTextPW = findViewById(R.id.editTextPassword);
        Button button = findViewById(R.id.button);

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = editText.getText().toString();
                String password = editTextPW.getText().toString();

                                if (username.trim().isEmpty() || password.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please enter both username and password", Toast.LENGTH_SHORT).show();
                    return;
                }

                                String url = "http://10.0.2.2:8080/frequentflier/login?user=" + username + "&pass=" + password;

                RequestQueue queue = Volley.newRequestQueue(MainActivity.this);

                                Log.d("MainActivity", "Sending login request to: " + url);

                StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                        new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                                                Log.d("MainActivity", "Login response: " + response);

                                                                if (response != null && response.startsWith("Yes#")) {
                                    try {
                                                                                String[] parts = response.split("#");
                                                                                Log.d("MainActivity", "Split response parts: " + Arrays.toString(parts));

                                        if (parts.length > 1 && !parts[1].isEmpty()) {
                                            String pidStr = parts[1];
                                            int pid = Integer.parseInt(pidStr);
                                            Log.d("MainActivity", "Login successful, pid: " + pid);

                                                                                        Intent intent = new Intent(MainActivity.this, MainActivity2.class);
                                            intent.putExtra("pid", String.valueOf(pid));                                             startActivity(intent);
                                            Toast.makeText(MainActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();
                                        } else {
                                                                                        Log.e("MainActivity", "Error parsing pid from response: " + response);
                                            Toast.makeText(MainActivity.this, "Error processing login response (invalid format)", Toast.LENGTH_LONG).show();
                                        }
                                    } catch (NumberFormatException e) {
                                        Log.e("MainActivity", "Error parsing pid (NumberFormatException): " + e.getMessage() + " from response: " + response);
                                        Toast.makeText(MainActivity.this, "Error processing login response (parsing pid)", Toast.LENGTH_LONG).show();
                                    } catch (Exception e) {                                         Log.e("MainActivity", "Error splitting/processing response: " + e.getMessage() + " from response: " + response);
                                        Toast.makeText(MainActivity.this, "Error processing login response (general)", Toast.LENGTH_LONG).show();
                                    }
                                } else if (response != null && response.equals("No#")) {                                     Log.d("MainActivity", "Login failed: incorrect credentials");
                                    Toast.makeText(MainActivity.this, "Please make sure username & password are both correct.", Toast.LENGTH_LONG).show();
                                } else if (response != null && response.startsWith("Error#")) {                                     Log.e("MainActivity", "Server error response: " + response);
                                                                        String errorMessage = response.substring("Error#".length());
                                    if (errorMessage.endsWith("#")) {
                                        errorMessage = errorMessage.substring(0, errorMessage.length() - 1);
                                    }
                                    Toast.makeText(MainActivity.this, "Server Error: " + errorMessage, Toast.LENGTH_LONG).show();
                                    textView3.setText("Server Error: " + errorMessage);                                 }
                                else {
                                                                        Log.e("MainActivity", "Unexpected or null login response: " + response);
                                    Toast.makeText(MainActivity.this, "Unexpected response from server: " + (response == null ? "null" : response) , Toast.LENGTH_LONG).show();
                                    textView3.setText("Unexpected Response: " + (response == null ? "null" : response));                                 }
                            }
                        }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                                                Log.e("MainActivity", "Volley error: " + error.toString());
                        if (error.networkResponse != null) {
                             Log.e("MainActivity", "Volley status code: " + error.networkResponse.statusCode);
                        }
                                                textView3.setText("Network Error: " + error.getMessage());
                        Toast.makeText(MainActivity.this, "Network error. Please check connection and server.", Toast.LENGTH_LONG).show();
                    }
                });

                                queue.add(stringRequest);

            }
        });
    }
}