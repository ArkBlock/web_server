package net.bit41.apiserver.util;

public class StringUtil {

    public static String camelCaseToScreamingSnakeCase(String input) {
        StringBuilder result = new StringBuilder();
        boolean isFirst = true;
        for (char c : input.toCharArray()) {
            if (!isFirst && Character.isUpperCase(c)) {
                result.append("_").append(Character.toUpperCase(c));
            } else {
                result.append(Character.toUpperCase(c));
            }
            isFirst = false;
        }
        return result.toString();
    }
}
