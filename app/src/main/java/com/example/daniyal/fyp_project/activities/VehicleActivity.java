package com.example.daniyal.fyp_project.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatImageButton;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import com.example.daniyal.fyp_project.R;
import com.example.daniyal.fyp_project.adapters.VehicleRVAdapter;
import com.example.daniyal.fyp_project.classes.StaticClass;
import com.example.daniyal.fyp_project.classes.UtilityClass;
import com.example.daniyal.fyp_project.models.CargoTypeModel;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class VehicleActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String TAG = "VehicleActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    private AlertDialog progressDialog;
    private List<CargoTypeModel> cargoTypeModelList;
    private VehicleRVAdapter adapter;
    // UI controls
    private AppCompatImageView vehicleIV;
    private RecyclerView vehicleRV;
    private AppCompatTextView workerQtyTV, floorQtyTV, toolbarTV, totalFareTV, floorFareTV, workerFareTV;
    private AppCompatImageButton workerAddIB, workerSubIB, floorAddIB, floorSubIB;
    private Toolbar toolbar;
    private AppCompatButton nextBN;
    // Firebase variable
    private FirebaseFirestore firebaseDB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehicle);

        bindControls();
        bindListeners();
        setUpToolbar();
        setUpProgressBar();
        setUpCargoList();
    }

    private void bindControls() {
        activity = VehicleActivity.this;
        utilityClass = new UtilityClass(activity);
        // Firebase variable
        firebaseDB = FirebaseFirestore.getInstance();
        // UI controls
        nextBN = findViewById(R.id.nextBN);
        workerAddIB = findViewById(R.id.plusIB);
        workerSubIB = findViewById(R.id.minusIB);
        floorAddIB = findViewById(R.id.plusIBF);
        floorSubIB = findViewById(R.id.minusIBF);
        workerQtyTV = findViewById(R.id.workersQtyTV);
        floorQtyTV = findViewById(R.id.floorQtyTV);
        totalFareTV = findViewById(R.id.totalFareTV);
        workerFareTV = findViewById(R.id.workerFareTV);
        floorFareTV = findViewById(R.id.floorFareTV);
        vehicleRV = findViewById(R.id.vehicleRV);
        vehicleIV = findViewById(R.id.vehicleIV);
        toolbar = findViewById(R.id.toolbar);
        toolbarTV = findViewById(R.id.toolbarTitleTV);
    }

    private void bindListeners() {
        workerAddIB.setOnClickListener(this);
        workerSubIB.setOnClickListener(this);
        floorAddIB.setOnClickListener(this);
        floorSubIB.setOnClickListener(this);
        nextBN.setOnClickListener(this);
    }

    private void setUpToolbar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbarTV.setText("Choose Vehicle type");
    }

    private void setUpProgressBar() {
        progressDialog =  utilityClass.initializeProgressBar();
    }

    private void setUpCargoList() {
        progressDialog.show();
        firebaseDB.collection("CargoTypes")
                .orderBy("cargoName", Query.Direction.ASCENDING)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            cargoTypeModelList = new ArrayList<>();
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                CargoTypeModel model = document.toObject(CargoTypeModel.class);
                                cargoTypeModelList.add(model);
                            }
                            adapter = new VehicleRVAdapter(activity, cargoTypeModelList, vehicleIV, totalFareTV, floorFareTV, floorQtyTV, workerFareTV, workerQtyTV);
                            vehicleRV.setLayoutManager(new LinearLayoutManager(activity));
                            vehicleRV.setHasFixedSize(true);
                            vehicleRV.setAdapter(adapter);
                        } else {
                            Toast.makeText(activity, "" + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                            Log.e(TAG, "Error getting documents: ", task.getException());
                        }
                        progressDialog.dismiss();
                    }
                });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
        }
        return super.onOptionsItemSelected(item);
    }

    @SuppressLint("ResourceAsColor")
    @Override
    public void onClick(View v) {
        if (adapter.chosenVehicle != null) {
            if (v == workerAddIB){
                changeQty(+1, workerQtyTV , +adapter.chosenVehicle.getCargoWorkerFare());
            } else if (v== workerSubIB){
                changeQty(-1, workerQtyTV, -adapter.chosenVehicle.getCargoWorkerFare());
            } else if (v == floorAddIB){
                changeQty(+1, floorQtyTV, +adapter.chosenVehicle.getCargoFloorFare());
            } else if (v== floorSubIB){
                changeQty(-1, floorQtyTV, -adapter.chosenVehicle.getCargoFloorFare());
            }if (v == nextBN) {
                StaticClass.chosenVehicle = adapter.chosenVehicle;
                StaticClass.chosenWorkersQty = Integer.valueOf(workerQtyTV.getText().toString());
                StaticClass.chosenFloorsQty = Integer.valueOf(floorQtyTV.getText().toString());
                StaticClass.totalFare = Integer.valueOf(totalFareTV.getText().toString().substring(0, totalFareTV.getText().toString().length()-4));
                Intent intent = new Intent(this, SummaryActivity.class);
                startActivity(intent);
            }
        } else {
            Toast.makeText(activity, "Choose a vehicle first.", Toast.LENGTH_SHORT).show();
        }

    }

    private void changeQty(Integer qty, AppCompatTextView view, Long amount) {
        Integer currentQty = Integer.valueOf(view.getText().toString());
        if (!(currentQty + qty < 1)) {
            currentQty = currentQty + qty;
            view.setText(currentQty.toString());
            Long totalFare = Long.valueOf(totalFareTV.getText().toString().substring(0, totalFareTV.getText().toString().length()-4));
            totalFare = totalFare + amount;
            totalFareTV.setText(totalFare + " Rs.");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            Integer totalFare = StaticClass.totalFare;
            if (totalFare != null || totalFare != 0) {
                totalFareTV.setText(totalFare + " Rs.");
            }
        } catch (Exception e) {
            Log.e(TAG, "onResume: " + e);
        }
    }
}
