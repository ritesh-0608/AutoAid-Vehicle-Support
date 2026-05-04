package com.example.autoaid.model;

public class User {
    private int id;
    private String fullName;
    private String email;
    private String phone;
    private int age;
    private String carModel;
    private String password;

    public User() {}

    public User(String fullName, String email, String phone, int age, String carModel, String password) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.age = age;
        this.carModel = carModel;
        this.password = password;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getCarModel() { return carModel; }
    public void setCarModel(String carModel) { this.carModel = carModel; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
