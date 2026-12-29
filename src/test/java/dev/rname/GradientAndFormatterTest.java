package dev.rname;

import org.junit.jupiter.api.Test;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;

class GradientAndFormatterTest {
    private static final Pattern TOKEN = Pattern.compile("&#([0-9A-F]{6})");

    private void check(String input, String expected) {
        Matcher m = TOKEN.matcher(BirdflopGradient.apply(input));
        StringBuilder actual = new StringBuilder();
        while (m.find()) {
            if (!actual.isEmpty()) actual.append(',');
            actual.append(m.group(1));
        }
        assertEquals(expected, actual.toString(), "Input: " + input);
    }

    @Test void shortStrings() {
        check("M", "EC8C8C");
        check("MM", "FFFF9E,9AFF9A");
        check("MMM", "FFC58B,FFFF9E,A39AFF");
        check("MMMM", "FFC58B,FFFF9E,9AFF9A,EEA0FF");
        check("MMMMM", "EC8C8C,FFC58B,9AFF9A,97CFF5,EEA0FF");
        check("MMMMMM", "EC8C8C,FFC58B,FFFF9E,9AFF9A,A39AFF,EEA0FF");
    }

    @Test void observedTenCharacterSequence() {
        check("MMMMMMMMMM", "EC8C8C,FFC58B,FFE295,FFFF9E,CDFF9C,9AFF9A,97CFF5,A39AFF,C99DFF,EEA0FF");
    }

    @Test void observedSixteenCharacterSequence() {
        check("MMMMMMMMMMMMMMMM", "EC8C8C,F6A98C,FFC58B,FFD891,FFEC98,FFFF9E,DDFF9D,BCFF9B,9AFF9A,99E7C8,97CFF5,9DB5FA,A39AFF,BC9CFF,D59EFF,EEA0FF");
    }

    @Test void observedWhitespaceAndSymbols() {
        assertEquals("&#FFC58BM\u00a0&#A39AFFM", BirdflopGradient.apply("M\u00a0M"));
        assertEquals("&#FFC58BM\t&#A39AFFM", BirdflopGradient.apply("M\tM"));
        assertEquals("&#FFC58BM\n&#A39AFFM", BirdflopGradient.apply("M\nM"));
        assertEquals("&#FFC58BM  &#EEA0FFM", BirdflopGradient.apply("M  M"));
        check("§lHello", "EC8C8C,FFC58B,FFFF9E,9AFF9A,97CFF5,A39AFF,EEA0FF");
        check("&lHello", "EC8C8C,FFC58B,FFFF9E,9AFF9A,97CFF5,A39AFF,EEA0FF");
    }

    @Test void nicknameValidation() {
        assertTrue(NicknameFormatter.validNickname("RainbowKing", 32, true));
        assertTrue(NicknameFormatter.validNickname("Cool Name", 32, true));
        assertFalse(NicknameFormatter.validNickname("Cool Name", 32, false));
        assertFalse(NicknameFormatter.validNickname("name;op", 32, true));
        assertFalse(NicknameFormatter.validNickname("\n", 32, true));
        assertFalse(NicknameFormatter.validNickname(" ", 32, true));
        assertFalse(NicknameFormatter.validNickname("A".repeat(33), 32, true));
    }

    @Test void completeObservedSequenceCorpus() throws Exception {
        try (java.io.BufferedReader reader = new java.io.BufferedReader(
                new java.io.InputStreamReader(java.util.Objects.requireNonNull(
                    getClass().getResourceAsStream("/observed-rgb-fixtures.txt")),
                    java.nio.charset.StandardCharsets.UTF_8))) {
            int fixtureCount = 0, colourCount = 0;
            for (String line; (line = reader.readLine()) != null;) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] pair = line.split("\\|", 2);
                int length = Integer.parseInt(pair[0]);
                check("M".repeat(length), pair[1]);
                fixtureCount++;
                colourCount += length;
            }
            assertEquals(44, fixtureCount);
            assertEquals(1021, colourCount);
        }
    }

    @Test void outputExactAndBoundaryChecks() {
        assertEquals("", BirdflopGradient.apply(""));
        assertEquals("", BirdflopGradient.apply(null));
        assertEquals("&#FFC58BM &#A39AFFM", BirdflopGradient.apply("M M"));
        assertEquals("&#EC8C8CM&#FFC58B-&#9AFF9AM&#97CFF5_&#EEA0FFM", BirdflopGradient.apply("M-M_M"));
        assertEquals("&#EC8C8C§&#FFC58Bl&#FFFF9EH&#9AFF9Ae&#97CFF5l&#A39AFFl&#EEA0FFo", BirdflopGradient.apply("§lHello"));
        for (int n = 7; n <= 1024; n++) {
            String colour = BirdflopGradient.apply("M".repeat(n));
            Matcher matcher = TOKEN.matcher(colour);
            int count = 0;
            String first = null, last = null;
            while (matcher.find()) { if (first == null) first = matcher.group(1); last = matcher.group(1); count++; }
            assertEquals(n, count, "Colour token count for length " + n);
            assertEquals("EC8C8C", first, "First anchor at length " + n);
            assertEquals("EEA0FF", last, "Last anchor at length " + n);
        }
    }

    @Test void nicknameInputValidationIncludesDefaultAndCustomModes() {
        assertTrue(NicknameFormatter.validNickname("Steve", 32, true));
        assertTrue(NicknameFormatter.validNickname("Cool Name", 32, true));
        assertFalse(NicknameFormatter.validNickname("Cool Name", 32, false));
        assertFalse(NicknameFormatter.validNickname("Steve;op", 32, true));
        assertFalse(NicknameFormatter.validNickname("", 32, true));
        assertFalse(NicknameFormatter.validNickname(" ", 32, true));
        assertFalse(NicknameFormatter.validNickname("A".repeat(33), 32, true));
    }

    @Test void customNicknameGrantedByDefault() throws Exception {
        try (java.io.InputStream stream = java.util.Objects.requireNonNull(
                getClass().getResourceAsStream("/plugin.yml"))) {
            String yml = new String(stream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            assertTrue(yml.matches("(?s).*rname\\.custom:.*?\\n\\s+default: true.*"));
        }
    }
}
