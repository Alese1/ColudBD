package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.List;
import java.util.Objects;

public class MainActivity extends AppCompatActivity {

    private ListView listView;
    private FrameLayout userPanel;

    private List<User> userList;
    private UserListAdapter userListAdapter;
    private int positionActiveUser = -1;

    private DatabaseReference profilesRef;
    private ValueEventListener profilesListener;

    private static MainActivity mainActivity;
    private static TextView NameTextView, StateTextView, AgeTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Init();
    }

    private void Init() {
        mainActivity = this;

        listView = findViewById(R.id.listView);
        userPanel = findViewById(R.id.userPanel);
        NameTextView = findViewById(R.id.NameTextView);
        StateTextView = findViewById(R.id.StateTextView);
        AgeTextView = findViewById(R.id.AgeTextView);

        userList = UserStaticInfo.userList;
        userListAdapter = new UserListAdapter();
        listView.setAdapter(userListAdapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            positionActiveUser = position;
            InitPanel(userList.get(position));
            UserVisibility();
        });

        StartProfilesListener();
    }

    /**
     * Слушает изменения профилей в Firebase и обновляет список без перезапуска:
     * ручная смена статуса (StateSignal) сразу отображается у всех пользователей.
     */
    private void StartProfilesListener() {
        profilesRef = FirebaseDatabase.getInstance().getReference(UserStaticInfo.USERS_PROFILE_INFO);
        profilesListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean changed = false;
                for (DataSnapshot child : snapshot.getChildren()) {
                    String id = child.getKey();
                    if (id == null) {
                        continue;
                    }
                    String name = valueToString(child.child(UserStaticInfo.NAME).getValue());
                    String state = valueToString(child.child(UserStaticInfo.STATE).getValue());
                    int age = valueToInt(child.child(UserStaticInfo.AGE).getValue(), 0);
                    int stateSignal = valueToInt(child.child(UserStaticInfo.STATE_SIGNAL).getValue(), 1);

                    User existing = findUserById(id);
                    if (existing != null) {
                        if (!Objects.equals(existing.getName(), name)
                                || !Objects.equals(existing.getState(), state)
                                || existing.getAge() != age
                                || existing.getStateSignal() != stateSignal) {
                            existing.setName(name);
                            existing.setState(state);
                            existing.setAge(age);
                            existing.setStateSignal(stateSignal);
                            changed = true;
                        }
                    } else {
                        User user = new User(name, state, age, stateSignal);
                        user.setId(id);
                        userList.add(user);
                        changed = true;
                    }
                }
                if (changed) {
                    userListAdapter.notifyDataSetChanged();
                    if (positionActiveUser >= 0 && positionActiveUser < userList.size()) {
                        InitPanel(userList.get(positionActiveUser));
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        };
        profilesRef.addValueEventListener(profilesListener);
    }

    private User findUserById(String id) {
        for (User user : userList) {
            if (user.getId() != null && user.getId().equals(id)) {
                return user;
            }
        }
        return null;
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

    private void UserVisibility() {
        if (userPanel == null) {
            return;
        }
        if (userPanel.getVisibility() == View.VISIBLE) {
            userPanel.setVisibility(View.GONE);
        } else {
            userPanel.setVisibility(View.VISIBLE);
        }
    }

    public void BackToList(View view) {
        if (userPanel != null) {
            userPanel.setVisibility(View.GONE);
        }
    }

    private void InitPanel(User user) {
        UserStaticInfo.activeUser = user;
        if (NameTextView != null) {
            NameTextView.setText(user.getName());
        }
        if (StateTextView != null) {
            StateTextView.setText(user.getState());
        }
        if (AgeTextView != null) {
            AgeTextView.setText(String.valueOf(user.getAge()));
        }
    }

    public void OpenUserActivity(View view) {
        if (positionActiveUser < 0) {
            Toast.makeText(this, R.string.chooseUser, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(MainActivity.this, UserActivity.class);
        intent.putExtra("position", positionActiveUser);
        startActivity(intent);
    }

    public static void UpdateListAndUserPanel(User user) {
        if (mainActivity == null) {
            return;
        }
        if (mainActivity.userListAdapter != null) {
            mainActivity.userListAdapter.notifyDataSetChanged();
        }
        if (user != null && mainActivity.positionActiveUser >= 0) {
            mainActivity.InitPanel(user);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (userListAdapter != null) {
            userListAdapter.notifyDataSetChanged();
        }
        if (positionActiveUser >= 0 && positionActiveUser < userList.size()) {
            InitPanel(userList.get(positionActiveUser));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (profilesRef != null && profilesListener != null) {
            profilesRef.removeEventListener(profilesListener);
        }
        if (mainActivity == this) {
            mainActivity = null;
        }
    }

    private class UserListAdapter extends BaseAdapter {

        /**
         * Возвращает длину списка пользователей
         *
         * @return длина списка пользователей
         */
        @Override
        public int getCount() {
            return userList.size();
        }

        /**
         * Возвращает объект из списка пользователей
         *
         * @return объект из списка пользователей
         */
        @Override
        public User getItem(int i) {
            return userList.get(i);
        }

        /**
         * Возвращает позицию объекта в списке пользователей
         *
         * @return позиция объекта в списке пользователей
         */
        @Override
        public long getItemId(int i) {
            return i;
        }

        /**
         * Создаёт отображаемый элемент списка
         *
         * @param position    позиция
         * @param currentView view которое будем возвращать
         * @param parent      родитель - ViewGroup
         * @return отображаемый элемент списка
         */
        @Override
        public View getView(int position, View currentView, ViewGroup parent) {
            if (currentView == null) {
                currentView = getLayoutInflater().inflate(R.layout.item_user, parent, false);
            }

            User currentUser = userList.get(position);

            TextView nameView = currentView.findViewById(R.id.NameTextView);
            TextView stateView = currentView.findViewById(R.id.StateTextView);
            nameView.setText(currentUser.getName());
            stateView.setText(currentUser.getState());

            //получаем StateRound из currentView (который содержит R.layout.item_user)
            FrameLayout StateRound = currentView.findViewById(R.id.StateRound);
            //установка отображения статуса сигнала
            switch (currentUser.getStateSignal()) {
                case 0:
                    StateRound.setBackgroundResource(R.drawable.back_offline);
                    break;
                case 1:
                    StateRound.setBackgroundResource(R.drawable.back_online);
                    break;
                case 2:
                    StateRound.setBackgroundResource(R.drawable.back_departed);
                    break;
            }
            return currentView;
        }
    }
}
