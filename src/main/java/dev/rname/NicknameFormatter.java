package dev.rname;

/** Validates the unformatted text of an /rname nickname. */
public final class NicknameFormatter {
    private NicknameFormatter() { }

    public static boolean validNickname(String text, int maxLength, boolean allowSpaces) {
        if (text == null || text.isBlank() || text.length() > maxLength) return false;
        return text.matches(allowSpaces ? "[A-Za-z0-9_ -]+" : "[A-Za-z0-9_-]+");
    }
}
