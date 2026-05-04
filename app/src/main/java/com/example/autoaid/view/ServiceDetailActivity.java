package com.example.autoaid.view;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.autoaid.databinding.ActivityServiceDetailBinding;

public class ServiceDetailActivity extends AppCompatActivity {
    private ActivityServiceDetailBinding binding;
    private double currentLat, currentLon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityServiceDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String serviceName = getIntent().getStringExtra("service_name");
        currentLat = getIntent().getDoubleExtra("lat", 0.0);
        currentLon = getIntent().getDoubleExtra("lon", 0.0);

        binding.tvServiceTitle.setText(serviceName != null ? serviceName : "Roadside Service");

        if (serviceName != null) {
            if (serviceName.equalsIgnoreCase("Flat Tire")) {
                binding.cardDiyInstructions.setVisibility(android.view.View.VISIBLE);
                binding.tvDiySteps.setText("1. Secure the car in a safe area.\n2. Loosen bolts with a wrench.\n3. Jack up the car.\n4. Replace with spare tire.\n5. Tighten bolts.");
            } else if (serviceName.equalsIgnoreCase("Battery Jump")) {
                binding.cardDiyInstructions.setVisibility(android.view.View.VISIBLE);
                binding.tvDiySteps.setText("1. Position working car nose-to-nose.\n2. Connect Red to dead battery positive (+).\n3. Connect other Red to good battery (+).\n4. Connect Black to good battery negative (-).\n5. Connect other Black to unpainted metal.");
            } else if (serviceName.equalsIgnoreCase("Engine Issue") || 
                       serviceName.equalsIgnoreCase("Accident Help") || 
                       serviceName.equalsIgnoreCase("Towing Service")) {
                binding.cardSafetyAlert.setVisibility(android.view.View.VISIBLE);
            }
        }

        binding.btnConfirmRequest.setOnClickListener(v -> {
            Toast.makeText(this, "Service Requested Successfully!", Toast.LENGTH_LONG).show();
            finish();
        });

        binding.btnShareWhatsapp.setOnClickListener(v -> {
            if (currentLat != 0.0 && currentLon != 0.0) {
                String mapsUrl = "https://www.google.com/maps?q=" + currentLat + "," + currentLon;
                String message = "I need help with my vehicle. My location is: " + mapsUrl;
                
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setType("text/plain");
                intent.setPackage("com.whatsapp");
                intent.putExtra(Intent.EXTRA_TEXT, message);
                
                try {
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(this, "WhatsApp not installed.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Location data not available.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
