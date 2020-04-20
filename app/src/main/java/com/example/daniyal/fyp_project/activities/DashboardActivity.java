package com.example.daniyal.fyp_project.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.example.daniyal.fyp_project.R;
import com.example.daniyal.fyp_project.classes.FetchURL;
import com.example.daniyal.fyp_project.classes.StaticClass;
import com.example.daniyal.fyp_project.classes.UtilityClass;
import com.example.daniyal.fyp_project.interfaces.TaskLoadedCallback;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.api.net.PlacesClient;
import com.google.android.libraries.places.widget.AutocompleteSupportFragment;
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DashboardActivity extends AppCompatActivity implements OnMapReadyCallback, NavigationView.OnNavigationItemSelectedListener, View.OnClickListener, GoogleApiClient.OnConnectionFailedListener, TaskLoadedCallback {

    private static final String TAG = "DashboardActivity";
    private static final String SummaryTAG = "SummaryActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    private MenuItem previousItem;
    private String pickUpAdd, dropOffAdd = "";
    private String activityName;
    // Google map controls
    private GoogleMap mMap;
    private static final float DEFAULT_ZOOM = 15f;
    private FusedLocationProviderClient mFusedLocationProviderClient;
    private LatLng pickUpLatLng, dropOffLatLng;
    private Polyline currentPolyline;
    // UI controls
    private AutocompleteSupportFragment pickUpFragment, dropOffFragment;
    private FloatingActionButton currentLocationFAB;
    private NavigationView navigationView;
    private DrawerLayout drawerLayout;
    private Toolbar toolbar;
    private RelativeLayout dropOffRL, pickUpRL, confirmRL, permissionRL, dashboardRL;
    private FloatingActionButton backFAB;
    private AppCompatButton permissionBN, pickUpAndDropOffBN, confirmBN;
    private AppCompatTextView toolbarTV, pickUpTV, dropOffTV;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        getValuesOnCreate();
        bindControls();
        bindListeners();
        toolbarSetting();
        if (checkAllPermissions()) {
            setMap();
        } else {
            dashboardRL.setVisibility(View.GONE);
            permissionRL.setVisibility(View.VISIBLE);
        }
    }

    private void bindControls() {
        activity = DashboardActivity.this;
        utilityClass = new UtilityClass(activity);
        // Places variables
        Places.initialize(getApplicationContext(), getResources().getString(R.string.google_maps_key));
        PlacesClient placesClient = Places.createClient(activity);
        // UI controls
        backFAB = findViewById(R.id.backFAB);
        navigationView = findViewById(R.id.navigationView);
        drawerLayout = findViewById(R.id.drawerLayout);
        toolbar = findViewById(R.id.toolbar);
        pickUpAndDropOffBN = findViewById(R.id.pickUpAndDropOffBN);
        pickUpFragment = (AutocompleteSupportFragment) getSupportFragmentManager().findFragmentById(R.id.pickupFragment);
        dropOffFragment = (AutocompleteSupportFragment) getSupportFragmentManager().findFragmentById(R.id.dropoffFragment);
        dropOffRL = findViewById(R.id.dropoffRL);
        pickUpRL = findViewById(R.id.pickupRL);
        confirmRL = findViewById(R.id.confirmRL);
        confirmBN = findViewById(R.id.confirmBN);
        pickUpTV = findViewById(R.id.pickUpTV);
        dropOffTV = findViewById(R.id.dropOffTV);
        currentLocationFAB = findViewById(R.id.currentLocationFAB);
        permissionBN = findViewById(R.id.permissionBN);
        permissionRL = findViewById(R.id.permissionRL);
        dashboardRL = findViewById(R.id.dashboardRL);
        toolbarTV = findViewById(R.id.toolbarTitleTV);
    }

    private void bindListeners() {
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(activity, drawerLayout, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        if (activityName != null && activityName.equalsIgnoreCase(SummaryTAG)) {
            toggle.setDrawerIndicatorEnabled(false);
            toggle.setHomeAsUpIndicator(R.drawable.ic_action_navigation_arrow_back_inverted);
        }
        permissionBN.setOnClickListener(this);
        navigationView.setNavigationItemSelectedListener(this);
        pickUpAndDropOffBN.setOnClickListener(this);
        currentLocationFAB.setOnClickListener(this);
        pickUpAndDropOffBN.setOnClickListener(this);
        confirmBN.setOnClickListener(this);
        utilityClass.hideSoftKeyboard();
        pickUpFragment.setCountry("PK");
        backFAB.setOnClickListener(this);
        pickUpFragment.setPlaceFields(Arrays.asList(Place.Field.ID, Place.Field.NAME, Place.Field.ADDRESS, Place.Field.LAT_LNG));
        pickUpFragment.setOnPlaceSelectedListener(new PlaceSelectionListener() {
            @Override
            public void onPlaceSelected(Place place) {
                // TODO: Get info about the selected place.
                Log.e(TAG, "Place: " + place.getName() + ", " + place.getId());
                setMarkerAndMoveCamera(place.getLatLng(), "Pick up Location");
                pickUpAdd = place.getAddress();
                pickUpLatLng = place.getLatLng();

            }

            @Override
            public void onError(Status status) {
                // TODO: Handle the error.
                Log.e(TAG, "An error occurred: " + status);
            }
        });
        pickUpFragment.getView().findViewById(R.id.places_autocomplete_clear_button).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickUpAdd ="";
            }
        });

        dropOffFragment.setCountry("PK");
        dropOffFragment.setPlaceFields(Arrays.asList(Place.Field.ID, Place.Field.NAME, Place.Field.ADDRESS, Place.Field.LAT_LNG));
        dropOffFragment.setOnPlaceSelectedListener(new PlaceSelectionListener() {
            @Override
            public void onPlaceSelected(Place place) {
                // TODO: Get info about the selected place.
                Log.e(TAG, "Place: " + place.getName() + ", " + place.getId());
                setMarkerAndMoveCamera(place.getLatLng(), "Drop off Location");
                dropOffAdd = place.getAddress();
                dropOffLatLng = place.getLatLng();
            }

            @Override
            public void onError(Status status) {
                // TODO: Handle the error.
                Log.e(TAG, "An error occurred: " + status);
            }
        });
        dropOffFragment.getView().findViewById(R.id.places_autocomplete_clear_button).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dropOffAdd ="";
            }
        });
    }

    private void toolbarSetting() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        toolbarTV.setText("Select pickup location");
        if (activityName != null && activityName.equalsIgnoreCase(SummaryTAG)) {
            getSupportActionBar().setHomeButtonEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
        }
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

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home){
            if (activityName != null && activityName.equalsIgnoreCase(SummaryTAG)) {
                onBackPressed();
            } else {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        }
        return super.onOptionsItemSelected(item);
    }

    private void getValuesOnCreate() {
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            activityName = bundle.getString("activityName", null);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        if (activityName != null && activityName.equalsIgnoreCase(SummaryTAG)) {
            pickUpLatLng = StaticClass.chosenPickUpLocation;
            pickUpAdd = getAddress(pickUpLatLng);
            pickUpFragment.setText(pickUpAdd);
            setMarkerAndMoveCamera(pickUpLatLng, "Pick up location");
        } else {
            getCurrentLocation();
        }
        mMap.setMyLocationEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(false);

        mMap.setOnCameraMoveListener(new GoogleMap.OnCameraMoveListener() {
            @SuppressLint("RestrictedApi")
            @Override
            public void onCameraMove() {
                currentLocationFAB.setVisibility(View.VISIBLE);
            }
        });

        mMap.setOnMarkerDragListener(onMarkerDragListener);
        mMap.setOnMapClickListener(onMapClickListener);
    }

    public GoogleMap.OnMarkerDragListener onMarkerDragListener = new GoogleMap.OnMarkerDragListener() {
        @Override
        public void onMarkerDragStart(Marker marker) {

        }

        @Override
        public void onMarkerDrag(Marker marker) {

        }

        @Override
        public void onMarkerDragEnd(Marker marker) {
            String title = "";
            String address = getAddress(marker.getPosition());
            currentLocationFAB.setVisibility(View.VISIBLE);
            if (pickUpAndDropOffBN.getText().toString().equalsIgnoreCase("Confirm Pickup")) {
                pickUpFragment.setText(address);
                pickUpLatLng = marker.getPosition();
                pickUpAdd = address;
                title = "Pick up Location";
            }
            else if (pickUpAndDropOffBN.getText().toString().equalsIgnoreCase("Confirm Dropoff")){
                dropOffFragment.setText(address);
                dropOffLatLng = marker.getPosition();
                dropOffAdd = address;
                title = "Drop off Location";
            }
            currentLocationFAB.setVisibility(View.VISIBLE);
            setMarkerAndMoveCamera(marker.getPosition(), title);
        }
    };

    public GoogleMap.OnMapClickListener onMapClickListener = new GoogleMap.OnMapClickListener() {
        @Override
        public void onMapClick(LatLng latLng) {
            String address = getAddress(latLng);
            if (pickUpAndDropOffBN.getText().toString().equalsIgnoreCase("confirm pickup")) {
                pickUpFragment.setText(address);
                pickUpLatLng = latLng;
                pickUpAdd = address;
                setMarkerAndMoveCamera(latLng, "Pick up Location");
                currentLocationFAB.setVisibility(View.VISIBLE);
            } else if (pickUpAndDropOffBN.getText().toString().equalsIgnoreCase("confirm dropoff")) {
                dropOffFragment.setText(address);
                dropOffLatLng = latLng;
                dropOffAdd = address;
                setMarkerAndMoveCamera(latLng, "Drop off Location");
                currentLocationFAB.setVisibility(View.VISIBLE);
            }
        }
    };

    private void getCurrentLocation() {
        mFusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);
        try {
            final Task location = mFusedLocationProviderClient.getLastLocation();
            location.addOnCompleteListener(new OnCompleteListener() {
                @SuppressLint("RestrictedApi")
                @Override
                public void onComplete(@NonNull Task task) {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "onComplete: found location!");
                        Location currentLocation = (Location) task.getResult();
                        String title = "";
                        currentLocationFAB.setVisibility(View.GONE);
                        if (pickUpAndDropOffBN.getText().toString().equalsIgnoreCase("Confirm Pickup")) {

                            pickUpFragment.setText("Current Location");
                            pickUpLatLng = new LatLng(currentLocation.getLatitude(), currentLocation.getLongitude());
                            pickUpAdd = getAddress(new LatLng(currentLocation.getLatitude(), currentLocation.getLongitude()));
                            title = "Pick up location";
                        }
                        else if (pickUpAndDropOffBN.getText().toString().equalsIgnoreCase("Confirm Dropoff")) {
                            dropOffFragment.setText("Current Location");
                            dropOffLatLng = new LatLng(currentLocation.getLatitude(), currentLocation.getLongitude());
                            dropOffAdd = getAddress(new LatLng(currentLocation.getLatitude(), currentLocation.getLongitude()));
                            title = "Drop off location";
                        }
                        setMarkerAndMoveCamera(new LatLng(currentLocation.getLatitude(), currentLocation.getLongitude()), title);
                    } else {
                        Log.d(TAG, "onFailed: current location is null");
                        Toast.makeText(activity, "unable to get current location", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        } catch (SecurityException e) {
            Log.e(TAG, "getCurrentLocation: SecurityException: " + e.getMessage());
        }
    }

    private void setMarkerAndMoveCamera(LatLng latLng, String locationTitle){
        mMap.clear();
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, DEFAULT_ZOOM));
        MarkerOptions options = new MarkerOptions()
                .position(latLng).draggable(true)
                .title(locationTitle);
        mMap.addMarker(options);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        if (previousItem == item){
            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        }

        previousItem = item;

        int id = item.getItemId();

        if (id == R.id.nav_update) {
            startActivity(new Intent(activity, ProfileActivity.class));
        } else if (id == R.id.nav_history) {
            startActivity(new Intent(activity,HistoryActivity.class));
        } else if (id == R.id.nav_settings) {
            startActivity(new Intent(activity,SettingActivity.class));
        } else if (id == R.id.nav_logout) {
            showLogoutDialog();
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void logoutMethod() {
        SharedPreferences.Editor editor = activity.getSharedPreferences("userDetails", MODE_PRIVATE).edit();
        editor.clear().apply();
        finishAffinity();
        startActivity(new Intent(activity, LoginActivity.class));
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

    @SuppressLint("RestrictedApi")
    @Override
    public void onClick(View v) {
        if (v == pickUpAndDropOffBN) {
            if (pickUpAndDropOffBN.getText().toString().equalsIgnoreCase("confirm pickup")) {
                if (utilityClass.checkIsNullOrEmpty(pickUpAdd)) {
                    Toast.makeText(activity, "Enter Location", Toast.LENGTH_SHORT).show();
                } else {
                    dropOffRL.setVisibility(View.VISIBLE);
                    pickUpAndDropOffBN.setText("Confirm Dropoff");
                    toolbarTV.setText("Select dropoff location");
                    backFAB.setVisibility(View.VISIBLE);
                    pickUpRL.setVisibility(View.GONE);
                    if (activityName != null && activityName.equalsIgnoreCase(SummaryTAG)) {
                        dropOffLatLng = StaticClass.chosenDropOffLocation;
                        dropOffAdd = getAddress(dropOffLatLng);
                        dropOffFragment.setText(dropOffAdd);
                        setMarkerAndMoveCamera(dropOffLatLng, "Drop off location");
                    } else {
                        getCurrentLocation();
                    }
                }
            } else if (pickUpAndDropOffBN.getText().toString().equalsIgnoreCase("confirm dropoff")) {
                if (utilityClass.checkIsNullOrEmpty(dropOffAdd)) {
                    Toast.makeText(activity, "Enter Location", Toast.LENGTH_SHORT).show();
                } else if (pickUpAdd.equals(dropOffAdd)) {
                    Toast.makeText(activity, "Pickup and Drop off locations can not be the same. pick another drop off location.", Toast.LENGTH_LONG).show();
                } else {
                    mMap.setOnMapClickListener(null);
                    mMap.setOnMarkerDragListener(null);
                    showBothMarkers();
                    toolbarTV.setText("lets go");
                    pickUpTV.setText(pickUpAdd);
                    dropOffTV.setText(dropOffAdd);
                    Animation bottomUp = AnimationUtils.loadAnimation(activity, R.anim.relative_layout_bottom_up);
                    confirmRL.startAnimation(bottomUp);
                    confirmRL.setVisibility(View.VISIBLE);
                    dropOffRL.setVisibility(View.GONE);
                    currentLocationFAB.setVisibility(View.GONE);
                }
            }
        } else if (v == currentLocationFAB) {
            getCurrentLocation();
        } else if (v == backFAB) {
            onBackPressed();
        } else if (v == permissionBN) {
            checkAllPermissions();
        } else if (v == confirmBN) {
            StaticClass.chosenPickUpLocation = pickUpLatLng;
            StaticClass.chosenDropOffLocation = dropOffLatLng;
            if (activityName != null && activityName.equalsIgnoreCase(SummaryTAG)) {
                setResult(RESULT_OK);
                finish();
            } else {
                startActivity(new Intent(activity, SelectItemActivity.class));
            }
        }
    }

    private void showBothMarkers() {
        mMap.clear();
        LatLngBounds.Builder builder = new LatLngBounds.Builder();
        MarkerOptions pickUpOptions = new MarkerOptions()
                .position(pickUpLatLng)
                .draggable(false)
                .title("Pick up location")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN));
        Marker pickUpMarker = mMap.addMarker(pickUpOptions);
        builder.include(pickUpMarker.getPosition());

        MarkerOptions dropOffOptions = new MarkerOptions()
                .position(dropOffLatLng)
                .draggable(false)
                .title("Drop off location")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED));
        Marker dropOffMarker = mMap.addMarker(dropOffOptions);
        builder.include(dropOffMarker.getPosition());

        LatLngBounds bounds = builder.build();

        int width = getResources().getDisplayMetrics().widthPixels;
        Double temp =  getResources().getDisplayMetrics().heightPixels / 2.7;
        int height = temp.intValue();
        int padding = (int) (width * 0.10); // offset from edges of the map 10% of screen

        CameraUpdate cu = CameraUpdateFactory.newLatLngBounds(bounds, width, height, padding);

        mMap.animateCamera(cu);

        new FetchURL(activity).execute(getUrl(pickUpLatLng, dropOffLatLng, "driving"), "driving");
    }

    @Override
    public void onConnectionFailed(@NonNull ConnectionResult connectionResult) {

    }

    private String getUrl(LatLng origin, LatLng dest, String directionMode) {
        // https://maps.googleapis.com/maps/api/directions/json?origin=24.928723,67.040282&destination=24.946630,67.053458&mode=driving&key=AIzaSyDB2Pj5abCnCtwoMAxvHmdCJC_40suXT64
        // Origin of route
        String str_origin = "origin=" + origin.latitude + "," + origin.longitude;
        // Destination of route
        String str_dest = "destination=" + dest.latitude + "," + dest.longitude;
        // Mode
        String mode = "mode=" + directionMode;
        // Building the parameters to the web service
        String parameters = str_origin + "&" + str_dest + "&" + mode;
        // Output format
        String output = "json";
        // Building the url to the web service
        String url = "https://maps.googleapis.com/maps/api/directions/" + output + "?" + parameters + "&key=" + getString(R.string.google_maps_key);
        return url;
    }

    @Override
    public void onTaskDone(Object... values) {
        if (currentPolyline != null)
            currentPolyline.remove();
        currentPolyline = mMap.addPolyline((PolylineOptions) values[0]);
    }

    @Override
    public void onBackPressed() {
        if (activityName != null && activityName.equalsIgnoreCase(SummaryTAG)) {
            super.onBackPressed();
        } else if (confirmRL.getVisibility() == View.VISIBLE) {
            mMap.setOnMarkerDragListener(onMarkerDragListener);
            mMap.setOnMapClickListener(onMapClickListener);
            setMarkerAndMoveCamera(dropOffLatLng, "Drop off Location");
            toolbarTV.setText("Select dropoff location");
            dropOffFragment.setText(dropOffAdd);
            dropOffRL.setVisibility(View.VISIBLE);
            Animation bottomUp = AnimationUtils.loadAnimation(activity, R.anim.relative_layout_bottom_down);
            confirmRL.startAnimation(bottomUp);
            confirmRL.setVisibility(View.GONE);
        } else if (pickUpAndDropOffBN.getText().toString().equalsIgnoreCase("confirm dropoff")) {
            dropOffRL.setVisibility(View.GONE);
            pickUpAndDropOffBN.setText("Confirm Pickup");
            toolbarTV.setText("Select pickup location");
            backFAB.setVisibility(View.GONE);
            pickUpRL.setVisibility(View.VISIBLE);
            pickUpFragment.setText(pickUpAdd);
            setMarkerAndMoveCamera(pickUpLatLng, "Pick up Location");
        } else {
            showExitDialog();
        }
    }

    private void showExitDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("EXIT APPLICATION");
        builder.setMessage("Do you want to exit the application?");
        builder.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                finishAffinity();
            }
        });
        builder.setNegativeButton("NO", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    private void showLogoutDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("LOGOUT");
        builder.setMessage("Do you wish to logout of the application?");
        builder.setPositiveButton("YES", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
                logoutMethod();
            }
        });
        builder.setNegativeButton("NO", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (activityName == null) {
            try {
                pickUpLatLng = StaticClass.chosenPickUpLocation;
                pickUpAdd = getAddress(pickUpLatLng);
                pickUpFragment.setText(pickUpAdd);
                pickUpTV.setText(pickUpAdd);
                dropOffLatLng = StaticClass.chosenDropOffLocation;
                dropOffAdd = getAddress(dropOffLatLng);
                dropOffFragment.setText(dropOffAdd);
                dropOffTV.setText(dropOffAdd);
                showBothMarkers();
            } catch (Exception e) {
                Log.e(TAG, "onResume: " + e);
            }
        }

    }
}
