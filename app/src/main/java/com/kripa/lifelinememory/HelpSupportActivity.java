package com.kripa.lifelinememory;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class HelpSupportActivity extends AppCompatActivity {

    private static final String SUPPORT_NUMBER = "9561269336";

    private Button faqButton;
    private Button contactSupportButton;
    private Button reportProblemButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help_support);

        faqButton = findViewById(R.id.faqButton);
        contactSupportButton = findViewById(R.id.contactSupportButton);
        reportProblemButton = findViewById(R.id.reportProblemButton);

        faqButton.setOnClickListener(v -> showFaq());

        contactSupportButton.setOnClickListener(v ->
                openSms("Hello, I need help with Life Line Memory."));

        reportProblemButton.setOnClickListener(v ->
                openSms("Hello, I would like to report a problem with Life Line Memory.\n\nProblem details: "));
    }

    private void showFaq() {
        String[] questions = {
                "How do I send an SOS?",
                "How do I save emergency contacts?",
                "How does Voice SOS work?",
                "How does Accident Detection work?",
                "Where can I update my medical information?"
        };

        String[] answers = {
                "Use the SOS button on the dashboard. Make sure emergency contacts and the required phone permissions are configured.",
                "Open Emergency Contacts, enter the contact details, and save them. Add your priority contact first.",
                "Open Voice SOS and start listening. The feature is intended to recognise the configured wake phrase and emergency words. Keep microphone permissions enabled.",
                "Enable Accident Detection and grant the required permissions. Sensor-based detection can miss incidents or trigger accidentally, so do not rely on it as your only safety measure.",
                "Open Medical Information from the dashboard to view or update your saved medical details."
        };

        String[] titles = new String[questions.length];
        for (int i = 0; i < questions.length; i++) {
            titles[i] = questions[i];
        }

        new AlertDialog.Builder(this)
                .setTitle("Frequently Asked Questions")
                .setItems(titles, (dialog, which) ->
                        new AlertDialog.Builder(this)
                                .setTitle(questions[which])
                                .setMessage(answers[which])
                                .setPositiveButton("OK", null)
                                .show())
                .setNegativeButton("Close", null)
                .show();
    }

    private void openSms(String message) {
        Intent intent = new Intent(
                Intent.ACTION_SENDTO,
                Uri.parse("smsto:" + SUPPORT_NUMBER));

        intent.putExtra("sms_body", message);

        try {
            startActivity(intent);
        } catch (Exception e) {
            new AlertDialog.Builder(this)
                    .setTitle("Unable to open SMS")
                    .setMessage("Please open your messaging app and send your message to "
                            + SUPPORT_NUMBER + ".")
                    .setPositiveButton("OK", null)
                    .show();
        }
    }
}
