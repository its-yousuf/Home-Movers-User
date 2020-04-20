package com.example.daniyal.fyp_project.activities;

import android.app.Activity;
import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.chaos.view.PinView;
import com.example.daniyal.fyp_project.R;
import com.example.daniyal.fyp_project.classes.UtilityClass;
import com.example.daniyal.fyp_project.models.UserModel;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.TaskExecutors;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;
import com.google.gson.Gson;

import java.util.concurrent.TimeUnit;

public class OtpActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String TAG = "OtpActivity";
    private static final String LoginTAG = "LoginActivity";
    private static final String SignUpTAG = "SignUpActivity";
    private static final String ProfileTAG = "ProfileActivity";
    private AlertDialog progressDialog;
    private Activity activity;
    private Snackbar resendCodeSB;
    // UI controls
    private PinView codePV;
    private RelativeLayout mainRL;
    private FloatingActionButton backFAB;
    private UtilityClass utilityClass;
    private ImageView backgroundIV;
    // Firebase variables
    private String firebaseVerifId;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firebaseDB;
    // Driver info variables
    private String activityName, oldNumber;
    private UserModel userModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp);

        getValuesOnStart();
        bindControls();
        bindListeners();
        setUpPVTextWatcher();
        setUpProgressBar();
        sendVerificationCode("+92" + userModel.getNumber().substring(1));
    }

    private void getValuesOnStart() {
        Bundle bundle = getIntent().getExtras();
        if (bundle != null) {
            activityName = bundle.getString("activityName", null);
            userModel = (UserModel) bundle.getSerializable("userModel");
            if (activityName.equalsIgnoreCase(ProfileTAG)) {
                oldNumber = bundle.getString("oldNumber", null);
            }
        }
//        activityName = getIntent().getExtras().getString("activityName", null);
//        number = getIntent().getExtras().getString("number", null);
//        if (activityName.equalsIgnoreCase(SignUpTAG)|| activityName.equalsIgnoreCase(ProfileTAG)) {
//            userModel = new UserModel(
//                    getIntent().getExtras().getString("name", null),
//                    number,
//                    getIntent().getExtras().getString("email", null)
//            );
//        } if (activityName.equalsIgnoreCase(ProfileTAG)) {
//            oldNumber = getIntent().getExtras().getString("oldNumber", null);
//        }
    }

    private void bindControls() {
        activity = OtpActivity.this;
        utilityClass = new UtilityClass(activity);
        // Firebase variables
        firebaseDB = FirebaseFirestore.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();
        // UI controls
        backgroundIV = findViewById(R.id.backgroundIV);
        backFAB = findViewById(R.id.backFAB);
        codePV = findViewById(R.id.otpCodePV);
        mainRL = findViewById(R.id.mainRL);

        Glide.with(activity).load(R.drawable.app_background).into(backgroundIV);
    }

    private void bindListeners() {
        backFAB.setOnClickListener(this);
    }

    private void setUpPVTextWatcher() {
        codePV.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(final Editable editable) {
                if (editable.length() == 6) {
                    utilityClass.hideSoftKeyboard();
                    verifyCode(editable.toString());
                }
            }
        });
    }

    private void setUpProgressBar() {
        progressDialog =  utilityClass.initializeProgressBar();
    }

    private void verifyCode(String code){
        try {
            progressDialog.show();
            PhoneAuthCredential credential = PhoneAuthProvider.getCredential(firebaseVerifId, code);
            signInWithCredential(credential);
        } catch (Exception e){
            Log.e(TAG, "verifyCode: " + e);
            Toast.makeText(activity, "Invalid Code", Toast.LENGTH_SHORT).show();
            progressDialog.dismiss();
        }
    }

    private void signInWithCredential(PhoneAuthCredential credential) {
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            if (activityName.equalsIgnoreCase(LoginTAG)) {
                                Gson gson = new Gson();
                                String userJson = gson.toJson(userModel);
                                SharedPreferences.Editor editor = getSharedPreferences("userDetails", MODE_PRIVATE).edit();
                                editor.putString("userJson", userJson);
                                editor.apply();
                                editor.commit();
                                finishAffinity();
                                startActivity(new Intent(activity, DashboardActivity.class));
                                progressDialog.dismiss();
                            } else if (activityName.equalsIgnoreCase(SignUpTAG)) {
                                saveUser();
                            } else if (activityName.equalsIgnoreCase(ProfileTAG)) {
                                updateDriver();
                            }
//                            SharedPreferences.Editor editor = getSharedPreferences("userDetails", MODE_PRIVATE).edit();
//                            editor.putString("Name", name);
//                            editor.putString("Contact", number);
//                            editor.putString("Email", email);
//                            editor.apply();
//                            editor.commit();
//                            finish();
//                            Intent intent = new Intent(activity, DashboardActivity.class);
//                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
//                            startActivity(intent);
                        } else {
                            Toast.makeText(activity, task.getException().getMessage(), Toast.LENGTH_LONG).show();
                            Log.e(TAG, "signInWithCredential: onComplete: " + task.getException());
                        }
                    }

                });
    }

    private void saveUser() {
        firebaseDB.collection("Users")
                .add(userModel)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference documentReference) {
                        Toast.makeText(activity, "Account created successfully. Login to continue.", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent();
                        intent.putExtra("action", "ok");
                        setResult(RESULT_OK, intent);
                        finish();
                        progressDialog.dismiss();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "saveUser: onFailure: " + e);
                        Toast.makeText(activity, "" + e.getMessage(), Toast.LENGTH_SHORT).show();
                        progressDialog.dismiss();
                    }
                });
    }

    private void updateDriver() {
        firebaseDB.collection("Users").whereEqualTo("number", oldNumber)
                .get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                if (task.isSuccessful()) {
                    for (QueryDocumentSnapshot document : task.getResult()) {
                        firebaseDB.collection("Users").document(document.getId())
                                .set(userModel, SetOptions.merge())
                                .addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void aVoid) {
                                        Toast.makeText(activity, "Your profile has been updated.", Toast.LENGTH_SHORT).show();
                                        Intent intent = new Intent();
                                        intent.putExtra("action", "ok");
                                        setResult(RESULT_OK, intent);
                                        finish();
                                        progressDialog.dismiss();
                                    }
                                });
                    }
                }
            }
        });
    }


    private void sendVerificationCode(final String number) {
        PhoneAuthProvider.getInstance().verifyPhoneNumber(
                number, 60,
                TimeUnit.SECONDS,
                TaskExecutors.MAIN_THREAD,
                mCallBack
        );
        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                showResendCodeSnackBar(number);
            }
        }, 30000);
    }

    private void showResendCodeSnackBar(final String number) {
        resendCodeSB = Snackbar.make(mainRL, "Resend Code", Snackbar.LENGTH_INDEFINITE);
        resendCodeSB.setAction("SEND", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendVerificationCode(number);
            }
        });
        resendCodeSB.show();
    }

    private PhoneAuthProvider.OnVerificationStateChangedCallbacks
            mCallBack = new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

        @Override
        public void onCodeSent(String s, PhoneAuthProvider.ForceResendingToken forceResendingToken) {
            super.onCodeSent(s, forceResendingToken);
            firebaseVerifId = s;
        }

        @Override
        public void onVerificationCompleted(PhoneAuthCredential phoneAuthCredential) {
            String code = phoneAuthCredential.getSmsCode();
            if (code != null){
                verifyCode(code);
            }
        }

        @Override
        public void onVerificationFailed(FirebaseException e) {
            Toast.makeText(activity, e.getMessage(), Toast.LENGTH_LONG).show();
            Log.e(TAG, "onComplete: " + e);
        }
    };

    @Override
    public void onClick(View v) {
        if (v == backFAB) {
            onBackPressed();
        }
    }
}