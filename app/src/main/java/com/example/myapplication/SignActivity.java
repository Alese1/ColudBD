package com.example.myapplication;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.TabHost;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class SignActivity extends AppCompatActivity {

    private static final String APP_PREFERENCES = "mysettings";
    private static final String LOGIN = "login";
    private static final String PASSWORD = "password";

    private EditText LoginTextView, PasswordTextView;
    private EditText NewLoginTextView, NewPasswordTextView, NewAgeTextView, NewNameTextView, NewStateTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign);
        Init();
        CheckSignInInfo(); // Проверка сохраненной сессии
    }

    private void Init() {
        // Настройка вкладок
        TabHost tabHost = findViewById(R.id.tabHost);
        tabHost.setup();

        TabHost.TabSpec tabSpec = tabHost.newTabSpec("tag1");
        tabSpec.setContent(R.id.tabSignIn);
        tabSpec.setIndicator("Вход");
        tabHost.addTab(tabSpec);

        tabSpec = tabHost.newTabSpec("tag2");
        tabSpec.setContent(R.id.tabSignUp);
        tabSpec.setIndicator("Регистрация");
        tabHost.addTab(tabSpec);
        tabHost.setCurrentTab(0);

        // Инициализация полей
        LoginTextView = findViewById(R.id.LoginTextView);
        PasswordTextView = findViewById(R.id.PasswordTextView);
        NewLoginTextView = findViewById(R.id.NewLoginTextView);
        NewPasswordTextView = findViewById(R.id.NewPasswordTextView);
        NewNameTextView = findViewById(R.id.NewNameTextView);
        NewAgeTextView = findViewById(R.id.NewAgeTextView);
        NewStateTextView = findViewById(R.id.NewStateTextView);
    }

    // --- ПРОВЕРКА СЕССИИ (ПЗ 17_4) ---
    private void CheckSignInInfo() {
        SharedPreferences sp = getSharedPreferences(APP_PREFERENCES, Context.MODE_PRIVATE);
        String login = sp.getString(LOGIN, "");
        String password = sp.getString(PASSWORD, "");
        LoginTextView.setText(login);
        PasswordTextView.setText(password);
        if (!login.isEmpty()) {
            SignIn(); // Если данные есть, пробуем войти
        }
    }

    // --- АНИМАЦИЯ ОШИБКИ (ПЗ 17_3) ---
    private boolean EditTextNoNullWithAnimation(EditText editText) {
        boolean isNotNull = StringNull(editText.getText().toString());
        if (!isNotNull) {
            Animation animation = AnimationUtils.loadAnimation(this, R.anim.error_edit);
            editText.startAnimation(animation);
        }
        return isNotNull;
    }

    private boolean StringNull(String text) {
        return text != null && !text.trim().isEmpty();
    }

    // --- ВХОД (ПЗ 17_6) ---
    public void SignIn(View view) {
        SignIn();
    }

    public void SignIn() {
        // Используем оператор & чтобы анимировать ВСЕ пустые поля
        if (EditTextNoNullWithAnimation(LoginTextView) & EditTextNoNullWithAnimation(PasswordTextView)) {
            String login = LoginTextView.getText().toString();
            String password = PasswordTextView.getText().toString();
            FirebaseDatabase database = FirebaseDatabase.getInstance();
            DatabaseReference myRef = database.getReference(UserStaticInfo.USERS_SIGN_IN_INFO);

            myRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    Object value = dataSnapshot.child(login).child(UserStaticInfo.PASSWORD).getValue();
                    if (value != null && value.toString().equals(password)) {
                        // Сохраняем данные для автовхода
                        SharedPreferences sp = getSharedPreferences(APP_PREFERENCES, Context.MODE_PRIVATE);
                        SharedPreferences.Editor editor = sp.edit();
                        editor.putString(LOGIN, login);
                        editor.putString(PASSWORD, password);
                        editor.apply();

                        // Переход на экран загрузки
                        goNext(dataSnapshot.child(login).child(UserStaticInfo.PROFILE_ID).getValue().toString());
                    } else {
                        CantSignIn();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                }
            });
        }
    }

    // --- РЕГИСТРАЦИЯ С ПРОВЕРКОЙ (ПЗ 17_3) ---
    public void SignUp(View view) {
        // Проверяем на пустоту все поля регистрации
        if (EditTextNoNullWithAnimation(NewLoginTextView) & EditTextNoNullWithAnimation(NewPasswordTextView) &
                EditTextNoNullWithAnimation(NewNameTextView) & EditTextNoNullWithAnimation(NewStateTextView)) {

            String login = NewLoginTextView.getText().toString();
            FirebaseDatabase database = FirebaseDatabase.getInstance();
            DatabaseReference myRef = database.getReference(UserStaticInfo.USERS_SIGN_IN_INFO).child(login);

            myRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    if (!dataSnapshot.child(UserStaticInfo.PASSWORD).exists()) {
                        // Пользователь не существует -> регистрируем
                        FirebaseDatabase db = FirebaseDatabase.getInstance();
                        String id = db.getReference(UserStaticInfo.USERS_PROFILE_INFO).push().getKey();

                        db.getReference(UserStaticInfo.USERS_SIGN_IN_INFO).child(login).child(UserStaticInfo.PASSWORD).setValue(NewPasswordTextView.getText().toString());
                        db.getReference(UserStaticInfo.USERS_SIGN_IN_INFO).child(login).child(UserStaticInfo.PROFILE_ID).setValue(id);

                        db.getReference(UserStaticInfo.USERS_PROFILE_INFO).child(id).child(UserStaticInfo.AGE).setValue(Integer.parseInt(NewAgeTextView.getText().toString()));
                        db.getReference(UserStaticInfo.USERS_PROFILE_INFO).child(id).child(UserStaticInfo.NAME).setValue(NewNameTextView.getText().toString());
                        db.getReference(UserStaticInfo.USERS_PROFILE_INFO).child(id).child(UserStaticInfo.STATE).setValue(NewStateTextView.getText().toString());

                        goNext(id);
                    } else {
                        Toast.makeText(SignActivity.this, R.string.UserExistMessage, Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                }
            });
        }
    }

    private void goNext(String profileId) {
        UserStaticInfo.profileId = profileId;
        Intent intent = new Intent(SignActivity.this, LoadedUserDataActivity.class);
        startActivity(intent);
        finish();
    }

    private void CantSignIn() {
        Toast.makeText(this, R.string.CantSignInMessage, Toast.LENGTH_SHORT).show();
    }
}