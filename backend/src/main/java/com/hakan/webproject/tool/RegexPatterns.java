package com.hakan.webproject.tool;

public final class RegexPatterns {

    public static final String USERNAME =
            "^[a-zA-Z][a-zA-Z0-9_.]{3,29}$";

    public static final String EMAIL =
            "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";

    private RegexPatterns() {
    }
}
