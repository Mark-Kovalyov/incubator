package prodhist;

import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PatternTools {

    static String[] PROD_VERSIONS={
            "X", "XX"
    };

    public static boolean startsWithDailyDimProdVer(String blobName) {
        return Arrays.stream(PROD_VERSIONS)
                .anyMatch(version -> blobName.startsWith("etl/" + version + "/"));
    }

    static String longestCommonPrefix(String[] strings) {
        if (strings == null || strings.length == 0) {
            return "";
        }

        String prefix = strings[0];

        for (int i = 1; i < strings.length; i++) {
            while (!strings[i].startsWith(prefix)) {
                prefix = prefix.substring(0, prefix.length() - 1);

                if (prefix.isEmpty()) {
                    return "";
                }
            }
        }

        return prefix;
    }

    public static String fromDataFileToMetaFileName(String dataFileName) {
        Matcher matcher = pattern.matcher(dataFileName);
        if (matcher.matches()) {
            String metaFileName = matcher.group("prefix") + "_"
                    + matcher.group("tablename") + "_"
                    + matcher.group("bu") + "_"
                    + matcher.group("date") + "_"
                    + matcher.group("time") + ".meta.json";
            return metaFileName;
        } else {
            throw new RuntimeException("Invalid data file name: " + dataFileName);
        }
    }

    static Pattern pattern = Pattern.compile(
            "^(?<prefix>[A-Za-z0-9]+)_"
                    + "(?<tablename>[A-Za-z0-9_]+)_"
                    + "(?<bu>[A-Za-z0-9_]+)_"
                    + "(?<date>\\d{8})"
                    + "(?<separator>.?)"
                    + "(?<time>\\d{6})"
                    + "(?<fragment>\\.[A-Za-z0-9\\._]+)?\\."
                    + "(?<extensions>meta\\.json|csv\\.gz)$",
            Pattern.CASE_INSENSITIVE);

    static boolean isPatternMatched(String name) {
        Matcher matcher = pattern.matcher(name);
        return matcher.matches() && matcher.group("separator").equals("_");
    }

    static String extractFilenameOnly(String name) {
        int i = name.lastIndexOf('/');
        return i >= 0 ? name.substring(i + 1) : name;
    }

    static String fixName(String name) {
        Matcher matcher = pattern.matcher(name);
        if (matcher.matches()) {
            String newBlobName = matcher.group("prefix") + "_"
                    + matcher.group("tablename") + "_"
                    + matcher.group("bu") + "_"
                    + matcher.group("date") + "_"
                    + matcher.group("time")
                    + matcher.group("fragment") + "."
                    + matcher.group("extensions");

            return newBlobName;
        } else {
            throw new RuntimeException("Invalid blob name: " + name);
        }
    }

    static String extractPrefixOnly(String name) {
        int i = name.lastIndexOf('/');
        return i >= 0 ? name.substring(0, i + 1) : name;
    }


}
