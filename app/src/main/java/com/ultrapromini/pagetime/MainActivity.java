package com.ultrapromini.pagetime;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextPages, editTextSpeed;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textPageTimeResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextPages = findViewById(R.id.editTextPages);
        editTextSpeed = findViewById(R.id.editTextSpeed);
        btnCalculate = findViewById(R.id.btnCalculatePageTime);
        btnCopy = findViewById(R.id.btnCopyPageTime);
        btnShare = findViewById(R.id.btnSharePageTime);
        btnReset = findViewById(R.id.btnResetPageTime);
        resultCard = findViewById(R.id.resultCardPageTime);
        textPageTimeResult = findViewById(R.id.textPageTimeResult);

        resultCard.setVisibility(View.VISIBLE);
        textPageTimeResult.setText("Reading time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculatePageTime();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculatePageTime() {
        String pagesStr = editTextPages.getText().toString().trim();
        String speedStr = editTextSpeed.getText().toString().trim();

        if (pagesStr.isEmpty() || speedStr.isEmpty()) {
            Toast.makeText(this, "Enter pages and speed.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double pages = Double.parseDouble(pagesStr);
            double speed = Double.parseDouble(speedStr);

            if (pages <= 0 || speed <= 0) {
                resultText = "Pages and speed must be positive.";
            } else {
                double hours = pages / speed;
                int hourPart = (int) hours;
                int minPart = (int) Math.round((hours - hourPart) * 60);

                resultText = String.format(
                        "Reading time: %d hour%s %d min%s\nPages: %.0f\nSpeed: %.2f pages/hour",
                        hourPart, hourPart == 1 ? "" : "s", minPart, minPart == 1 ? "" : "s", pages, speed
                );
            }
            textPageTimeResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("PageTime Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextPages.setText("");
        editTextSpeed.setText("");
        resultText = "";
        textPageTimeResult.setText("Reading time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}