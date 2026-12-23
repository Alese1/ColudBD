package com.example.myapplication;

public class User {
    private String Name;
    private String State;
    private int Age;
    private int StateSignal;
    private String Id;

    public User(String name, String state, int age, int stateSignal) {
        this.Name = name;
        this.State = state;
        this.Age = age;
        this.StateSignal = stateSignal;
    }

    public String getName() {
        return Name;
    }

    public void setName(String name) {
        Name = name;
    }

    public String getState() {
        return State;
    }

    public void setState(String state) {
        State = state;
    }

    public int getAge() {
        return Age;
    }

    public void setAge(int age) {
        Age = age;
    }

    public int getStateSignal() {
        return StateSignal;
    }

    public void setStateSignal(int stateSignal) {
        StateSignal = stateSignal;
    }

    public String getId() {
        return Id;
    }

    public void setId(String id) {
        Id = id;
    }
}
