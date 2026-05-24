package Util;

import java.util.regex.Pattern;


public class ValidationUtil {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[^@\\s]+@[^@\\s]+$"
    );
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^[+]?[0-9]{7,15}$"
    );

    

    
    public static boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    
    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) return true; 
        return PHONE_PATTERN.matcher(phone.replaceAll("[\\s-]", "")).matches();
    }

    
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 4;
    }

    
    public static boolean isNumeric(String value) {
        if (value == null || value.trim().isEmpty()) return false;
        try {
            Double.parseDouble(value.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    

    
    public static boolean isValidGrade(double grade) {
        return grade >= 0 && grade <= 100;
    }

    
    public static boolean isFutureDate(String dateStr) {
        try {
            java.time.LocalDate date = java.time.LocalDate.parse(dateStr);
            return date.isAfter(java.time.LocalDate.now());
        } catch (Exception e) {
            return false;
        }
    }

    
    public static boolean isValidOtp(String otp) {
        return otp != null && otp.matches("\\d{6}");
    }

    
    public static boolean isValidAcademicYear(String year) {
        if (year == null || !year.matches("^\\d{4}-\\d{4}$")) {
            return false;
        }
        String[] parts = year.split("-");
        try {
            int start = Integer.parseInt(parts[0]);
            int end = Integer.parseInt(parts[1]);
            return (end - start) == 1;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    
    public static boolean isValidStudentParentRelation(String studentEmail, String parentEmail) {
        
        return true;
    }

    
    public static boolean isValidCourseCode(String code) {
        return code != null && code.matches("^[A-Z]{3}\\d{3}$");
    }
}
