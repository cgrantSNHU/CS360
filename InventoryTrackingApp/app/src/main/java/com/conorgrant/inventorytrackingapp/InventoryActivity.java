// InventoryActivity.java
/* Main screen. Shows the item grid, adjusts or deletes items, and triggers low-inventory alerts. */
package com.conorgrant.inventorytrackingapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class InventoryActivity extends AppCompatActivity
        implements InventoryAdapter.ItemListener {

    private ProductsDatabase db;
    private InventoryAdapter adapter;
    private EditText adjustmentAmount;
    private Item selectedItem = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        db = new ProductsDatabase(this);
        adapter = new InventoryAdapter(this, this);

        GridView grid = findViewById(R.id.inventoryGrid);
        grid.setAdapter(adapter);

        adjustmentAmount = findViewById(R.id.adjustmentAmount);

        findViewById(R.id.buttonAddItem).setOnClickListener(v ->
                startActivity(new Intent(this, AddItemActivity.class)));
        findViewById(R.id.buttonIncrease).setOnClickListener(v -> adjust(1));
        findViewById(R.id.buttonDecrease).setOnClickListener(v -> adjust(-1));
        findViewById(R.id.buttonNotifications).setOnClickListener(v ->
                startActivity(new Intent(this, NotificationsActivity.class)));

        if (!SmsHelper.hasPermission(this)) {
            startActivity(new Intent(this, NotificationsActivity.class));
        }
    }

    // Runs every time this screen becomes visible, including coming back from AddItemActivity
    @Override
    protected void onResume() {
        super.onResume();
        refreshGrid();
    }

    private void refreshGrid() {
        adapter.setItems(db.getAllItems());
    }

    private void adjust(int direction) {
        if (selectedItem == null) {
            Toast.makeText(this, "Tap an item first", Toast.LENGTH_SHORT).show();
            return;
        }
        int amount;
        try {
            amount = Integer.parseInt(adjustmentAmount.getText().toString().trim());
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter a valid amount", Toast.LENGTH_SHORT).show();
            return;
        }

        long id = selectedItem.getId();
        Item before = db.getItem(id);

        db.adjustQuantity(id, direction * amount);
        refreshGrid();

        // Trigger: quantity actually dropped and is now at or below the threshold
        Item after = db.getItem(id);
        if (before != null && after != null
                && after.getQuantity() < before.getQuantity()
                && after.getQuantity() <= SmsHelper.getThreshold(this)) {
            SmsHelper.sendLowInventoryAlert(this, after);
        }
    }

    @Override
    public void onItemSelected(Item item) {
        selectedItem = item;
        adapter.setSelectedId(item.getId());
    }

    @Override
    public void onDelete(Item item) {
        db.deleteItem(item.getId());
        if (selectedItem != null && selectedItem.getId() == item.getId()) {
            selectedItem = null;
            adapter.setSelectedId(-1);
        }
        refreshGrid();
    }

}
