package com.hakan.webproject.tool;

public final class RegexPatterns {

    public static final String USERNAME =
            "^[a-zA-Z0-9_]{3,30}$";

    public static final String EMAIL =
            "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";

    public static final String PASSWORD =
            "^(?=.*[A-Za-z])(?=.*\\d).{8,64}$";

    private RegexPatterns() {
    }
}
