// Item.java
/* One row of the products table as an immutable Java object. */

package com.conorgrant.inventorytrackingapp;

public class Item {
    private final long id;
    private final String name;
    private final String description;
    private final int quantity;

    public Item(long id, String name, String description, int quantity) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.quantity = quantity;
    }

    public long getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public String getDescription() {
        return description;
    }
    public int getQuantity() {
        return quantity;
    }
}
