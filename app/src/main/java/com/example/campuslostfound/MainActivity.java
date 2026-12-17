package com.example.campuslostfound;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;

import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    Button settingsButton;
    Button reportLostButton, reportFoundButton, myListingsButton, logoutButton;
    EditText searchItems;
    TextView listingsMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        ThemeManager.applySavedTheme(this);
        SplashScreen.installSplashScreen(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        settingsButton = findViewById(R.id.settingsButton);
        reportLostButton = findViewById(R.id.reportLostButton);
        reportFoundButton = findViewById(R.id.reportFoundButton);
        myListingsButton = findViewById(R.id.myListingsButton);
        logoutButton = findViewById(R.id.logoutButton);
        searchItems = findViewById(R.id.searchItems);
        listingsMessage = findViewById(R.id.listingsMessage);

        reportLostButton.setOnClickListener(v ->
                openReportForm("Lost Item"));

        reportFoundButton.setOnClickListener(v ->
                openReportForm("Found Item"));

        myListingsButton.setOnClickListener(v ->
                Toast.makeText(this,
                        "My Listings screen coming soon!",
                        Toast.LENGTH_SHORT).show());

        settingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    SettingsActivity.class
            );
            startActivity(intent);
        });

        logoutButton.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();

            Intent intent = new Intent(
                    MainActivity.this,
                    LoginActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });
    }

    private void openReportForm(String reportType) {

        Intent intent = new Intent(
                MainActivity.this,
                ReportItemActivity.class
        );

        intent.putExtra("REPORT_TYPE", reportType);
        startActivity(intent);
    }
}
