package com.example.myapplication;

import java.util.ArrayList;
import java.util.List;

public class UserStaticInfo {
    public final static String POSITION = "position";
    public final static String USERS_SIGN_IN_INFO = "UsersSignInInfo";
    public final static String USERS_PROFILE_INFO = "UsersProfileInfo";
    public final static String PASSWORD = "password";
    public final static String PROFILE_ID = "profileId";
    public final static String NAME = "name";
    public final static String AGE = "age";
    public final static String STATE = "state";

    public static String profileId;

    // Необходимо для работы MainActivity
    public static List<User> users = new ArrayList<>();
}