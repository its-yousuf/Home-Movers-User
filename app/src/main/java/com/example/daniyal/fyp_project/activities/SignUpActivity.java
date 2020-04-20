package com.example.daniyal.fyp_project.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import android.app.Activity;
import android.content.Intent;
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
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

public class SignUpActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String TAG = "SignUpActivity";
    private Activity activity;
    private UtilityClass utilityClass;
    // UI controls
    private AppCompatEditText nameET, numberET, emailET;
    private TextInputLayout nameTIL, numberTIL, emailTIL;
    private AppCompatTextView loginTV;
    private AppCompatButton signupBN;
    private AppCompatImageView backgroundIV;
    private FloatingActionButton backFAB;
    private AlertDialog progressDialog;
    // Firebase variable
    private FirebaseFirestore firebaseDB;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        bindControls();
        bindListeners();
        setUpProgressBar();
        setUpETTextWatcher();
    }

    private void bindControls() {
        activity = SignUpActivity.this;
        utilityClass = new UtilityClass(activity);
        // Firebase variable
        firebaseDB = FirebaseFirestore.getInstance();
        // UI controls
        nameET = findViewById(R.id.nameET);
        numberET = findViewById(R.id.numberET);
        emailET = findViewById(R.id.emailET);
        signupBN = findViewById(R.id.signupBN);
        emailTIL = findViewById(R.id.emailTIL);
        nameTIL = findViewById(R.id.nameTIL);
        numberTIL = findViewById(R.id.numberTIL);
        loginTV = findViewById(R.id.loginTV);
        backgroundIV = findViewById(R.id.backgroundIV);
        backFAB = findViewById(R.id.backFAB);

        Glide.with(activity).load(R.drawable.app_background).into(backgroundIV);
    }

    private void bindListeners() {
        signupBN.setOnClickListener(this);
        signupBN.setOnClickListener(this);
        loginTV.setOnClickListener(this);
        backFAB.setOnClickListener(this);
    }

    private void setUpProgressBar() {
        progressDialog =  utilityClass.initializeProgressBar();
    }

    private void setUpETTextWatcher() {
        nameET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String name = nameET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(name)) {
                    utilityClass.disableEditTextError(nameTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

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

        emailET.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String email = emailET.getText().toString().trim();
                if (!utilityClass.checkIsNullOrEmpty(email)) {
                    utilityClass.disableEditTextError(emailTIL);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }


    @Override
    public void onClick(View v) {
        if (v== signupBN){
            validateFields();
        } else if (v == loginTV) {
            Intent intent = new Intent(SignUpActivity.this, LoginActivity.class);
            startActivity(intent);
        } else if (v == backFAB) {
            onBackPressed();
        }
    }

    private void validateFields() {
        String name = nameET.getText().toString().trim();
        String number = numberET.getText().toString().trim();
        String email = emailET.getText().toString().trim();
        if (utilityClass.checkIsNullOrEmpty(name) || utilityClass.checkIsNullOrEmpty(number) || utilityClass.checkIsNullOrEmpty(email)) {
            if (utilityClass.checkIsNullOrEmpty(name)) {
                utilityClass.enableEditTextError(nameTIL, "Field can not be empty");
                utilityClass.animateView(nameTIL);
            } if (utilityClass.checkIsNullOrEmpty(number)) {
                utilityClass.enableEditTextError(numberTIL, "Field can not be empty");
                utilityClass.animateView(numberTIL);
            } if (utilityClass.checkIsNullOrEmpty(email)) {
                utilityClass.enableEditTextError(emailTIL, "Field can not be empty");
                utilityClass.animateView(emailTIL);
            }
        } else if (name.length() < 3) {
            utilityClass.enableEditTextError(nameTIL, "Name should contain minimum '3' characters");
            utilityClass.animateView(nameTIL);
        } else if (number.length() < 11) {
            utilityClass.enableEditTextError(numberTIL, "Number should contain '11' digits");
            utilityClass.animateView(numberTIL);
        } else if (!(number.charAt(0) + "" + number.charAt(1)).equalsIgnoreCase("03")) {
            utilityClass.enableEditTextError(numberTIL, "Number should start from '03'");
            utilityClass.animateView(numberTIL);
        } else if (!utilityClass.isEmailAddressValid(email)) {
            utilityClass.enableEditTextError(emailTIL, "Invalid email address");
            utilityClass.animateView(emailTIL);
        } else if (!nameTIL.isErrorEnabled() && !numberTIL.isErrorEnabled() && !emailTIL.isErrorEnabled()) {
            checkForDuplication(name, number, email);
        }
    }

    private void checkForDuplication(final String name, final String number, final String email) {
        progressDialog.show();
        final CollectionReference usersRef = firebaseDB.collection("Users");
        Query query = usersRef.whereEqualTo("number", number);
        query.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                if (task.isSuccessful()) {
                    for (DocumentSnapshot documentSnapshot : task.getResult()) {
                        String fbNumber = documentSnapshot.getString("number");
                        if (fbNumber.equals(number)) {
                            progressDialog.dismiss();
                            Toast.makeText(activity, "Number already in use", Toast.LENGTH_SHORT).show();
                            utilityClass.enableEditTextError(numberTIL, "Number already in use.");
                            utilityClass.animateView(numberTIL);
                        }
                    }
                }

                if(task.getResult().size() == 0 ){
                    Query query = usersRef.whereEqualTo("email", email);
                    query.get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                        @Override
                        public void onComplete(@NonNull Task<QuerySnapshot> task) {
                            if (task.isSuccessful()) {
                                for(DocumentSnapshot documentSnapshot : task.getResult()){
                                    String fbEmail = documentSnapshot.getString("email");
                                    if(fbEmail.equals(email)) {
                                        progressDialog.dismiss();
                                        Toast.makeText(activity, "Email address already in use", Toast.LENGTH_SHORT).show();
                                        utilityClass.enableEditTextError(emailTIL, "Email address already in use.");
                                        utilityClass.animateView(emailTIL);
                                    }
                                }
                            }

                            if (task.getResult().size() == 0 ) {
                                UserModel userModel = new UserModel(
                                        name,
                                        number,
                                        email
                                );
                                Intent intent = new Intent(activity, OtpActivity.class);
                                intent.putExtra("activityName", TAG);
                                intent.putExtra("userModel", userModel);
                                startActivityForResult(intent, 1);
                            }
                        }
                    });
                }
            }
        });
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1) {
            if(resultCode == RESULT_OK) {
                startActivity(new Intent(activity, LoginActivity.class));
            }
        }
    }
}
