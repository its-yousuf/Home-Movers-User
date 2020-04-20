package com.example.daniyal.fyp_project.activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Activity;
import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;

import com.bumptech.glide.Glide;
import com.example.daniyal.fyp_project.R;
import com.example.daniyal.fyp_project.adapters.FurnitureRVAdapter;
import com.example.daniyal.fyp_project.classes.StaticClass;
import com.example.daniyal.fyp_project.classes.UtilityClass;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static com.example.daniyal.fyp_project.classes.StaticClass.*;

public class SummaryActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String TAG = "SummaryActivity";
    private static final Integer DASHBOARD_ACTIVITY = 1;
    private static final Integer SELECT_ITEM_ACTIVITY = 2;
    private Activity activity;
    private UtilityClass utilityClass;
    private AlertDialog progressDialog;
    // UI controls
    private AppCompatTextView pickUpTV, dropOffTV, vehicleNameTV, workersQtyTV, floorsQtyTV, toolbarTV, totalFareTV;
    private AppCompatImageView vehicleIconIV;
    private RecyclerView furnitureRV;
    private FloatingActionButton editLocationFAB, editItemsFAB, editVehicleFAB;
    private Toolbar toolbar;
    private AppCompatButton bookRideBN;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary);

        bindControls();
        bindListeners();
        setUpToolbar();
        setUpProgressBar();
        showData();
    }

    private void bindControls() {
        activity = SummaryActivity.this;
        utilityClass = new UtilityClass(activity);
        //UI controls
        pickUpTV = findViewById(R.id.pickUpTV);
        dropOffTV = findViewById(R.id.dropOffTV);
        vehicleNameTV = findViewById(R.id.vehicleNameTV);
        workersQtyTV = findViewById(R.id.workersQtyTV);
        floorsQtyTV = findViewById(R.id.floorQtyTV);
        totalFareTV = findViewById(R.id.totalFareTV);
        vehicleIconIV = findViewById(R.id.vehicleIconIV);
        furnitureRV = findViewById(R.id.furnitureRV);
        editVehicleFAB = findViewById(R.id.editVehicleFAB);
        editLocationFAB = findViewById(R.id.editLocationFAB);
        editItemsFAB = findViewById(R.id.editItemsFAB);
        toolbar = findViewById(R.id.toolbar);
        toolbarTV = findViewById(R.id.toolbarTitleTV);
        bookRideBN = findViewById(R.id.bookRideBN);
    }

    private void bindListeners() {
        editItemsFAB.setOnClickListener(this);
        editLocationFAB.setOnClickListener(this);
        editVehicleFAB.setOnClickListener(this);
        bookRideBN.setOnClickListener(this);
    }

    private void setUpToolbar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbarTV.setText("Summary");
    }

    private void setUpProgressBar() {
        progressDialog =  utilityClass.initializeProgressBar();
    }

    private void showData() {
        progressDialog.show();
        setPickUpAndDropOffLocation();
        setUpFurnitureRV();
        vehicleNameTV.setText(chosenVehicle.getCargoName());
        Glide.with(activity).load(chosenVehicle.getCargoIcon()).placeholder(R.drawable.placeholder).into(vehicleIconIV);
        workersQtyTV.setText("No. of Workers: " + chosenWorkersQty);
        floorsQtyTV.setText("No. of Floors: " + chosenFloorsQty);
        totalFareTV.setText(totalFare + " Rs.");
        progressDialog.dismiss();
    }

    private void setPickUpAndDropOffLocation() {
        pickUpTV.setText(getAddress(chosenPickUpLocation));
        dropOffTV.setText(getAddress(chosenDropOffLocation));
    }

    private void setUpFurnitureRV() {
        FurnitureRVAdapter adapter = new FurnitureRVAdapter(activity, chosenItemsList, TAG);
        furnitureRV.setHasFixedSize(true);
        furnitureRV.setLayoutManager(new LinearLayoutManager(this));
        furnitureRV.setAdapter(adapter);
    }

    private String getAddress(LatLng latLng) {
        try {
            Geocoder geocoder = new Geocoder(activity);
            List<Address> list = new ArrayList<>();
            list = geocoder.getFromLocation(latLng.latitude, latLng.longitude,1);
            if (list.size() > 0) {
                Address address = list.get(0);
                return address.getAddressLine(0);
            } else {
                return "";
            }
        } catch (IOException e) {
            Log.e(TAG, "getAddress: IOException: " + e.getMessage());
            return "";
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onClick(View v) {
        if (v == editVehicleFAB)  {
            onBackPressed();
        } else if (v == editItemsFAB) {
            Intent intent = new Intent(activity, SelectItemActivity.class);
            intent.putExtra("activityName", TAG);
            startActivityForResult(intent, SELECT_ITEM_ACTIVITY);
        }  else if (v == editLocationFAB) {
            Intent intent = new Intent(activity, DashboardActivity.class);
            intent.putExtra("activityName", TAG);
            startActivityForResult(intent, DASHBOARD_ACTIVITY);
        } else if (v == bookRideBN) {
            startActivity(new Intent(activity, RequestActivity.class));
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK){
            if (requestCode == SELECT_ITEM_ACTIVITY) {
                setUpFurnitureRV();
            } else if (requestCode == DASHBOARD_ACTIVITY) {
                setPickUpAndDropOffLocation();
                updateTotalValue();
            }
        }
    }

    private void updateTotalValue() {
        Double updatedTotalFare;
        if (StaticClass.totalDistance < 1) {
            updatedTotalFare = Double.valueOf(chosenVehicle.getCargoBasicFare() +
                        (chosenVehicle.getCargoFloorFare() * chosenFloorsQty) +
                        (chosenVehicle.getCargoWorkerFare() * chosenWorkersQty));
        } else {
            updatedTotalFare = Double.valueOf(chosenVehicle.getCargoBasicFare() +
                        (chosenVehicle.getCargoFloorFare() * chosenFloorsQty) +
                        (chosenVehicle.getCargoWorkerFare() * chosenWorkersQty) +
                        (chosenVehicle.getCargoKMFare() * totalDistance));
        }
        totalFare = updatedTotalFare.intValue();
        totalFareTV.setText(updatedTotalFare.intValue() + " Rs.");
    }
}
