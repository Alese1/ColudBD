package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    // Переменные панели
    private static FrameLayout UserPanel;
    private static TextView NameTextView, StateTextView, AgeTextView;
    public static ListView listView;

    // Переменные адаптера и позиции
    public static UserAdapter userListAdapter;
    public int positionActiveUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        new UserStaticInfo(); // Инициализация списка
        Init();
    }

    private void Init() {
        UserPanel = findViewById(R.id.userPanel);
        NameTextView = findViewById(R.id.NameTextView);
        StateTextView = findViewById(R.id.StateTextView);
        AgeTextView = findViewById(R.id.AgeTextView);
        listView = findViewById(R.id.listView);

        userListAdapter = new UserAdapter(this, UserStaticInfo.users);
        listView.setAdapter(userListAdapter);
    }

    // Заполнение панели
    public static void InitPanel(User item) {
        NameTextView.setText(item.getName());
        StateTextView.setText(item.getState());
        AgeTextView.setText(String.valueOf(item.getAge()));
    }

    // Видимость панели
    public void UserVisibility(boolean visible) {
        UserPanel.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    // Кнопка "Назад"
    public void BackToList(View view) {
        UserVisibility(false);
    }

    // Переход на редактирование
    public void EditUser(View view) {
        Intent intent = new Intent(this, UserActivity.class);
        intent.putExtra("user_position", positionActiveUser);
        startActivity(intent);
    }

    // Обновление после редактирования
    public static void UpdateListAndUserPanel(User user) {
        userListAdapter.notifyDataSetChanged();
        InitPanel(user);
    }
}