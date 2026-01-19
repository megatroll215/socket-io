package com.mobi.demo.util.constant;

import com.google.gson.Gson;
import com.mobi.demo.dto.User;

import java.text.NumberFormat;
import java.util.Locale;

public class GetUser {
    public static void main(String[] args) {
        NumberFormat numberFormat = NumberFormat.getCompactNumberInstance(Locale.forLanguageTag("vi-VN"),NumberFormat.Style.LONG);
        User u = new User(1,"TUAN");
        System.out.println(new Gson().toJson(u));
    }
}
