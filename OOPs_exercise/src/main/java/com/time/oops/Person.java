package com.time.oops;

/**
 * Abstract base class for people in the app: what riders and drivers have in common.
 */
public abstract class Person {

    private final String name;
    private final String phone;

    protected Person(String name, String phone) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (phone == null || !phone.matches("[6-9]\\d{9}")) {
            throw new IllegalArgumentException("Phone must be a 10 digit Indian mobile number");
        }
        this.name = name.trim();
        this.phone = phone;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    /** Each kind of person describes their role differently. */
    public abstract String getRole();

    @Override
    public String toString() {
        return getRole() + " " + name;
    }
}
