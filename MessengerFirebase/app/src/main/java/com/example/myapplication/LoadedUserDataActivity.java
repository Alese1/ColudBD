package com.example.myapplication;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class LoadedUserDataActivity extends AppCompatActivity {

    private static final long LOADING_DELAY = 3000L;

    MediaPlayer mPlayer;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private String profileId;
    private boolean navigated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loaded_user_data);
        profileId = getIntent().getStringExtra("profileId");
        if (profileId == null) {
            profileId = UserStaticInfo.profileId;
        }
        Init();
        LoadUserData();
    }

    private void Init() {
        mPlayer = MediaPlayer.create(this, R.raw.noise);
        //устанавливаем громкость
        if (mPlayer != null) {
            mPlayer.setVolume(0.2f, 0.2f);
            mPlayer.setLooping(true);
            mPlayer.start();
        }
    }

    private void LoadUserData() {
        if (profileId == null || profileId.isEmpty()) {
            GoToMain();
            return;
        }
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        database.getReference(UserStaticInfo.USERS_PROFILE_INFO).child(profileId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            String name = valueToString(snapshot.child(UserStaticInfo.NAME).getValue());
                            String state = valueToString(snapshot.child(UserStaticInfo.STATE).getValue());
                            int age = valueToInt(snapshot.child(UserStaticInfo.AGE).getValue(), 0);
                            int stateSignal = valueToInt(snapshot.child(UserStaticInfo.STATE_SIGNAL).getValue(), 1);

                            User user = new User(name, state, age, stateSignal);
                            user.setId(profileId);
                            UserStaticInfo.addOrUpdateUser(user);
                            UserStaticInfo.activeUser = user;
                        }
                        GoToMain();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        GoToMain();
                    }
                });
    }

    private String valueToString(Object value) {
        return value == null ? "" : value.toString();
    }

    private int valueToInt(Object value, int defaultValue) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return Transform.parseIntOrDefault(valueToString(value), defaultValue);
    }

    private void GoToMain() {
        if (navigated) {
            return;
        }
        navigated = true;
        handler.postDelayed(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            startActivity(new Intent(LoadedUserDataActivity.this, MainActivity.class));
            finish();
        }, LOADING_DELAY);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (mPlayer != null) {
            try {
                mPlayer.start();
            } catch (IllegalStateException e) {
                mPlayer.release();
                Init();
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mPlayer != null && mPlayer.isPlaying()) {
            mPlayer.pause();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
        if (mPlayer != null) {
            if (mPlayer.isPlaying()) {
                mPlayer.stop();
            }
            mPlayer.release();
            mPlayer = null;
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        if (mPlayer != null && mPlayer.isPlaying()) {
            mPlayer.stop();
        }
    }
}
