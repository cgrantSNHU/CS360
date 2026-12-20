// InventoryAdapter.java
/* Fills the inventory grid with Item cells and reports taps and deletes to the activity. */
package com.conorgrant.inventorytrackingapp;

import android.widget.BaseAdapter;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import java.util.List;
import java.util.ArrayList;


public class InventoryAdapter extends BaseAdapter {

    public interface ItemListener {
        void onItemSelected(Item item);
        void onDelete(Item item);
    }

    private final Context context;
    private final ItemListener listener;
    private List<Item> items = new ArrayList<>();
    private long selectedId = -1;

    public InventoryAdapter(Context context, ItemListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setItems(List<Item> newItems) {
        items = newItems;
        notifyDataSetChanged();
    }

    public void setSelectedId(long id) {
        selectedId = id;
        notifyDataSetChanged();
    }

    @Override public int getCount() { return items.size(); }
    @Override public Object getItem(int position) { return items.get(position); }
    @Override public long getItemId(int position) { return items.get(position).getId(); }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.inventory_item, parent, false);
        }

        Item item = items.get(position);

        TextView name = convertView.findViewById(R.id.itemName);
        TextView description = convertView.findViewById(R.id.itemDescription);
        TextView quantity = convertView.findViewById(R.id.itemQuantity);
        Button delete = convertView.findViewById(R.id.buttonDeleteItem);

        name.setText(item.getName());
        description.setText(item.getDescription());
        quantity.setText("Quantity: " + item.getQuantity());

        // Highlight the selected cell; restore the border for the others
        if (item.getId() == selectedId) {
            convertView.setBackgroundColor(0xFFBBDEFB);
        } else {
            convertView.setBackgroundResource(R.drawable.inventory_item_border);
        }

        convertView.setOnClickListener(v -> listener.onItemSelected(item));
        delete.setOnClickListener(v -> listener.onDelete(item));

        return convertView;
    }
}
