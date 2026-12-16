package com.kripa.lifelinememory;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EmergencyContactsActivity extends AppCompatActivity {

    private EditText[] names = new EditText[5];
    private EditText[] phones = new EditText[5];
    private Button saveContactsButton;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency_contacts);

        names[0] = findViewById(R.id.contact1NameEditText);
        phones[0] = findViewById(R.id.contact1PhoneEditText);
        names[1] = findViewById(R.id.contact2NameEditText);
        phones[1] = findViewById(R.id.contact2PhoneEditText);
        names[2] = findViewById(R.id.contact3NameEditText);
        phones[2] = findViewById(R.id.contact3PhoneEditText);
        names[3] = findViewById(R.id.contact4NameEditText);
        phones[3] = findViewById(R.id.contact4PhoneEditText);
        names[4] = findViewById(R.id.contact5NameEditText);
        phones[4] = findViewById(R.id.contact5PhoneEditText);

        saveContactsButton = findViewById(R.id.saveContactsButton);
        preferences = getSharedPreferences("LifeLineContacts", MODE_PRIVATE);

        loadContacts();
        saveContactsButton.setOnClickListener(v -> saveContacts());
    }

    private void saveContacts() {
        SharedPreferences.Editor editor = preferences.edit();

        for (int i = 0; i < 5; i++) {
            editor.putString("contact" + (i + 1) + "Name",
                    names[i].getText().toString().trim());
            editor.putString("contact" + (i + 1) + "Phone",
                    phones[i].getText().toString().trim());
        }

        editor.apply();
        Toast.makeText(this, "All five contacts saved",
                Toast.LENGTH_SHORT).show();
    }

    private void loadContacts() {
        for (int i = 0; i < 5; i++) {
            names[i].setText(preferences.getString(
                    "contact" + (i + 1) + "Name", ""));
            phones[i].setText(preferences.getString(
                    "contact" + (i + 1) + "Phone", ""));
        }
    }
}
