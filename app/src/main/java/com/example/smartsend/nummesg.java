package com.example.smartsend;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.telephony.SmsManager;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class nummesg extends AppCompatActivity {
    private static final int PERMISSION_REQUEST_CODE = 1;
    private static final String TAG = "nummesg";

    EditText phone, mes;
    Button button, audioSendButton;
    ImageButton contactPickerButton;
    ArrayList<String> selectedContacts;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nummesg);

        phone = findViewById(R.id.phonenum);
        mes = findViewById(R.id.message);
        button = findViewById(R.id.numsendbutt);
        contactPickerButton = findViewById(R.id.contactPickerButton);
        audioSendButton = findViewById(R.id.audioSendButton); // New Button
        selectedContacts = new ArrayList<>();

        if (!hasSmsPermission()) {
            requestSmsPermission();
        }

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String message = mes.getText().toString().trim();

                if (selectedContacts.isEmpty() || message.isEmpty()) {
                    Toast.makeText(getApplicationContext(), "Some fields are empty", Toast.LENGTH_LONG).show();
                } else {
                    try {
                        SmsManager smsManager = SmsManager.getDefault();
                        for (String number : selectedContacts) {
                            smsManager.sendTextMessage(number, null, message, null, null);
                        }
                        Toast.makeText(getApplicationContext(), "Messages Sent", Toast.LENGTH_LONG).show();
                    } catch (Exception e) {
                        Toast.makeText(getApplicationContext(), "Failed to send message", Toast.LENGTH_LONG).show();
                        Log.e(TAG, "Failed to send message", e);
                    }
                }
            }
        });

        audioSendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Open file picker to select audio
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.setType("audio/*");
                audioPickerLauncher.launch(intent);
            }
        });

        contactPickerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI);
                intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                pickContactLauncher.launch(intent);
            }
        });

        View rootView = findViewById(R.id.main);
        if (rootView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        } else {
            Log.e(TAG, "Root view not found");
        }
    }

    private boolean hasSmsPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestSmsPermission() {
        ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.SEND_SMS}, PERMISSION_REQUEST_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "SMS permission granted", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "SMS permission denied", Toast.LENGTH_LONG).show();
            }
        }
    }

    private final ActivityResultLauncher<Intent> pickContactLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    Intent data = result.getData();
                    if (data != null) {
                        if (data.getClipData() != null) {
                            // Multiple contacts selected
                            int count = data.getClipData().getItemCount();
                            for (int i = 0; i < count; i++) {
                                Uri contactUri = data.getClipData().getItemAt(i).getUri();
                                addContact(contactUri);
                            }
                        } else if (data.getData() != null) {
                            // Single contact selected
                            Uri contactUri = data.getData();
                            addContact(contactUri);
                        }
                    }
                }
            }
    );

    private final ActivityResultLauncher<Intent> audioPickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    Intent data = result.getData();
                    if (data != null && data.getData() != null) {
                        Uri audioUri = data.getData();
                        sendAudioFile(audioUri);
                    }
                }
            }
    );

    private void addContact(Uri contactUri) {
        Cursor cursor = getContentResolver().query(contactUri, null, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            int phoneIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
            String phoneNumber = cursor.getString(phoneIndex);
            selectedContacts.add(phoneNumber);
            cursor.close();
            updatePhoneNumberField();
        }
    }

    private void sendAudioFile(Uri audioUri) {
        // Logic to send audio file to the selected contacts
        for (String number : selectedContacts) {
            Intent sendIntent = new Intent(Intent.ACTION_SEND);
            sendIntent.setType("audio/*");
            sendIntent.putExtra(Intent.EXTRA_STREAM, audioUri);
            sendIntent.putExtra("address", number);
            startActivity(sendIntent);
        }
    }

    private void updatePhoneNumberField() {
        StringBuilder sb = new StringBuilder();
        for (String contact : selectedContacts) {
            sb.append(contact).append("; ");
        }
        phone.setText(sb.toString());
    }
}
