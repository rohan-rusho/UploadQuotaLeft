package com.afmental.afmental;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private EditText editTextUsedGB, editTextLimitGB;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textUploadQuotaLeftResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextUsedGB = findViewById(R.id.editTextUsedGB);
        editTextLimitGB = findViewById(R.id.editTextLimitGB);
        btnCalculate = findViewById(R.id.btnCalculateUploadQuotaLeft);
        btnCopy = findViewById(R.id.btnCopyUploadQuotaLeft);
        btnShare = findViewById(R.id.btnShareUploadQuotaLeft);
        btnReset = findViewById(R.id.btnResetUploadQuotaLeft);
        resultCard = findViewById(R.id.resultCardUploadQuotaLeft);
        textUploadQuotaLeftResult = findViewById(R.id.textUploadQuotaLeftResult);

        resultCard.setVisibility(View.VISIBLE);
        textUploadQuotaLeftResult.setText("Remaining quota will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateUploadQuotaLeft();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateUploadQuotaLeft() {
        String usedStr = editTextUsedGB.getText().toString().trim();
        String limitStr = editTextLimitGB.getText().toString().trim();

        if (usedStr.isEmpty() || limitStr.isEmpty()) {
            Toast.makeText(this, "Enter both used and quota limit.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double used = Double.parseDouble(usedStr);
            double limit = Double.parseDouble(limitStr);

            if (used < 0 || limit < 0) {
                resultText = "Used and limit must be ≥ 0.";
                btnCopy.setVisibility(View.GONE);
                btnShare.setVisibility(View.GONE);
            } else {
                double left = limit - used;
                if (left < 0) left = 0;
                resultText = "Remaining Quota: " + String.format("%.2f", left) + " GB";
                btnCopy.setVisibility(View.VISIBLE);
                btnShare.setVisibility(View.VISIBLE);
            }

            textUploadQuotaLeftResult.setText(resultText);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input! Use numbers only.", Toast.LENGTH_SHORT).show();
            textUploadQuotaLeftResult.setText("Remaining quota will appear here.");
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("UploadQuotaLeft Result", resultText);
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
        editTextUsedGB.setText("");
        editTextLimitGB.setText("");
        resultText = "";
        textUploadQuotaLeftResult.setText("Remaining quota will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}