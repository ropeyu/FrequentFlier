package com.example.freqflier;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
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

        // Retrieve the pid passed from MainActivity
        String pid = getIntent().getStringExtra("pid");

        if (pid != null) {
            // Fetch user info from Info.jsp
            fetchUserInfo(pid, textViewName, textViewPoints);
        }
    }

    private void fetchUserInfo(String pid, TextView textViewName, TextView textViewPoints) {
        // URL for Info.jsp with the pid
        String url = "http://10.0.2.2:8080/frequentflier/Info.jsp?pid=" + pid;

        RequestQueue queue = Volley.newRequestQueue(MainActivity2.this);

        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        // Log the response to verify it's what you expect
                        Log.d("MainActivity2", "Response: " + response);

                        // Process the response and extract the name and points
                        String[] parts = response.split(", ");
                        if (parts.length == 2) {
                            String name = parts[0].trim();
                            String points = parts[1].trim();

                            // Display the name and points in the corresponding TextViews
                            textViewName.setText(name);
                            textViewPoints.setText("Points: " + points);
                        } else {
                            textViewName.setText("Error retrieving info");
                            textViewPoints.setText("");
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                // Handle error response
                textViewName.setText("Error: " + error.getMessage());
                textViewPoints.setText("");
            }
        });

        queue.add(stringRequest);
    }
}