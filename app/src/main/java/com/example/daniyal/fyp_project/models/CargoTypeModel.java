package com.example.daniyal.fyp_project.models;

import com.google.firebase.firestore.DocumentId;

public class CargoTypeModel {
    @DocumentId
    private String cargoTypeID;
    private String cargoName, cargoIcon, cargoImage;
    private long cargoBasicFare, cargoKMFare, cargoMaxWeight, cargoFloorFare, cargoWorkerFare;

    public CargoTypeModel() {
    }

    public CargoTypeModel(String cargoName, String cargoIcon, String cargoImage, long cargoBasicFare, long cargoKMFare, long cargoMaxWeight, long cargoFloorFare, long cargoWorkerFare) {
        this.cargoName = cargoName;
        this.cargoIcon = cargoIcon;
        this.cargoImage = cargoImage;
        this.cargoBasicFare = cargoBasicFare;
        this.cargoKMFare = cargoKMFare;
        this.cargoMaxWeight = cargoMaxWeight;
        this.cargoFloorFare = cargoFloorFare;
        this.cargoWorkerFare = cargoWorkerFare;
    }

    public String getCargoTypeID() {
        return cargoTypeID;
    }

    public String getCargoName() {
        return cargoName;
    }

    public String getCargoIcon() {
        return cargoIcon;
    }

    public String getCargoImage() {
        return cargoImage;
    }

    public long getCargoBasicFare() {
        return cargoBasicFare;
    }

    public long getCargoKMFare() {
        return cargoKMFare;
    }

    public long getCargoMaxWeight() {
        return cargoMaxWeight;
    }

    public long getCargoFloorFare() {
        return cargoFloorFare;
    }

    public long getCargoWorkerFare() {
        return cargoWorkerFare;
    }
}
