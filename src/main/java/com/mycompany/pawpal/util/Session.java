package com.mycompany.pawpal.util;

import com.mycompany.pawpal.data.SampleData;
import com.mycompany.pawpal.model.Role;

public final class Session {
    private static Role role;
    private static String name = "", subtitle = "", email = "";
    private static int petIndex = 0;

    private Session() {}

    public static void login(Role r, String email, String name, String subtitle) {
        role = r; Session.email = email; Session.name = name; Session.subtitle = subtitle; petIndex = 0;
    }
    public static void logout() { role = null; name = ""; subtitle = ""; email = ""; petIndex = 0; }

    public static Role role() { return role; }
    public static String name() { return name; }
    public static String subtitle() { return subtitle; }
    public static String email() { return email; }
    public static int petIndex() { return petIndex; }
    public static void setPetIndex(int i) { petIndex = i; }

    public static String firstName() {
        String n = name.replaceFirst("^Dr\\.\\s*", "");
        int i = n.indexOf(' ');
        return i < 0 ? n : n.substring(0, i);
    }
    public static String initials() { return SampleData.initials(name); }
}
