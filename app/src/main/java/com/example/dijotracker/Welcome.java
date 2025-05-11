package com.example.dijotracker;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.WindowInsetsCompat;

public class Welcome extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView textView = findViewById(R.id.textView);


        String text = textView.getText().toString();
        textView.setText("");

        ValueAnimator animator = ValueAnimator.ofInt(0, text.length());
        animator.setDuration(3000);
        animator.setInterpolator(input -> input);

        animator.addUpdateListener(animation -> {
            int currentIndex = (int) animation.getAnimatedValue();
            textView.setText(text.substring(0, currentIndex));
        });

        animator.start();

        new Handler().postDelayed(() -> {
            Intent i = new Intent(Welcome.this, LogInPage.class);
            startActivity(i);
            finish();
        }, 5000);
    }
}
