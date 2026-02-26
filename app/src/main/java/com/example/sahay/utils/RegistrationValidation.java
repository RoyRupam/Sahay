package com.example.sahay.utils;

public class RegistrationValidation {

    public static boolean isValidName(String name) {
        return name != null && name.trim().length() >= 3;
    }

    public static boolean isValidPhone(String phone) {
        return phone != null &&
                phone.matches("^[6-9]\\d{9}$");
    }

    public static boolean isValidEmail(String email) {
        return email != null &&
                android.util.Patterns.EMAIL_ADDRESS
                        .matcher(email).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null &&
                password.matches(
                        "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d).{8,}$");
    }

    public static boolean isValidPincode(String pincode) {
        return pincode != null &&
                pincode.matches("^[1-9][0-9]{5}$");
    }

    public static boolean isValidAddress(String addressLine,
                                         String city,
                                         String state) {
        return !addressLine.isEmpty()
                && !city.isEmpty()
                && !state.isEmpty();
    }
}
