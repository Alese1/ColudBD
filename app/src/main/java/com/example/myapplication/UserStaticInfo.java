package com.example.myapplication;

import java.util.ArrayList;
import java.util.List;

public class UserStaticInfo {
    // Статический список для хранения данных
    public static List<User> users = new ArrayList<>();

    public UserStaticInfo() {
        if (users.size() == 0) {
            AddUsersInList();
        }
    }

    private void AddUsersInList() {
        users.add(new User("Иван", "Я устал", 19, 0));
        users.add(new User("Пётр", "На связи", 22, 1));
        users.add(new User("Анна", "Отошла", 20, 2));
    }
}