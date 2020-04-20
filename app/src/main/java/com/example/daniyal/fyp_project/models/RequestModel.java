package com.example.daniyal.fyp_project.models;

import com.google.firebase.database.IgnoreExtraProperties;

import java.util.Date;
import java.util.List;

@IgnoreExtraProperties
public class RequestModel {
    public String userName, userNumber, userEmail;
    public Double pickUpLat, pickUpLng, dropOffLat, dropOffLng;
    public List<FurnitureModel> furnitureModelList;
    public CargoTypeModel cargoTypeMode;
    public Long workersQty, floorsQty, totalFare, requestTime;

    public RequestModel() {
    }

    public RequestModel(String userName, String userNumber, String userEmail, Double pickUpLat, Double pickUpLng, Double dropOffLat, Double dropOffLng, List<FurnitureModel> furnitureModelList, CargoTypeModel cargoTypeMode, Long workersQty, Long floorsQty, Long totalFare) {
        this.userName = userName;
        this.userNumber = userNumber;
        this.userEmail = userEmail;
        this.pickUpLat = pickUpLat;
        this.pickUpLng = pickUpLng;
        this.dropOffLat = dropOffLat;
        this.dropOffLng = dropOffLng;
        this.furnitureModelList = furnitureModelList;
        this.cargoTypeMode = cargoTypeMode;
        this.workersQty = workersQty;
        this.floorsQty = floorsQty;
        this.totalFare = totalFare;
        this.requestTime = new Date().getTime();
    }
}
