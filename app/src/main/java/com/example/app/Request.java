package com.example.app;

public class Request {
    private int id;
    private String client_name;
    private String phone;
    private String car_model;
    private String description;
    private String date;
    private String time;
    private String status;
    private String type;

    public Request() {
    }

    public Request(int id, String client_name, String phone, String car_model, String description, String date, String time, String status, String type) {
        this.id = id;
        this.client_name = client_name;
        this.phone = phone;
        this.car_model = car_model;
        this.description = description;
        this.date = date;
        this.time = time;
        this.status = status;
        this.type = type;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getClient_name() {
        return client_name;
    }

    public void setClient_name(String client_name) {
        this.client_name = client_name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCar_model() {
        return car_model;
    }

    public void setCar_model(String car_model) {
        this.car_model = car_model;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
