package com.example.lab6_lightdetector;

import android.content.Context;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor lightSensor;
    private Sensor proximitySensor;

    private TextView textLight, textLightDesc, textProximity;
    private RelativeLayout mainLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI components
        mainLayout = findViewById(R.id.main_layout);
        textLight = findViewById(R.id.text_light);
        textLightDesc = findViewById(R.id.text_light_desc);
        textProximity = findViewById(R.id.text_proximity);

        // Initialize Sensor Manager
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        // Get Sensors
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);
        proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);

        // Check if sensors exist
        if (lightSensor == null) {
            System.out.println("Error: Light sensor not available on this device.");
            textLight.setText("Light sensor: Not supported");
        }
        if (proximitySensor == null) {
            System.out.println("Error: Proximity sensor not available.");
            textProximity.setText("Proximity sensor: Not supported");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Register listeners
        if (lightSensor != null) {
            sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_UI);
        }
        if (proximitySensor != null) {
            sensorManager.registerListener(this, proximitySensor, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Unregister to save battery
        sensorManager.unregisterListener(this);
        System.out.println("Listeners unregistered - saving energy.");
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        int sensorType = event.sensor.getType();

        if (sensorType == Sensor.TYPE_LIGHT) {
            float luxValue = event.values[0];
            updateLightUI(luxValue);
        } else if (sensorType == Sensor.TYPE_PROXIMITY) {
            float distance = event.values[0];
            updateProximityUI(distance);
        }
    }

    private void updateLightUI(float lux) {
        textLight.setText("Light level: " + lux + " lx");

        // Logic for data processing
        if (lux < 10) {
            mainLayout.setBackgroundColor(Color.parseColor("#2C3E50"));
            textLight.setTextColor(Color.WHITE);
            textLightDesc.setText("Status: Too dark – Turn on the light");
            textLightDesc.setTextColor(Color.LTGRAY);
        } else if (lux < 200) {
            mainLayout.setBackgroundColor(Color.parseColor("#ECF0F1"));
            textLight.setTextColor(Color.BLACK);
            textLightDesc.setText("Status: Comfortable lighting");
            textLightDesc.setTextColor(Color.GRAY);
        } else {
            mainLayout.setBackgroundColor(Color.WHITE);
            textLight.setTextColor(Color.BLACK);
            textLightDesc.setText("Status: Very bright – Protect your eyes");
            textLightDesc.setTextColor(Color.DKGRAY);
        }
    }

    private void updateProximityUI(float distance) {
        if (distance < proximitySensor.getMaximumRange()) {
            textProximity.setText("Proximity: NEAR (Object detected)");
            textProximity.setTextColor(Color.RED);
            System.out.println("Proximity alert: Object is close to the screen.");
        } else {
            textProximity.setText("Proximity: FAR");
            textProximity.setTextColor(Color.GREEN);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        System.out.println("Sensor accuracy changed for: " + sensor.getName() + " to " + accuracy);
    }
}