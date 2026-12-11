package com.example.motocross;

// One class for everything you sell. "type" tells us what it is:
// "bike", "part" or "cleaning"
public class Item {
    public String id = "";
    public String type = "";
    public String name = "";
    public double price = 0.0;
    public String description = "";
    public String imageUrl = "";

    // Firebase needs an empty constructor
    public Item() {}

    public Item(String id, String type, String name, double price, String description, String imageUrl) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.price = price;
        this.description = description;
        this.imageUrl = imageUrl;
    }
}
