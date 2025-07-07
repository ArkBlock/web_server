package net.bit41.blockgenerator;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CodeParse {
    public static Map<String, Object> parseArgs(String args) {
        Map<String, Object> map = new LinkedHashMap<>();

        List<String> parts = SplitArgs(args);

        for (String part : parts) {
            String[] kv = part.replace("(", "").replace(")", "").split("=");
            if (kv.length == 2) {
                String key = kv[0].trim();
                String val = kv[1].trim().replace("\"", "");

                if (val.matches("^-?\\d+$")) { //정수 형태인 문자열인지 판단하고, 맞다면 변환하여 맵에 넣는다.
                    Integer intVal = Integer.parseInt(val);
                    map.put(key, intVal);
                }
                else if (val.matches("\\d+,\\d+")) {
                    String[] nums = val.split(",");
                    List<Integer> list = List.of(Integer.parseInt(nums[0].trim()), Integer.parseInt(nums[1].trim()));
                    map.put(key, list);
                }
                else if (val.matches("\\d+,\\d+,\\d+")) {
                    String[] nums = val.split(",");
                    List<Integer> list = List.of(Integer.parseInt(nums[0].trim()), Integer.parseInt(nums[1].trim()), Integer.parseInt(nums[2].trim()));
                    map.put(key, list);
                }
                else {
                    map.put(key, val);
                }
            }
        }
        return map;
    }

    // 문자열을 , 기준으로 분리하되, 괄호 ( )나 따옴표 " " 내부의 쉼표는 무시하여 안전하게 토큰화하는 함수.
    private static List<String> SplitArgs(String args) {
        List<String> tokens = new ArrayList<>();
        int bracket = 0;
        boolean inQuotes = false;
        StringBuilder current = new StringBuilder();

        for (int i = 0; i < args.length(); i++) {
            char c = args.charAt(i);

            if (c == '\"') {
                inQuotes = !inQuotes;
                current.append(c);
            } else if (!inQuotes) {
                if (c == '(') bracket++;
                if (c == ')') bracket--;
                if (c == ',' && bracket == 0) {
                    tokens.add(current.toString().trim());
                    current.setLength(0);
                    continue;
                }
                current.append(c);
            } else {
                current.append(c);
            }
        }

        if (current.length() > 0) {
            tokens.add(current.toString().trim());
        }

        return tokens;
    }
}
