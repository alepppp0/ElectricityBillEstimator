package com.example.electricitybillestimator;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("About Application");
            getSupportActionBar().setBackgroundDrawable(new ColorDrawable(Color.parseColor("#0D47A1")));
        }

        TextView tvGithubUrl = findViewById(R.id.tvGithubUrl);
        Button btnBackAbout = findViewById(R.id.btnBackAbout);

        tvGithubUrl.setPaintFlags(tvGithubUrl.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        tvGithubUrl.setOnClickListener(v -> {
            String url = tvGithubUrl.getText().toString();
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(browserIntent);
        });

        btnBackAbout.setOnClickListener(v -> finish());
    }
}