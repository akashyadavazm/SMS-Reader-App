package com.example.smsreaderapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int SMS_PERMISSION_CODE = 100;

    private SmsAdapter adapter;
    private List<SmsModel> displayList;
    private List<SmsModel> masterList;

    // UI Variables
    private DrawerLayout drawerLayout;
    private TextView textCategoryTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        getWindow().setStatusBarColor(android.graphics.Color.parseColor("#0B1220"));

        // 2. Keep this as 'false' so the system icons (battery, time) stay white
        androidx.core.view.WindowInsetsControllerCompat windowInsetsController =
                androidx.core.view.WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());

        if (windowInsetsController != null) {
            windowInsetsController.setAppearanceLightStatusBars(false);
        }

        // Initialize Lists and Adapter
        displayList = new ArrayList<>();
        masterList = new ArrayList<>();
        RecyclerView recyclerView = findViewById(R.id.recyclerViewSms);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SmsAdapter(displayList);
        recyclerView.setAdapter(adapter);

        // Initialize Drawer UI Components
        drawerLayout = findViewById(R.id.drawerLayout);
        NavigationView navigationView = findViewById(R.id.navigationView);
        textCategoryTitle = findViewById(R.id.textCategoryTitle);
        ImageView menuIcon = findViewById(R.id.menuIcon);

        // Open drawer when hamburger icon is clicked
        menuIcon.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        // Handle clicks on the drawer menu items
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_all) {
                textCategoryTitle.setText("All Messages");
                filterList("ALL");
            } else if (id == R.id.nav_personal) {
                textCategoryTitle.setText("Personal");
                filterList("PERSONAL");
            } else if (id == R.id.nav_bank) {
                textCategoryTitle.setText("Bank");
                filterList("BANK");
            } else if (id == R.id.nav_otp) {
                textCategoryTitle.setText("OTP");
                filterList("OTP");
            } else if (id == R.id.nav_promo) {
                textCategoryTitle.setText("Promotions");
                filterList("PROMO");
            }

            // Close the drawer automatically after making a selection
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });

        // Set the default selection state in the drawer so "All Messages" is highlighted on load
        navigationView.setCheckedItem(R.id.nav_all);

        checkSmsPermission();
    }

    // --- NEW FILTER ENGINE ---
    private void filterList(String categoryFilter) {
        displayList.clear(); // Wipe the current screen

        if (categoryFilter.equals("ALL")) {
            displayList.addAll(masterList); // Put everything back
        } else {
            // Loop through the master list and only grab matching categories
            for (SmsModel sms : masterList) {
                if (sms.getCategory().equals(categoryFilter)) {
                    displayList.add(sms);
                }
            }
        }

        // Tell the UI to refresh immediately
        adapter.notifyDataSetChanged();
    }

    // --- UPGRADED SMART CATEGORIZATION ENGINE ---
    private String categorizeMessage(String sender, String body) {
        if (sender == null) return "OTHER";

        String cleanSender = sender.replaceAll("\\s", "");
        // Convert body to lowercase so we don't have to worry about capitalization
        String lowerBody = body != null ? body.toLowerCase() : "";

        // 1. Check if it's a standard phone number
        if (cleanSender.matches("^\\+?[0-9]{7,15}$")) {
            return "PERSONAL";
        }

        // 2. If it's an automated Sender ID, scan the message body for keywords
        else {
            if (lowerBody.contains("otp") || lowerBody.contains("verification") || lowerBody.contains("code is")) {
                return "OTP";
            }
            else if (lowerBody.contains("debited") || lowerBody.contains("credited") || lowerBody.contains("a/c") || lowerBody.contains("account")) {
                return "BANK";
            }
            else if (lowerBody.contains("offer") || lowerBody.contains("discount") || lowerBody.contains("flat") || lowerBody.contains("cashback")) {
                return "PROMO";
            }
            // Fallback for alerts, deliveries, etc.
            return "OTHER";
        }
    }

    private void checkSmsPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED) {
            readSms();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_SMS}, SMS_PERMISSION_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                readSms();
            } else {
                Toast.makeText(this, "Permission Denied.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void readSms() {
        Uri inboxUri = Uri.parse("content://sms/inbox");
        Cursor cursor = getContentResolver().query(inboxUri, null, null, null, null);

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                int numberColumn = cursor.getColumnIndex("address");
                int bodyColumn = cursor.getColumnIndex("body");

                // Clear both lists to prevent duplicates on refresh
                masterList.clear();
                displayList.clear();

                do {
                    String senderNumber = cursor.getString(numberColumn);
                    String messageBody = cursor.getString(bodyColumn);

                    // Categorize the sender as soon as we fetch it
                    String assignedCategory = categorizeMessage(senderNumber, messageBody);

                    SmsModel newSms = new SmsModel(senderNumber, messageBody, assignedCategory);

                    // Add to both lists initially so the "All" view is fully populated on load
                    masterList.add(newSms);
                    displayList.add(newSms);

                } while (cursor.moveToNext());

                adapter.notifyDataSetChanged();
            } else {
                Toast.makeText(this, "Inbox is empty!", Toast.LENGTH_SHORT).show();
            }
            cursor.close();
        }
    }
}