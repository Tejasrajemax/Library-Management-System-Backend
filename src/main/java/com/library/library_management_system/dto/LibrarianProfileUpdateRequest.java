package com.library.library_management_system.dto;

public class LibrarianProfileUpdateRequest {
    private String name;
    private String phone;
    private String password;

    public String getName(){
        return name;
    }

    public String getPhone(){
        return phone;
    }

    public String getPassword(){
        return password;
    }

    public void setName(String name){
        this.name = name;
    }

    public void setPhone(String phone){
        this.phone = phone;
    }

    public void setPassword(String password){
        this.password = password;
    }
}
