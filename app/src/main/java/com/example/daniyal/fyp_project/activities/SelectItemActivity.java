package com.example.daniyal.fyp_project.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import in.galaxyofandroid.spinerdialog.OnSpinerItemClick;
import in.galaxyofandroid.spinerdialog.SpinnerDialog;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.example.daniyal.fyp_project.R;
import com.example.daniyal.fyp_project.adapters.FurnitureRVAdapter;
import com.example.daniyal.fyp_project.classes.StaticClass;
import com.example.daniyal.fyp_project.classes.UtilityClass;
import com.example.daniyal.fyp_project.models.ItemModel;
import com.example.daniyal.fyp_project.models.FurnitureModel;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;


import java.util.ArrayList;
import java.util.List;

public class SelectItemActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String TAG = "SelectItemActivity";
    private static final String SummaryTAG = "SummaryActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    private AlertDialog progressDialog;
    private List<ItemModel> itemsList;
    private ArrayList<String> itemNamesList;
    private List<FurnitureModel> furnitureModelList;
    private String activityName;
    // UI controls
    SpinnerDialog spinnerDialog;
    EditText searchET, widthTV, lengthTV, heightTV, weightTV;
    TextInputLayout searchTIL, widthTIL, lengthTIL, heightTIL, weightTIL;
    TextView quantityTV, toolbarTV;
    ImageButton addIB, subtractIB;
    Button nextBN, addBN;
    private CheckBox assemblyCB;
    private RecyclerView furnitureRV;
    private Toolbar toolbar;
    // Firebase variable
    private FirebaseFirestore firebaseDB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_item);
        bindControls();
        bindListeners();
        setUpToolbar();
        setUpProgressBar();
        setUpETTextWatcher();
        setUpFurnitureList();
        getValuesOnCreate();
    }

    private void bindControls() {
        activity = SelectItemActivity.this;
        utilityClass = new UtilityClass(activity);
        // Firebase variable
        firebaseDB = FirebaseFirestore.getInstance();
        // UI controls
        addIB = findViewById(R.id.plusIB);
        subtractIB = findViewById(R.id.minusIB);
        searchET = findViewById(R.id.editText);
        quantityTV = findViewById(R.id.qtyTV);
        widthTV = findViewById(R.id.widthET);
        heightTV = findViewById(R.id.heightET);
        lengthTV = findViewById(R.id.lengthET);
        weightTV = findViewById(R.id.weigthET);
        nextBN = findViewById(R.id.nextBN);
        addBN = findViewById(R.id.addBN);
        searchTIL = findViewById(R.id.searchTIL);
        widthTIL = findViewById(R.id.widthTIL);
        heightTIL = findViewById(R.id.heightTIL);
        lengthTIL = findViewById(R.id.lengthTIL);
        weightTIL = findViewById(R.id.weightTIL);
        assemblyCB = findViewById(R.id.assemblyCB);
        furnitureRV = findViewById(R.id.furnitureRV);
        toolbar = findViewById(R.id.toolbar);
        toolbarTV = findViewById(R.id.toolbarTitleTV);
    }

    private void bindListeners() {
        addIB.setOnClickListener(this);
        subtractIB.setOnClickListener(this);
        nextBN.setOnClickListener(this);
        searchET.setOnClickListener(this);
        addBN.setOnClickListener(this);
    }

    private void setUpToolbar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        getSupportActionBar().setHomeButtonEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbarTV.setText("What are We Moving");
    }

    private void setUpProgressBar() {
        progressDialog =  utilityClass.initializeProgressBar();
    }

    private void setUpETTextWatcher() {
        searchET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String name = searchET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(name)) {
                    utilityClass.disableEditTextError(searchTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        heightTV.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String numHeight = heightTV.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(numHeight)) {
                    utilityClass.disableEditTextError(heightTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        widthTV.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String numWidth = widthTV.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(numWidth)) {
                    utilityClass.disableEditTextError(widthTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        weightTV.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String numWeight = weightTV.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(numWeight)) {
                    utilityClass.disableEditTextError(weightTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        lengthTV.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String numLength = widthTV.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(numLength)) {
                    utilityClass.disableEditTextError(lengthTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    private void setUpFurnitureList() {
        progressDialog.show();
        firebaseDB.collection("FurnitureItems")
                .orderBy("itemName", Query.Direction.ASCENDING)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            itemsList = new ArrayList<>();
                            itemNamesList = new ArrayList<>();
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                ItemModel model = document.toObject(ItemModel.class);
                                itemsList.add(model);
                                itemNamesList.add(model.getItemName());
                            }
                        } else  {
                            Toast.makeText(activity, "" + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                            Log.e(TAG, "onComplete: " + task.getException());
                        }
                        progressDialog.dismiss();
                    }
                });
    }

    private void getValuesOnCreate() {
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            activityName = bundle.getString("activityName", null);
            furnitureModelList = new ArrayList<>(StaticClass.chosenItemsList);
            setUpFurnitureRV();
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
        if (v == addIB) {
            changeQty(+1);
        } else if (v == subtractIB) {
            changeQty(-1);
        } else if (v == searchET) {
            ShowItemDialog();
        } else if(v == addBN) {
            validateFeilds();
        } else if (v == nextBN) {
            if (furnitureModelList != null && furnitureModelList.size() != 0) {
                StaticClass.chosenItemsList = furnitureModelList;
                if (activityName != null && activityName.equalsIgnoreCase(SummaryTAG)) {
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Intent intent = new Intent(this, VehicleActivity.class);
                    startActivity(intent);
                }
            } else {
                Toast.makeText(activity, "Add furniture items to move.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void changeQty(Integer qty) {
        Integer currentQty = Integer.valueOf(quantityTV.getText().toString());
        if (!(currentQty + qty < 1)) {
            currentQty = currentQty + qty;
            quantityTV.setText(currentQty.toString());
        }
    }

    private void ShowItemDialog() {
        spinnerDialog = new SpinnerDialog(SelectItemActivity.this, itemNamesList, "Select item");
        spinnerDialog.bindOnSpinerListener(new OnSpinerItemClick() {
            @Override
            public void onClick(String item, int position) {
                searchET.setText(itemNamesList.get(position));
            }
        });
        spinnerDialog.showSpinerDialog();
    }

    private void validateFeilds() {
        String furnitureName = searchET.getText().toString();
        String furnitureWidth = widthTV.getText().toString();
        String furnitureHeight = heightTV.getText().toString();
        String furnitureLength = lengthTV.getText().toString();
        String furnitureWeight = weightTV.getText().toString();
        String furnitureQty = quantityTV.getText().toString();
        if (utilityClass.checkIsNullOrEmpty(furnitureName) || utilityClass.checkIsNullOrEmpty(furnitureHeight) || utilityClass.checkIsNullOrEmpty(furnitureLength)|| utilityClass.checkIsNullOrEmpty(furnitureWeight)|| utilityClass.checkIsNullOrEmpty(furnitureQty)|| utilityClass.checkIsNullOrEmpty(furnitureWidth)) {
            if (utilityClass.checkIsNullOrEmpty(furnitureName)) {
                utilityClass.enableEditTextError(searchTIL, "Field can not be empty.");
            } if (utilityClass.checkIsNullOrEmpty(furnitureWeight)) {
                utilityClass.enableEditTextError(weightTIL, "Field can not be empty.");
            } if (utilityClass.checkIsNullOrEmpty(furnitureHeight)) {
                utilityClass.enableEditTextError(heightTIL, "Field can not be empty.");
            } if (utilityClass.checkIsNullOrEmpty(furnitureLength)) {
                utilityClass.enableEditTextError(lengthTIL, "Field can not be empty.");
            } if (utilityClass.checkIsNullOrEmpty(furnitureWidth)) {
                utilityClass.enableEditTextError(widthTIL, "Field can not be empty.");
            }
        }  else if (Integer.valueOf(furnitureHeight) <= 0 || Integer.valueOf(furnitureLength) <= 0 || Integer.valueOf(furnitureWeight) <= 0 || Integer.valueOf( furnitureWidth)  <= 0 ){
            if (Integer.valueOf(furnitureHeight) <= 0) {
                utilityClass.enableEditTextError(heightTIL, "Value can not be '0'");
            } if (Integer.valueOf(furnitureLength) <= 0) {
                utilityClass.enableEditTextError(lengthTIL, "Value can not be '0'");
            } if (Integer.valueOf(furnitureWeight) <= 0) {
                utilityClass.enableEditTextError(weightTIL, "Value can not be '0'");
            } if (Integer.valueOf(furnitureWidth) <= 0) {
                utilityClass.enableEditTextError(widthTIL, "Value can not be '0'");
            }
        } else if (!searchTIL.isErrorEnabled() && !weightTIL.isErrorEnabled() && !lengthTIL.isErrorEnabled() && !widthTIL.isErrorEnabled()) {
            if (furnitureModelList == null) {
                furnitureModelList = new ArrayList<>();
            }
            String furnitureImage  = itemsList.get(itemNamesList.indexOf(searchET.getText().toString())).getItemImage();
            furnitureModelList.add(new FurnitureModel(
                    furnitureName,
                    furnitureWidth,
                    furnitureHeight,
                    furnitureLength,
                    furnitureWeight,
                    furnitureQty,
                    furnitureImage,
                    assemblyCB.isChecked()));
            setUpFurnitureRV();
            Toast.makeText(activity, furnitureName + " added", Toast.LENGTH_SHORT).show();
        }
    }

    private void setUpFurnitureRV() {
        FurnitureRVAdapter adapter = new FurnitureRVAdapter(activity, furnitureModelList, TAG);
        furnitureRV.setAdapter(adapter);
        furnitureRV.setLayoutManager(new LinearLayoutManager(this));
        furnitureRV.setHasFixedSize(true);
        utilityClass.hideSoftKeyboard();
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            furnitureModelList = new ArrayList<>(StaticClass.chosenItemsList);
            setUpFurnitureRV();
        } catch (Exception e) {
            Log.e(TAG, "onResume: " + e);
        }
    }
}

