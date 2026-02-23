package com.example.electricitybill;

import android.Manifest;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private static final int SMS_PERMISSION_CODE = 101;

    EditText etUnits, etMobile;
    Button btnCalculate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etUnits = findViewById(R.id.etUnits);
        etMobile = findViewById(R.id.etMobile);
        btnCalculate = findViewById(R.id.btnCalculate);

        requestSmsPermission();

        btnCalculate.setOnClickListener(v -> calculateAndSendBill());
    }

    private void requestSmsPermission() {
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS},
                    SMS_PERMISSION_CODE);
        }
    }

    private void calculateAndSendBill() {

        String unitsStr = etUnits.getText().toString().trim();
        String mobile = etMobile.getText().toString().trim();

        if (unitsStr.isEmpty() || mobile.isEmpty()) {
            Toast.makeText(this,
                    "Please enter Units and Mobile Number",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        double units = Double.parseDouble(unitsStr);
        double billAmount;

        // Electricity Bill Calculation
        if (units <= 100) {
            billAmount = units * 1.5;
        } else if (units <= 200) {
            billAmount = (100 * 1.5) + ((units - 100) * 2);
        } else {
            billAmount = (100 * 1.5) + (100 * 2) + ((units - 200) * 3);
        }

        String message = "Your Electricity Bill Amount is ₹" + billAmount;

        // Show Alert Dialog
        new AlertDialog.Builder(this)
                .setTitle("Electricity Bill")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();

        // Send SMS
        try {
            SmsManager.getDefault()
                    .sendTextMessage(mobile, null, message,
                            null, null);

            Toast.makeText(this,
                    "SMS Sent Successfully",
                    Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            Toast.makeText(this,
                    "SMS Failed to Send",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults);

        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                Toast.makeText(this,
                        "SMS Permission Granted",
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this,
                        "SMS Permission Denied",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }
}
