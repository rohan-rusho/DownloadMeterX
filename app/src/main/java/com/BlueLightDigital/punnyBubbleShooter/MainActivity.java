package com.BlueLightDigital.punnyBubbleShooter;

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
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextFile, editTextSpeed;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextFile = findViewById(R.id.editTextFile);
        editTextSpeed = findViewById(R.id.editTextSpeed);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Download time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateDownloadTime();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateDownloadTime() {
        String fileStr = editTextFile.getText().toString().trim();
        String speedStr = editTextSpeed.getText().toString().trim();

        if (fileStr.isEmpty() || speedStr.isEmpty()) {
            Toast.makeText(this, "Enter both file size and speed.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            double fileSizeMB = Double.parseDouble(fileStr);
            double speedMbps = Double.parseDouble(speedStr);

            if (fileSizeMB <= 0 || speedMbps <= 0) {
                Toast.makeText(this, "Please enter positive values greater than zero.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Convert speed from Mbps to MBps (1 MB = 8 Mb)
            double speedMBps = speedMbps / 8.0;
            double timeSeconds = fileSizeMB / speedMBps;

            int minutes = (int) (timeSeconds / 60);
            int seconds = (int) (timeSeconds % 60);

            String timeStr;
            if (minutes > 0) {
                timeStr = minutes + " min " + seconds + " sec";
            } else {
                timeStr = seconds + " sec";
            }

            resultText = "Download time: " + timeStr;
            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("DownloadMeterX Result", resultText);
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
        editTextFile.setText("");
        editTextSpeed.setText("");
        resultText = "";
        textResult.setText("Download time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}