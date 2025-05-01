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

                String url = "http://10.0.2.2:8080/frequentflier/login?user=" + username + "&pass=" + password;

                RequestQueue queue = Volley.newRequestQueue(MainActivity.this);

                // Log the URL being accessed
                Log.d("MainActivity", "Sending login request to: " + url);
                
                StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                        new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                // Log the response
                                Log.d("MainActivity", "Login response: " + response);
                                
                                // Handle response
                                if (response.startsWith("Yes:")) {
                                    try {
                                        // Successful login
                                        int pid = Integer.parseInt(response.split(":")[1]);
                                        Log.d("MainActivity", "Login successful, pid: " + pid);

                                        // move to MainActivity2
                                        Intent intent = new Intent(MainActivity.this, MainActivity2.class);
                                        intent.putExtra("pid", String.valueOf(pid)); // Pass the pid to the next activity
                                        startActivity(intent);
                                        Toast.makeText(MainActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();
                                    } catch (NumberFormatException e) {
                                        Log.e("MainActivity", "Error parsing pid: " + e.getMessage());
                                        Toast.makeText(MainActivity.this, "Error processing login response", Toast.LENGTH_LONG).show();
                                    }
                                } else if (response.equals("No")) {
                                    Log.d("MainActivity", "Login failed: incorrect credentials");
                                    Toast.makeText(MainActivity.this, "Please make sure username & password are both correct.", Toast.LENGTH_LONG).show();
                                } else {
                                    Log.e("MainActivity", "Unexpected login response: " + response);
                                    Toast.makeText(MainActivity.this, "Unexpected Error: " + response, Toast.LENGTH_LONG).show();
                                }
                            }
                        }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        textView3.setText("Error: " + error.toString());
                    }
                });

                queue.add(stringRequest);

            }
        });
    }
}