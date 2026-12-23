package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.TabHost;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class SignActivity extends AppCompatActivity {

    private EditText LoginTextView, PasswordTextView;
    private EditText NewLoginTextView, NewPasswordTextView, NewAgeTextView, NewNameTextView, NewStateTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign);
        Init();
        CheckSignInInfo();
    }

    private void Init() {
        LoginTextView = findViewById(R.id.LoginTextView);
        PasswordTextView = findViewById(R.id.PasswordTextView);
        NewLoginTextView = findViewById(R.id.NewLoginTextView);
        NewPasswordTextView = findViewById(R.id.NewPasswordTextView);
        NewAgeTextView = findViewById(R.id.NewAgeTextView);
        NewNameTextView = findViewById(R.id.NewNameTextView);
        NewStateTextView = findViewById(R.id.NewStateTextView);

        TabHost tabHost = findViewById(R.id.tabHost);
        tabHost.setup();

        TabHost.TabSpec signInTab = tabHost.newTabSpec("signIn");
        signInTab.setIndicator(getString(R.string.signIn));
        signInTab.setContent(R.id.tabSignIn);
        tabHost.addTab(signInTab);

        TabHost.TabSpec signUpTab = tabHost.newTabSpec("signUp");
        signUpTab.setIndicator(getString(R.string.signUp));
        signUpTab.setContent(R.id.tabSignUp);
        tabHost.addTab(signUpTab);
    }

    /**
     * Проверяет наличие сохранённой информации в файле настроек
     * и устанавливает её в поля ввода, после чего входит в систему.
     */
    private void CheckSignInInfo() {
        SharedPreferences mySharedPreferences = getSharedPreferences(Transform.APP_PREFERENCES, Context.MODE_PRIVATE);
        String savedLogin = mySharedPreferences.getString(Transform.LOGIN, "");
        String savedPassword = mySharedPreferences.getString(Transform.PASSWORD, "");
        if (!savedLogin.isEmpty() && !savedPassword.isEmpty()) {
            LoginTextView.setText(savedLogin);
            PasswordTextView.setText(savedPassword);
            SignIn();
        }
    }

    private String getLogin() {
        return LoginTextView.getText().toString().trim();
    }

    private String getPassword() {
        return PasswordTextView.getText().toString();
    }

    private String getNewLogin() {
        return NewLoginTextView.getText().toString().trim();
    }

    private String getNewPassword() {
        return NewPasswordTextView.getText().toString();
    }

    private int getNewAge() {
        try {
            return Transform.parseIntOrDefault(NewAgeTextView.getText().toString(), 0);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String getNewName() {
        return NewNameTextView.getText().toString().trim();
    }

    private String getNewState() {
        return NewStateTextView.getText().toString().trim();
    }

    private boolean StringNull(String text) {
        return text != null && !text.trim().isEmpty();
    }

    private boolean EditTextNoNullWithAnimation(EditText editText) {
        if (StringNull(editText.getText().toString())) {
            return true;
        }
        editText.startAnimation(AnimationUtils.loadAnimation(this, R.anim.empty_field_animation));
        editText.setError(getString(R.string.NullParametersMessage));
        return false;
    }

    private void Vibrate() {
        Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator == null || !vibrator.hasVibrator()) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            vibrator.vibrate(200);
        }
    }

    public void SignIn(View view) {
        SignIn();
    }

    public void SignIn() {
        boolean noNull = EditTextNoNullWithAnimation(LoginTextView)
                & EditTextNoNullWithAnimation(PasswordTextView);
        if (!noNull) {
            Vibrate();
            Toast.makeText(this, R.string.NullParametersMessage, Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference myRef = database.getReference(UserStaticInfo.USERS_SIGN_IN_INFO);
        myRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                String login = getLogin();
                Object value = dataSnapshot.child(login).child(UserStaticInfo.PASSWORD).getValue();
                if (value != null) {
                    if (value.toString().equals(getPassword())) {
                        Object profileIdValue = dataSnapshot.child(login).child(UserStaticInfo.PROFILE_ID).getValue();
                        if (profileIdValue != null) {
                            goNext(profileIdValue.toString());
                        } else {
                            CantSignIn();
                        }
                    } else {
                        CantSignIn();
                    }
                } else {
                    CantSignIn();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                showDbError();
            }
        });
    }

    public void SignUp(View view) {
        boolean noNull = EditTextNoNullWithAnimation(NewLoginTextView)
                & EditTextNoNullWithAnimation(NewPasswordTextView)
                & EditTextNoNullWithAnimation(NewNameTextView)
                & EditTextNoNullWithAnimation(NewAgeTextView)
                & EditTextNoNullWithAnimation(NewStateTextView);
        if (!noNull) {
            Vibrate();
            Toast.makeText(this, R.string.NullParametersMessage, Toast.LENGTH_SHORT).show();
            return;
        }

        final String login = getNewLogin();
        FirebaseDatabase database1 = FirebaseDatabase.getInstance();
        DatabaseReference myRef = database1.getReference(UserStaticInfo.USERS_SIGN_IN_INFO).child(login);
        myRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (!dataSnapshot.child(UserStaticInfo.PASSWORD).exists()) {
                    FirebaseDatabase database = FirebaseDatabase.getInstance();
                    String id = database.getReference(UserStaticInfo.USERS_PROFILE_INFO).push().getKey();
                    if (id == null) {
                        showDbError();
                        return;
                    }
                    database.getReference(UserStaticInfo.USERS_SIGN_IN_INFO).child(login).child(UserStaticInfo.PASSWORD).setValue(getNewPassword());
                    database.getReference(UserStaticInfo.USERS_SIGN_IN_INFO).child(login).child(UserStaticInfo.PROFILE_ID).setValue(id);
                    database.getReference(UserStaticInfo.USERS_PROFILE_INFO).child(id).child(UserStaticInfo.AGE).setValue(getNewAge());
                    database.getReference(UserStaticInfo.USERS_PROFILE_INFO).child(id).child(UserStaticInfo.NAME).setValue(getNewName());
                    database.getReference(UserStaticInfo.USERS_PROFILE_INFO).child(id).child(UserStaticInfo.STATE).setValue(getNewState());
                    database.getReference(UserStaticInfo.USERS_PROFILE_INFO).child(id).child(UserStaticInfo.STATE_SIGNAL).setValue(1);

                    User newUser = new User(getNewName(), getNewState(), getNewAge(), 1);
                    newUser.setId(id);
                    UserStaticInfo.addOrUpdateUser(newUser);

                    goNextAfterSignUp(id, login, getNewPassword());
                } else {
                    Toast.makeText(SignActivity.this,
                            getResources().getText(R.string.UserExistMessage),
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                showDbError();
            }
        });
    }

    private void goNext(String profileId) {
        UserStaticInfo.profileId = profileId;
        Transform.saveUser(this, getLogin(), getPassword());
        openLoadedUserData(profileId);
    }

    private void goNextAfterSignUp(String profileId, String login, String password) {
        UserStaticInfo.profileId = profileId;
        Transform.saveUser(this, login, password);
        openLoadedUserData(profileId);
    }

    private void openLoadedUserData(String profileId) {
        Intent intent = new Intent(SignActivity.this, LoadedUserDataActivity.class);
        intent.putExtra("profileId", profileId);
        startActivity(intent);
        finish();
    }

    private void CantSignIn() {
        Toast.makeText(SignActivity.this,
                R.string.CantSignInMessage,
                Toast.LENGTH_SHORT).show();
    }

    private void showDbError() {
        Toast.makeText(SignActivity.this, R.string.DbAccessError, Toast.LENGTH_LONG).show();
    }
}
