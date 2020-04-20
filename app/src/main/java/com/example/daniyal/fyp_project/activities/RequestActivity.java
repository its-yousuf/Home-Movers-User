package com.example.daniyal.fyp_project.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.example.daniyal.fyp_project.R;
import com.example.daniyal.fyp_project.classes.StaticClass;
import com.example.daniyal.fyp_project.classes.UtilityClass;
import com.example.daniyal.fyp_project.models.DriverModel;
import com.example.daniyal.fyp_project.models.DummyModel;
import com.example.daniyal.fyp_project.models.UserModel;
import com.github.ybq.android.spinkit.SpinKitView;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.gson.Gson;

import java.util.Arrays;

public class RequestActivity extends AppCompatActivity implements OnMapReadyCallback, View.OnClickListener {

    private static final String TAG = "RequestActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    private String requestID;
    private UserModel userModel;
    // Google map controls
    private GoogleMap mMap;
    private static final float DEFAULT_ZOOM = 15f;
    private FusedLocationProviderClient mFusedLocationProviderClient;
    private LatLng pickUpLatLng, dropOffLatLng;
    private Polyline currentPolyline;
    // UI controls
    private AppCompatTextView driverNameTV, regNumberTV;
    private RelativeLayout driverDetailsRL, dashboardRL, permissionRL;
    private FloatingActionButton callFAB;
    private AppCompatButton cancelBN, permissionBN;
    // Dialog UI controls
    private AlertDialog findingDriverDialog;
    private AppCompatButton dialog_cancelBN;
    private SpinKitView dialog_loaderSKV;
    // Firebase variables
    private DatabaseReference firebaseRTDB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request);
        bindControls();
        bindListeners();
        if (checkAllPermissions()) {
            setMap();
        } else {
            dashboardRL.setVisibility(View.GONE);
            permissionRL.setVisibility(View.VISIBLE);
        }
        getValuesFromSharedPreference();
    }

    private void bindControls() {
        activity = RequestActivity.this;
        utilityClass = new UtilityClass(activity);
        // Firebase variables
        firebaseRTDB = FirebaseDatabase.getInstance().getReference();
        // UI controls
        driverNameTV = findViewById(R.id.driverNameTV);
        regNumberTV = findViewById(R.id.regNumberTV);
        callFAB = findViewById(R.id.callFAB);
        cancelBN = findViewById(R.id.cancelBN);
        driverDetailsRL = findViewById(R.id.driverDetailsRL);
        dashboardRL = findViewById(R.id.mapRL);
        permissionRL = findViewById(R.id.permissionRL);
        permissionBN = findViewById(R.id.permissionBN);
    }

    private void bindListeners() {
        cancelBN.setOnClickListener(this);
        callFAB.setOnClickListener(this);
        permissionBN.setOnClickListener(this);
    }

    @SuppressLint("NewApi")
    private boolean checkAllPermissions() {
        String[] permissionArray = new String[1];
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionArray[permissionArray.length - 1] = Manifest.permission.ACCESS_FINE_LOCATION;
            permissionArray = Arrays.copyOf(permissionArray, permissionArray.length + 1);
        } if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionArray[permissionArray.length - 1] = Manifest.permission.ACCESS_COARSE_LOCATION;
            permissionArray = Arrays.copyOf(permissionArray, permissionArray.length + 1);
        }

        if (permissionArray.length == 1) {
            return true;
        } else {
            permissionArray = Arrays.copyOf(permissionArray, permissionArray.length - 1);
            requestPermissions(permissionArray, 1);
            return false;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) {
            for (int i = 0; i < grantResults.length; i++) {
                if (grantResults.length > 0 && grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(activity, "Some permission were not given, Allow access to use the app.", Toast.LENGTH_LONG).show();
                    dashboardRL.setVisibility(View.GONE);
                    permissionRL.setVisibility(View.VISIBLE);
                    return;
                } if (i == (grantResults.length - 1)) {
                    dashboardRL.setVisibility(View.VISIBLE);
                    permissionRL.setVisibility(View.GONE);
                    setMap();
                }
            }

        }
    }


    private void setMap() {
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
    }

    private void getValuesFromSharedPreference() {
        SharedPreferences sharedPreferences = activity.getSharedPreferences("userDetails", MODE_PRIVATE);
        Gson gson = new Gson();
        String userJson = sharedPreferences.getString("userJson", null);
        userModel = gson.fromJson(userJson, UserModel.class);
        requestID = sharedPreferences.getString("requestID", null);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.setMyLocationEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(false);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(24.928723, 67.040282), DEFAULT_ZOOM));

        if (requestID == null) {
            requestID = firebaseRTDB.push().getKey();
            firebaseRTDB.child("Request").child(requestID)
                    .setValue(new DummyModel(
                            userModel.getName(),
                            userModel.getNumber(),
                            userModel.getEmail(),
                            StaticClass.chosenPickUpLocation.latitude,
                            StaticClass.chosenPickUpLocation.longitude,
                            StaticClass.chosenDropOffLocation.latitude,
                            StaticClass.chosenDropOffLocation.longitude,
                            "pending"
                    ));
            SharedPreferences.Editor editor = activity.getSharedPreferences("driverDetails", MODE_PRIVATE).edit();
            editor.putString("requestID", requestID);
            editor.apply();
            editor.commit();
            showFindingDriverDialog();
        }
        firebaseRTDB.child("Request").child(requestID).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                String requestStatus = dataSnapshot.child("requestStatus").getValue(String.class);
                if (requestStatus.equalsIgnoreCase("accepted")) {
                    findingDriverDialog.dismiss();
                    DriverModel driverModel = dataSnapshot.child("driverModel").getValue(DriverModel.class);
                    driverNameTV.setText(driverModel.getName());
                    regNumberTV.setText("Vehicle number: " + driverModel.getRegNumber());
                    showAnimatedRL(driverDetailsRL, R.anim.relative_layout_bottom_up);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Toast.makeText(activity, "" + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e(TAG, "onCancelled: " + databaseError);
            }
        });
    }

    private void showAnimatedRL(RelativeLayout view, int animationID) {
        Animation animation = AnimationUtils.loadAnimation(activity, animationID);
        view.startAnimation(animation);
        view.setVisibility(View.VISIBLE);
    }

    private void showFindingDriverDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_finding_driver, null);
        builder.setView(dialogView);

        bindDialogControls(dialogView);
        bindDialogListeners();

        findingDriverDialog = builder.create();
        findingDriverDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        findingDriverDialog.setCanceledOnTouchOutside(true);
        findingDriverDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        findingDriverDialog.show();
    }

    private void bindDialogControls(View dialogView) {
        // Dialog UI controls
        dialog_cancelBN = dialogView.findViewById(R.id.dialog_cancelBN);
        dialog_loaderSKV = dialogView.findViewById(R.id.dialog_loaderSKV);
    }

    private void bindDialogListeners() {
        dialog_cancelBN.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        if (v == dialog_cancelBN) {
            findingDriverDialog.dismiss();
            onBackPressed();
        }
    }
}
