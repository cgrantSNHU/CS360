// MainActivity.java
/* Login screen. Creates accounts, checks logins, and opens the inventory. */

package com.conorgrant.inventorytrackingapp;

import android.os.Bundle;
import android.content.Intent;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        AccountsDatabase accountsDb = new AccountsDatabase(this);
        EditText userField = findViewById(R.id.usernameText);
        EditText passField = findViewById(R.id.passwordTextPassword);

        findViewById(R.id.buttonLogIn).setOnClickListener(v -> {
            String user = userField.getText().toString().trim();
            String pass = passField.getText().toString();

            if (accountsDb.checkLogin(user, pass)) {
                startActivity(new Intent(this, InventoryActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.buttonCreateAccount).setOnClickListener(v -> {
            String user = userField.getText().toString().trim();
            String pass = passField.getText().toString();

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Enter a username and password", Toast.LENGTH_SHORT).show();
            } else if (accountsDb.addUser(user, pass)) {
                Toast.makeText(this, "Account created. You can log in now.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "That username is already taken", Toast.LENGTH_SHORT).show();
            }
        });
    }
}