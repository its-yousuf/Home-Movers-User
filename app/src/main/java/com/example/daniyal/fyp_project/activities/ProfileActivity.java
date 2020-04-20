package com.example.daniyal.fyp_project.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageButton;
import androidx.appcompat.widget.AppCompatTextView;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.Toast;

import com.example.daniyal.fyp_project.R;
import com.example.daniyal.fyp_project.classes.UtilityClass;
import com.example.daniyal.fyp_project.models.UserModel;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String TAG = "ProfileActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    private AlertDialog progressDialog;
    private String number;
    private UserModel userModel, newUserModel;
    private List<UserModel> allUserModelList;
    // UI controls
    private FloatingActionButton editFAB, backFAB;
    private AppCompatTextView nameTV, numberTV, emailTV;
    // Firebase variable
    private FirebaseFirestore firebaseDB;
    // Dialog UI controls
    private AlertDialog editProfileDialog;
    private AppCompatButton dialog_updateBN;
    private AppCompatImageButton dialog_closeIB;
    private TextInputLayout dialog_nameTIL, dialog_numberTIL, dialog_emailTIL;
    private AppCompatEditText dialog_nameET, dialog_numberET, dialog_emailET;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        getNumberFromSharedPreference();
        bindControls();
        bindListeners();
        setUpProgressBar();
        showData();
    }

    private void getNumberFromSharedPreference() {
        SharedPreferences sharedPreferences = getSharedPreferences("userDetails", MODE_PRIVATE);
        Gson gson = new Gson();
        String userJson = sharedPreferences.getString("userJson", null);
        UserModel driverModel = gson.fromJson(userJson, UserModel.class);
        if (driverModel != null) {
            number = driverModel.getNumber();
        }
    }

    private void bindControls() {
        activity = ProfileActivity.this;
        utilityClass= new UtilityClass(activity);
        // Firebase variable
        firebaseDB = FirebaseFirestore.getInstance();
        // UI controls
        editFAB = findViewById(R.id.editFAB);
        backFAB = findViewById(R.id.backFAB);
        nameTV = findViewById(R.id.nameTV);
        numberTV = findViewById(R.id.numberTV);
        emailTV = findViewById(R.id.emailTV);
    }

    private void bindListeners() {
        editFAB.setOnClickListener(this);
        backFAB.setOnClickListener(this);
    }

    private void setUpProgressBar() {
        progressDialog =  utilityClass.initializeProgressBar();
    }

    private void showData() {
        progressDialog.show();
        Query userDoc = firebaseDB.collection("Users").whereEqualTo("number", number);
        userDoc.get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                userModel = document.toObject(UserModel.class);
                                nameTV.setText(userModel.getName());
                                numberTV.setText(userModel.getNumber());
                                emailTV.setText(userModel.getEmail());
                                progressDialog.dismiss();
                            }
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(activity, "" + e.getMessage(), Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "showData: onFailure: " + e);
                        progressDialog.dismiss();
                    }
                });
    }

    @Override
    public void onClick(View v) {
        if (v == backFAB) {
            onBackPressed();
        } else if (v == editFAB) {
            showEditProfileDialog();
        } else if (v == dialog_closeIB) {
            editProfileDialog.dismiss();
        } else if (v == dialog_updateBN) {
            validateFields();
        }
    }

    private void showEditProfileDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_edit_profile, null);
        builder.setView(dialogView);

        bindDialogControls(dialogView);
        bindDialogListeners();
        setUpDialogETTextWatcher();
        showDialogData();
        getAllDrivers();

        editProfileDialog = builder.create();
        editProfileDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        editProfileDialog.setCanceledOnTouchOutside(true);
        editProfileDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        editProfileDialog.show();
    }

    private void bindDialogControls(View dialogView) {
        // Dialog UI controls
        dialog_updateBN = dialogView.findViewById(R.id.dialog_updateBN);
        dialog_closeIB = dialogView.findViewById(R.id.dialog_closeIB);
        dialog_nameTIL = dialogView.findViewById(R.id.dialog_nameTIL);
        dialog_numberTIL = dialogView.findViewById(R.id.dialog_numberTIL);
        dialog_emailTIL = dialogView.findViewById(R.id.dialog_emailTIL);
        dialog_nameET = dialogView.findViewById(R.id.dialog_nameET);
        dialog_numberET = dialogView.findViewById(R.id.dialog_numberET);
        dialog_emailET = dialogView.findViewById(R.id.dialog_emailET);
    }

    private void bindDialogListeners() {
        dialog_updateBN.setOnClickListener(this);
        dialog_closeIB.setOnClickListener(this);
    }

    private void setUpDialogETTextWatcher() {
        dialog_nameET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String name = dialog_nameET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(name)) {
                    utilityClass.disableEditTextError(dialog_nameTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        dialog_numberET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String number = dialog_numberET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(number)) {
                    utilityClass.disableEditTextError(dialog_numberTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        dialog_emailET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String email = dialog_emailET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(email)) {
                    utilityClass.disableEditTextError(dialog_emailTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    private void showDialogData() {
        dialog_nameET.setHint(userModel.getName());
        dialog_numberET.setHint(userModel.getNumber());
        dialog_emailET.setHint(userModel.getEmail());

        dialog_nameTIL.setHint("");
        dialog_numberTIL.setHint("");
        dialog_emailTIL.setHint("");
    }

    private void getAllDrivers() {
        progressDialog.show();
        Query firstQuery = firebaseDB.collection("Users").whereLessThan("number", number);
        final Query secondQuery = firebaseDB.collection("Users").whereGreaterThan("number", number);
        allUserModelList = new ArrayList<>();
        firstQuery.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                if (task.isSuccessful()) {
                    for (DocumentSnapshot document : task.getResult()) {
                        UserModel userModel = document.toObject(UserModel.class);
                        allUserModelList.add(userModel);
                    }

                    secondQuery.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                        @Override
                        public void onComplete(@NonNull Task<QuerySnapshot> task) {
                            if (task.isSuccessful()) {
                                for (DocumentSnapshot document : task.getResult()) {
                                    UserModel userModel = document.toObject(UserModel.class);
                                    allUserModelList.add(userModel);
                                }
                            }
                        }
                    });
                }
                progressDialog.dismiss();
            }
        });
    }

    private void validateFields() {
        String name = dialog_nameET.getText().toString().trim();
        String number = dialog_numberET.getText().toString().trim();
        String email = dialog_emailET.getText().toString().trim();
        if (utilityClass.checkIsNullOrEmpty(name) || utilityClass.checkIsNullOrEmpty(number) || utilityClass.checkIsNullOrEmpty(email)) {
            if (utilityClass.checkIsNullOrEmpty(name)) {
                name = userModel.getName();
            } if (utilityClass.checkIsNullOrEmpty(number)) {
                number = userModel.getNumber();
            } if (utilityClass.checkIsNullOrEmpty(email)) {
                email = userModel.getEmail();
            }
        } if (name.length() < 3) {
            utilityClass.enableEditTextError(dialog_nameTIL, "Name should contain minimum '3' characters");
            utilityClass.animateView(dialog_nameTIL);
        } if (number.length() < 11) {
            utilityClass.enableEditTextError(dialog_numberTIL, "Number should contain '11' digits");
            utilityClass.animateView(dialog_numberTIL);
        } if (!(number.charAt(0) + "" + number.charAt(1)).equalsIgnoreCase("03")) {
            utilityClass.enableEditTextError(dialog_numberTIL, "Number should start from '03'");
            utilityClass.animateView(dialog_numberTIL);
        } if (!utilityClass.isEmailAddressValid(email)) {
            utilityClass.enableEditTextError(dialog_emailTIL, "Invalid email address");
            utilityClass.animateView(dialog_emailTIL);
        } if (!dialog_nameTIL.isErrorEnabled() && !dialog_numberTIL.isErrorEnabled() && !dialog_emailTIL.isErrorEnabled()) {
            checkForDuplication(name, number, email);
        }
    }

    private void checkForDuplication(String name, String number, String email) {
        progressDialog.show();
        for (UserModel model : allUserModelList) {
            if (number.equals(model.getNumber())) {
                utilityClass.enableEditTextError(dialog_numberTIL, "Number already in use.");
                utilityClass.animateView(dialog_numberTIL);
            } if (email.equals(model.getEmail())) {
                utilityClass.enableEditTextError(dialog_emailTIL, "Email address already in use.");
                utilityClass.animateView(dialog_emailTIL);
            }
        }
        if (!dialog_numberTIL.isErrorEnabled() && !dialog_emailTIL.isErrorEnabled()) {
            if (userModel.getName().equals(name) &&
                userModel.getNumber().equals(number) &&
                userModel.getEmail().equals(email)) {
                Toast.makeText(activity, "No new data to update.", Toast.LENGTH_SHORT).show();
            } else {
                newUserModel = new UserModel(
                        name,
                        number,
                        email
                );
                Intent intent = new Intent(activity, OtpActivity.class);
                intent.putExtra("activityName", TAG);
                intent.putExtra("oldNumber", this.number);
                intent.putExtra("userModel", newUserModel);
                startActivityForResult(intent, 1);
                if (!this.number.equals(number)) {
                    Toast.makeText(activity, "Code has been sent to your new number.", Toast.LENGTH_LONG).show();
                }
            }
        }
        progressDialog.dismiss();
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1) {
            if(resultCode == RESULT_OK) {
                editProfileDialog.dismiss();
                updateNumberInSharedPreference();
            }
        }
    }

    private void updateNumberInSharedPreference() {
        Gson gson = new Gson();
        String userJson = gson.toJson(newUserModel);
        SharedPreferences.Editor editor = getSharedPreferences("userDetails", MODE_PRIVATE).edit();
        editor.putString("userJson", userJson);
        editor.apply();
        editor.commit();
        number = newUserModel.getNumber();
        showData();
    }
}

