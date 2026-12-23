package com.example.myapplication;

import java.util.ArrayList;
import java.util.List;

public class UserStaticInfo {
    public final static String USERS_SIGN_IN_INFO = "UsersSignInInfo";
    public final static String USERS_PROFILE_INFO = "UsersProfileInfo";
    public final static String PASSWORD = "password";
    public final static String PROFILE_ID = "profileId";
    public final static String NAME = "name";
    public final static String AGE = "age";
    public final static String STATE = "state";
    public final static String STATE_SIGNAL = "stateSignal";

    public static String profileId;
    public static List<User> userList = new ArrayList<>();
    public static User activeUser;

    static {
        AddUsersInList();
    }

    public UserStaticInfo() {
        if (userList == null) {
            userList = new ArrayList<>();
        }
        if (userList.isEmpty()) {
            AddUsersInList();
        }
    }

    public static void AddUsersInList() {
        if (!userList.isEmpty()) {
            return;
        }
        userList.add(new User("Иван", "Я усталъ", 19, 1));
        userList.add(new User("Анна", "На связи", 20, 1));
        userList.add(new User("Пётр", "Отошёл", 22, 2));
        userList.add(new User("Мария", "Не в сети", 19, 0));
        userList.add(new User("Алексей", "Работаю", 25, 1));
    }

    public static void addOrUpdateUser(User user) {
        if (user == null) {
            return;
        }
        if (user.getId() != null) {
            for (User existing : userList) {
                if (existing.getId() != null && existing.getId().equals(user.getId())) {
                    existing.setName(user.getName());
                    existing.setState(user.getState());
                    existing.setAge(user.getAge());
                    existing.setStateSignal(user.getStateSignal());
                    return;
                }
            }
        }
        userList.add(0, user);
    }
}
