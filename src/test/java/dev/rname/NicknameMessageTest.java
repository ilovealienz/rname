package dev.rname;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class NicknameMessageTest {
    @Test
    void defaultShowsNicknameWithExactBirdflopCodes() {
        String result = NicknameMessage.render("Nickname set to: %NICK%", "test");
        assertEquals(
                "Nickname set to: "
                        + "§x§F§F§C§5§8§Bt§x§F§F§F§F§9§Ee"
                        + "§x§9§A§F§F§9§As§x§E§E§A§0§F§Ft",
                result);
    }

    @Test
    void ampersandColourWorks() {
        String result = NicknameMessage.render("&eYour Nickname is now: &r%NICK%", "M");
        assertTrue(result.startsWith("§eYour Nickname is now: §r"));
        assertTrue(result.endsWith("M"));
    }

    @Test
    void customHexRgbWorks() {
        String result = NicknameMessage.render("&#44CCFFNickname set to: &r%NICK%", "M");
        assertTrue(result.startsWith("§x§4§4§C§C§F§FNickname set to: §r"));
        assertTrue(result.endsWith("M"));
    }

    @Test
    void noPlaceholderAndEmptyTemplateAreAllowed() {
        assertEquals("Updated!", NicknameMessage.render("Updated!", "test"));
        assertEquals("", NicknameMessage.render("", "test"));
    }

    @Test
    void multiplePlaceholdersExpand() {
        String output = NicknameMessage.render("%NICK% / %NICK%", "M");
        assertEquals(2, output.chars().filter(ch -> ch == 'M').count());
    }

    @Test
    void blankAndMissingTemplates() {
        assertEquals("", NicknameMessage.render("   ", "M"));
        assertEquals(
                NicknameMessage.render(NicknameMessage.DEFAULT, "M"),
                NicknameMessage.render(null, "M"));
    }

    @Test
    void mixedFormattingAndMalformedRgb() {
        assertEquals(
                "§e§lHi §x§a§b§1§2§C§Dthere§r &#1234",
                NicknameMessage.render("&E&LHi &#ab12CDthere&r &#1234", "M"));
    }

    @Test
    void resetDoesNotRemoveTheFirstRainbowColour() {
        assertEquals("§eName §r§x§E§C§8§C§8§CM", NicknameMessage.render("&eName &r%NICK%", "M"));
    }
}
