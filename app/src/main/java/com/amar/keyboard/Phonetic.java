package com.amar.keyboard;

import java.util.*;

public class Phonetic {
    static final Map<String, String> CON = new HashMap<>();
    static final Map<String, String[]> VOW = new HashMap<>();
    static final Set<String> JOIN = new HashSet<>(Arrays.asList((
        "কক কট কত কর কল কস গধ গন গর গল ঙক ঙগ চচ চছ জজ জব ঞচ ঞজ টট টর ডড ডর "
      + "ণট ণড তত তথ তব তম তর দদ দধ দব দভ দর নট নড নত নথ নদ নধ নন নম "
      + "পট পত পপ পর পল বজ বদ বধ বব বর বল ভর মপ মব মভ মম মর মল "
      + "লক লগ লট লড লপ লল শচ শব শর শল ষক ষট ষঠ ষণ ষপ "
      + "সক সট সত সথ সন সপ সফ সব সম সর সল হন হম হর ফর ফল").split(" ")));

    static {
        String c = "k ক kh খ g গ gh ঘ Ng ঙ c চ ch ছ j জ jh ঝ NG ঞ T ট Th ঠ D ড Dh ঢ N ণ "
          + "t ত th থ d দ dh ধ n ন p প ph ফ f ফ b ব bh ভ v ভ m ম z য r র l ল "
          + "sh শ S শ Sh ষ s স h হ R ড় Rh ঢ় kkh ক্ষ gg জ্ঞ x ক্স q ক";
        String[] a = c.split(" ");
        for (int i = 0; i < a.length; i += 2) CON.put(a[i], a[i + 1]);
        v("a", "আ", "া");  v("i", "ই", "ি");  v("I", "ঈ", "ী");
        v("u", "উ", "ু");  v("U", "ঊ", "ূ");  v("rri", "ঋ", "ৃ");
        v("e", "এ", "ে");  v("OI", "ঐ", "ৈ"); v("O", "ও", "ো");
        v("OU", "ঔ", "ৌ"); v("o", "অ", "");
    }

    static void v(String key, String full, String kar) {
        VOW.put(key, new String[]{full, kar});
    }

    public static String convert(String s) {
        StringBuilder out = new StringBuilder();
        char last = 0;          // আগের ব্যঞ্জনবর্ণ
        boolean vowel = false;  // আগেরটা স্বরবর্ণ কি না
        int i = 0;
        while (i < s.length()) {
            String key = null;
            for (int n = 3; n > 0 && key == null; n--) {
                if (i + n > s.length()) continue;
                String p = s.substring(i, i + n);
                if (CON.containsKey(p) || VOW.containsKey(p) || p.equals("ng")
                        || p.equals("rr") && last == 0) key = p;
            }
            if (key == null) {
                char ch = s.charAt(i++);
                if ((ch == 'y' || ch == 'Z') && last != 0) out.append("্য");
                else if (ch == 'w' && last != 0) out.append("্ব");
                else if (ch == 'y' || ch == 'Y') { out.append("য়"); last = 'য'; vowel = false; continue; }
                else if (ch == 'H') out.append('ঃ');
                else if (ch == 'X') out.append('ঁ');
                else if (ch == 'Q') out.append('ৎ');
                else if (ch == 'w') out.append('ও');
                else if (Character.isUpperCase(ch)) {
                    s = s.substring(0, i - 1) + Character.toLowerCase(ch) + s.substring(i);
                    i--;
                    continue;
                } else out.append(ch);
                vowel = false;
                continue;
            }
            i += key.length();
            if (key.equals("rr")) {            // রেফ: korrm → কর্ম
                out.append("র্");
                vowel = false;
            } else if (key.equals("ng")) {
                out.append('ং');
                last = 0;
                vowel = false;
            } else if (CON.containsKey(key)) {
                String b = CON.get(key);
                if (last != 0 && JOIN.contains("" + last + b.charAt(0))) out.append('্');
                out.append(b);
                last = b.charAt(b.length() - 1);
                vowel = false;
            } else {
                String[] f = VOW.get(key);
                if (last != 0) out.append(f[1]);
                else if (vowel && key.equals("o")) out.append('ও');
                else if (vowel && key.equals("a")) out.append("য়া");
                else out.append(f[0]);
                last = 0;
                vowel = true;
            }
        }
        return out.toString();
    }
}
