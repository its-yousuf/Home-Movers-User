package com.example.daniyal.fyp_project.models;

import com.google.firebase.firestore.DocumentId;

public class ItemModel {

    @DocumentId
    private String itemDocID;
    private String itemName, itemImage;

    public ItemModel() {
    }

    public ItemModel(String itemName, String itemImage) {
        this.itemName = itemName;
        this.itemImage = itemImage;
    }

    public String getItemDocID() {
        return itemDocID;
    }

    public String getItemName() {
        return itemName;
    }

    public String getItemImage() {
        return itemImage;
    }
}
