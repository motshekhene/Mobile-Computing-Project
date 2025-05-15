package com.example.dijotracker;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.dijotracker.CustomerPage;
import com.example.dijotracker.SignUp;

public class LogInPage extends AppCompatActivity {

    private EditText edtEmail, edtPassword;
    private Button btnContinue1;
    private TextView txtSignUp1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log_in_page);

        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnContinue1 = findViewById(R.id.btnContinue1);
        txtSignUp1 = findViewById(R.id.txtSignUp1);


        btnContinue1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String sEmail = edtEmail.getText().toString().trim();
                String sPassword = edtPassword.getText().toString().trim();


                if (isValidEmail(sEmail) && !sPassword.isEmpty()) {

                    Intent i = new Intent(LogInPage.this, CustomerPage.class);
                    startActivity(i);
                } else {

                    Toast.makeText(LogInPage.this, "Please enter a valid email and password", Toast.LENGTH_SHORT).show();
                }
            }
        });

        txtSignUp1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(LogInPage.this, SignUp.class);
                startActivity(i);
            }
        });
    }


    private boolean isValidEmail(String sEmail) {
        if (sEmail.isEmpty()) {
            edtEmail.setError("Email field cannot be empty");
            return false;
        }


        if (!Patterns.EMAIL_ADDRESS.matcher(sEmail).matches()) {
            edtEmail.setError("Invalid email format");
            return false;
        }


        String sDomain = sEmail.substring(sEmail.lastIndexOf('@') + 1);
        if (!isValidDomain(sDomain)) {
            edtEmail.setError("Invalid email domain");
            return false;
        }

        return true;
    }


    private boolean isValidDomain(String sDomain) {
        String[] arrDomains = {"gmail.com", "yahoo.com", "outlook.com"};
        for (String sD : arrDomains) {
            if (sDomain.equalsIgnoreCase(sD)) {
                return true;
            }
        }
        return false;
    }
}
