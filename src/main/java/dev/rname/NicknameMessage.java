package dev.rname;

import java.util.Locale;
import java.util.regex.Pattern;

/** Formats chat feedback independently of the server and EssentialsX nickname storage. */
public final class NicknameMessage {
    static final String DEFAULT = "Nickname set to: %NICK%";
    private static final Pattern CODE = Pattern.compile("&(#[0-9a-fA-F]{6}|[0-9a-fA-Fk-oK-OrR])");

    private NicknameMessage() {}

    public static String render(String template, String plainNickname) {
        if (template == null) template = DEFAULT;
        if (template.isBlank()) return "";
        String combined =
                template.contains("%NICK%")
                        ? template.replace("%NICK%", BirdflopGradient.apply(plainNickname))
                        : template;
        return CODE.matcher(combined)
                .replaceAll(
                        match -> {
                            String code = match.group(1);
                            if (code.length() == 1) return "§" + code.toLowerCase(Locale.ROOT);
                            StringBuilder rgb = new StringBuilder(14).append("§x");
                            for (int i = 1; i < code.length(); i++)
                                rgb.append('§').append(code.charAt(i));
                            return rgb.toString();
                        });
    }
}
