package com.example.smsreaderapp; // Verify this matches your package name!

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int SMS_PERMISSION_CODE = 100;

    // UI and Data variables
    private RecyclerView recyclerView;
    private SmsAdapter adapter;
    private List<SmsModel> smsList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize the RecyclerView
        recyclerView = findViewById(R.id.recyclerViewSms);
        recyclerView.setLayoutManager(new LinearLayoutManager(this)); // Tells it to scroll vertically

        // Initialize the empty list and attach the adapter
        smsList = new ArrayList<>();
        adapter = new SmsAdapter(smsList);
        recyclerView.setAdapter(adapter);

        checkSmsPermission();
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

                // Clear any old data before loading new data
                smsList.clear();

                do {
                    String senderNumber = cursor.getString(numberColumn);
                    String messageBody = cursor.getString(bodyColumn);

                    // Add the message to our data list
                    smsList.add(new SmsModel(senderNumber, messageBody));

                } while (cursor.moveToNext());

                // Notify the adapter that the data has changed so it can redraw the screen
                adapter.notifyDataSetChanged();

            } else {
                Toast.makeText(this, "Inbox is empty!", Toast.LENGTH_SHORT).show();
            }
            cursor.close();
        }
    }
}