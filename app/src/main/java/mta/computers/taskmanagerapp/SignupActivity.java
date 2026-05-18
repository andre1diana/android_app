package mta.computers.taskmanagerapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.parse.ParseException;
import com.parse.ParseUser;
import com.parse.SignUpCallback;

public class SignupActivity extends AppCompatActivity {

    private EditText userNameEdt, emailEdt, passwordEdt;
    private Button signupBtn;
    private TextView loginTV;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        userNameEdt = findViewById(R.id.idEdtUserName);
        emailEdt = findViewById(R.id.idEdtEmail);
        passwordEdt = findViewById(R.id.idEdtPassword);
        signupBtn = findViewById(R.id.idBtnSignup);
        loginTV = findViewById(R.id.idTVLogin);

        loginTV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        signupBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String userName = userNameEdt.getText().toString();
                String email = emailEdt.getText().toString();
                String password = passwordEdt.getText().toString();

                if (TextUtils.isEmpty(userName) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                    Toast.makeText(SignupActivity.this, getString(R.string.error_fill_all), Toast.LENGTH_SHORT).show();
                } else {
                    signupUser(userName, email, password);
                }
            }
        });
    }

    private void signupUser(String userName, String email, String password) {
        ParseUser user = new ParseUser();
        user.setUsername(userName);
        user.setEmail(email);
        user.setPassword(password);

        user.signUpInBackground(new SignUpCallback() {
            @Override
            public void done(ParseException e) {
                if (e == null) {
                    Toast.makeText(SignupActivity.this, getString(R.string.signup_success), Toast.LENGTH_SHORT).show();
                    // finish() will take the user back to the calling activity (MainActivity/Login)
                    finish();
                } else {
                    Toast.makeText(SignupActivity.this, getString(R.string.signup_error) + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}