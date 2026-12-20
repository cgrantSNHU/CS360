// AddItemActivity.java
/* Form for adding a new item to the database. */
package com.conorgrant.inventorytrackingapp;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddItemActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_item);

        ProductsDatabase db = new ProductsDatabase(this);
        EditText nameInput = findViewById(R.id.itemNameInput);
        EditText descInput = findViewById(R.id.itemDescriptionInput);
        EditText qtyInput = findViewById(R.id.itemQuantityInput);

        findViewById(R.id.buttonSaveItem).setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            String desc = descInput.getText().toString().trim();
            String qtyText = qtyInput.getText().toString().trim();

            if (name.isEmpty() || qtyText.isEmpty()) {
                Toast.makeText(this, "Name and quantity are required", Toast.LENGTH_SHORT).show();
                return;
            }

            int qty;
            try {
                qty = Integer.parseInt(qtyText);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Quantity is too large", Toast.LENGTH_SHORT).show();
                return;
            }

            db.addItem(name, desc, qty);
            finish(); // closes this screen and returns to the inventory grid
        });

        findViewById(R.id.buttonCancel).setOnClickListener(v -> finish());
    }
}
