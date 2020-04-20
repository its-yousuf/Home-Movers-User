package com.example.daniyal.fyp_project.classes;

import com.example.daniyal.fyp_project.models.CargoTypeModel;
import com.example.daniyal.fyp_project.models.FurnitureModel;
import com.google.android.gms.maps.model.LatLng;

import java.util.List;

public class StaticClass {
    public static LatLng chosenPickUpLocation;
    public static LatLng chosenDropOffLocation;
    public static List<FurnitureModel> chosenItemsList;
    public static String chosenAddInfo;
    public static CargoTypeModel chosenVehicle;
    public static Integer chosenWorkersQty;
    public static Integer chosenFloorsQty;
    public static Double totalDistance;
    public static Integer totalFare;
}
