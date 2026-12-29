package dev.rainbow.rname;

import java.util.Locale;

/** Independent, offline reconstruction of the observed seven-colour gradient. */
public final class BirdflopGradient {
    private BirdflopGradient() {}
    private static final int[][] RGB = {
        {236,140,140}, {255,197,139}, {255,255,158},
        {154,255,154}, {151,207,245}, {163,154,255}, {238,160,255}
    };
    // Extra interval locations for (text length - 1) modulo 6.
    private static final int[][] EXTRAS = {
        {}, {2}, {1,4}, {1,2,5}, {0,2,3,5}, {0,1,2,4,5}
    };
    private static final String[] SHORT = {
        "", "EC8C8C", "FFFF9E,9AFF9A",
        "FFC58B,FFFF9E,A39AFF", "FFC58B,FFFF9E,9AFF9A,EEA0FF",
        "EC8C8C,FFC58B,9AFF9A,97CFF5,EEA0FF",
        "EC8C8C,FFC58B,FFFF9E,9AFF9A,A39AFF,EEA0FF"
    };
    public static String apply(String input) {
        if (input == null || input.isEmpty()) return "";
        // Observed: gradient length counts UTF-16 units, but output iterates code points.
        int n = input.length();
        int visibleCount = input.codePointCount(0, input.length());
        int[] positions = new int[7];
        if (n >= 7) {
            int base = (n - 1) / 6;
            int[] extra = EXTRAS[(n - 1) % 6];
            for (int segment = 0; segment < 6; segment++) {
                int width = base;
                for (int e : extra) if (e == segment) width++;
                positions[segment + 1] = positions[segment] + width;
            }
        }
        String[] shortColors = n < 7 ? SHORT[n].split(",") : null;
        StringBuilder out = new StringBuilder(n * 9);
        for (int i = 0, offset = 0; i < visibleCount; i++) {
            int cp = input.codePointAt(offset);
            offset += Character.charCount(cp);
            if (Character.isWhitespace(cp) || Character.isSpaceChar(cp)) { out.appendCodePoint(cp); continue; }
            String hex;
            if (n < 7) {
                hex = shortColors[i];
            } else {
                int segment = 0;
                while (segment < 5 && i > positions[segment + 1]) segment++;
                double t = (double)(i - positions[segment]) / (positions[segment + 1] - positions[segment]);
                int r = lerp(RGB[segment][0], RGB[segment+1][0], t);
                int g = lerp(RGB[segment][1], RGB[segment+1][1], t);
                int b = lerp(RGB[segment][2], RGB[segment+1][2], t);
                hex = String.format(Locale.ROOT, "%02X%02X%02X", r,g,b);
            }
            out.append("&#").append(hex).appendCodePoint(cp);
        }
        return out.toString();
    }
    private static int lerp(int a, int b, double t) {
        return (int) Math.round(a + (b-a)*t);
    }
}
