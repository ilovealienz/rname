package com.earth2me.essentials.utils;

/** Simulates token removal only. Actual EssentialsX formatting needs a running server. */
public class FormatUtil {
    public static String replaceFormat(String s) { return s; }
    public static String stripFormat(String s) { return s.replaceAll("&#[A-Fa-f0-9]{6}", ""); }
    public static String unformatString(String s) { return s; }
}
