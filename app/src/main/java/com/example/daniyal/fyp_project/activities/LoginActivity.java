package com.example.daniyal.fyp_project.activities;

import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.daniyal.fyp_project.R;
import com.example.daniyal.fyp_project.classes.UtilityClass;
import com.example.daniyal.fyp_project.models.UserModel;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.List;

public class LoginActivity extends AppCompatActivity implements View.OnClickListener{

    private static final String TAG = "LoginActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    private List<UserModel> userModelList;
    // UI controls
    private AlertDialog progressDialog;
    private TextInputLayout numberTIL;
    private AppCompatEditText numberET;
    private AppCompatButton loginBN;
    private AppCompatTextView signupTV;
    private AppCompatImageView backgroundIV;
    // Firebase variable
    private FirebaseFirestore firebaseDB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        bindControls();
        bindListeners();
        setUpProgressBar();
        setUpETTextWatcher();
    }
    private void bindControls() {
        activity = LoginActivity.this;
        utilityClass = new UtilityClass(activity);
        // Firebase variable
        firebaseDB = FirebaseFirestore.getInstance();
        // UI controls
        numberET = findViewById(R.id.numberET);
        loginBN = findViewById(R.id.loginBN);
        numberTIL = findViewById(R.id.numberTIL);
        signupTV = findViewById(R.id.signupTV);
        backgroundIV = findViewById(R.id.backgroundIV);

        Glide.with(activity).load(R.drawable.app_background).into(backgroundIV);
    }
    private void bindListeners() {
        loginBN.setOnClickListener(this);
        signupTV.setOnClickListener(this);
    }

    private void setUpProgressBar() {
        progressDialog =  utilityClass.initializeProgressBar();
    }

    private void setUpETTextWatcher() {
        numberET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String number = numberET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(number)) {
                    utilityClass.disableEditTextError(numberTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    @Override
    public void onClick(View v) {
        if (v == loginBN) {
            validateFields();
        } else if (v == signupTV)        {
            Intent intent = new Intent(activity, SignUpActivity.class);
            startActivity(intent);
        }
    }

    private void validateFields() {
        String number = numberET.getText().toString().trim();
        if (utilityClass.checkIsNullOrEmpty(number)) {
            utilityClass.enableEditTextError(numberTIL, "Field can not be empty");
            utilityClass.animateView(numberTIL);
        } else if (number.length() < 11) {
            utilityClass.enableEditTextError(numberTIL, "Number should contain '11' digits");
            utilityClass.animateView(numberTIL);
        } else if (!(number.charAt(0) + "" + number.charAt(1)).equalsIgnoreCase("03")) {
            utilityClass.enableEditTextError(numberTIL, "Number should start from '03'");
            utilityClass.animateView(numberTIL);
        } else if (!numberTIL.isErrorEnabled()) {
            checkIFUserExist(number);
        }
    }

    private void checkIFUserExist(final String number) {
        progressDialog.show();
        Query getDriver = firebaseDB.collection("Users").whereEqualTo("number", number);
        getDriver.get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            for (DocumentSnapshot documentSnapshot : task.getResult()) {
                                String num = documentSnapshot.getString("number");
                                UserModel userModel = documentSnapshot.toObject(UserModel.class);
                                if (num.equals(number)) {
                                    Intent intent = new Intent(activity, OtpActivity.class);
                                    intent.putExtra("activityName", TAG);
                                    intent.putExtra("userModel", userModel);
                                    startActivity(intent);
                                }
                            }
                        }

                        if (task.getResult().size() == 0) {
                            Toast.makeText(activity, "Number does not exist. Signup", Toast.LENGTH_SHORT).show();
                            utilityClass.enableEditTextError(numberTIL, "Number does not exist. Signup");
                            utilityClass.animateView(numberTIL);
                        }
                        progressDialog.dismiss();
                    }
                });
    }
    
    @Override
    public void onBackPressed() {
        showExitDialog();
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

}


