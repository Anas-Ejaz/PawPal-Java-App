package com.mycompany.pawpal.util;

public final class Validators {
    private Validators() {}
    public static boolean notBlank(String s) { return s != null && !s.isBlank(); }
    public static boolean email(String s) { return s != null && s.trim().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"); }
    public static boolean password(String s) { return s != null && s.length() >= 6; }
}
