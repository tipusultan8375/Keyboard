# আমার বাংলা কিবোর্ড (Android)

## GitHub-এ যেভাবে করবেন

1. github.com-এ অ্যাকাউন্ট খুলে **New repository** চাপুন। নাম দিন `amar-keyboard`, **Add a README** টিক দিন।
2. **Add file → Create new file** চাপুন।
3. নিচের ফাইলের **পুরো পথ** (যেমন `app/build.gradle`) নামের ঘরে পেস্ট করুন, কোড পেস্ট করুন, তারপর **Commit changes** চাপুন।
4. ৯টা ফাইল ক্রম অনুযায়ী বানান। শেষ ফাইলটা দিলেই APK তৈরি শুরু হবে।

## ১. `settings.gradle`

```groovy
pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositories { google(); mavenCentral() }
}
rootProject.name = "AmarKeyboard"
include ':app'
```

## ২. `build.gradle`

```groovy
plugins { id 'com.android.application' version '8.5.2' apply false }
```

## ৩. `app/build.gradle`

```groovy
plugins { id 'com.android.application' }

android {
    namespace 'com.amar.keyboard'
    compileSdk 34
    defaultConfig {
        applicationId "com.amar.keyboard"
        minSdk 23
        targetSdk 34
        versionCode 1
        versionName "1.0"
    }
}
```

## ৪. `app/src/main/AndroidManifest.xml`

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application android:label="আমার কিবোর্ড">
        <activity android:name=".MainActivity" android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN"/>
                <category android:name="android.intent.category.LAUNCHER"/>
            </intent-filter>
        </activity>
        <service android:name=".KeyboardService" android:exported="true"
            android:permission="android.permission.BIND_INPUT_METHOD">
            <intent-filter>
                <action android:name="android.view.InputMethod"/>
            </intent-filter>
            <meta-data android:name="android.view.im" android:resource="@xml/method"/>
        </service>
    </application>
</manifest>
```

## ৫. `app/src/main/res/xml/method.xml`

```xml
<input-method xmlns:android="http://schemas.android.com/apk/res/android"/>
```

## ৬. `app/src/main/java/com/amar/keyboard/MainActivity.java`

```java
package com.amar.keyboard;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(40, 80, 40, 40);

        Button enable = new Button(this);
        enable.setText("১. কিবোর্ড চালু করুন");
        enable.setOnClickListener(v ->
            startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));

        Button pick = new Button(this);
        pick.setText("২. কিবোর্ড বাছাই করুন");
        pick.setOnClickListener(v ->
            ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE))
                .showInputMethodPicker());

        EditText test = new EditText(this);
        test.setHint("এখানে লিখে দেখুন");

        box.addView(enable);
        box.addView(pick);
        box.addView(test);
        setContentView(box);
    }
}
```

## ৭. `app/src/main/java/com/amar/keyboard/Phonetic.java`

```java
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
```

## ৮. `app/src/main/java/com/amar/keyboard/KeyboardService.java`

```java
package com.amar.keyboard;

import android.inputmethodservice.InputMethodService;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;

public class KeyboardService extends InputMethodService {
    private final StringBuilder word = new StringBuilder();
    private boolean bangla = true, shift = false, symbols = false;
    private LinearLayout root;

    @Override
    public View onCreateInputView() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF202124);
        root.setPadding(4, 8, 4, 16);
        draw();
        return root;
    }

    private void draw() {
        root.removeAllViews();
        if (symbols) {
            row("1 2 3 4 5 6 7 8 9 0");
            row("@ # ৳ _ & - + ( ) /");
            row("* \" ' : ; ! ? , ⌫");
        } else {
            row("q w e r t y u i o p");
            row("a s d f g h j k l");
            row("⇧ z x c v b n m ⌫");
        }
        row((symbols ? "ABC" : "?123") + (bangla ? " বাং" : " EN") + " SPACE . ⏎");
    }

    private void row(String keys) {
        LinearLayout line = new LinearLayout(this);
        for (String k : keys.split(" ")) {
            final String key = shift && k.length() == 1 ? k.toUpperCase() : k;
            Button b = new Button(this);
            b.setText(key.equals("SPACE") ? "␣" : key);
            b.setAllCaps(false);
            b.setTextSize(18);
            b.setPadding(0, 0, 0, 0);
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setOnClickListener(v -> press(key));
            float weight = key.equals("SPACE") ? 4 : 1;
            line.addView(b, new LinearLayout.LayoutParams(0,
                (int) (52 * getResources().getDisplayMetrics().density), weight));
        }
        root.addView(line);
    }

    private void press(String key) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        switch (key) {
            case "⇧": shift = !shift; draw(); return;
            case "?123": symbols = true; draw(); return;
            case "ABC": symbols = false; draw(); return;
            case "বাং":
            case "EN": finish(); bangla = !bangla; draw(); return;
            case "SPACE": finish(); ic.commitText(" ", 1); return;
            case "⏎": finish(); sendKeyChar('\n'); return;
            case "⌫":
                if (word.length() > 0) {
                    word.deleteCharAt(word.length() - 1);
                    ic.setComposingText(Phonetic.convert(word.toString()), 1);
                } else if (ic.getSelectedText(0) != null) {
                    ic.commitText("", 1);
                } else {
                    sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
                }
                return;
        }
        if (bangla && Character.isLetter(key.charAt(0)) && key.charAt(0) < 128) {
            word.append(key);
            ic.setComposingText(Phonetic.convert(word.toString()), 1);
        } else {
            finish();
            String t = key;
            if (bangla && Character.isDigit(key.charAt(0)))
                t = String.valueOf((char) ('০' + key.charAt(0) - '0'));
            else if (bangla && key.equals(".")) t = "।";
            ic.commitText(t, 1);
        }
        if (shift) { shift = false; draw(); }
    }

    private void finish() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.finishComposingText();
        word.setLength(0);
    }

    @Override
    public void onStartInput(EditorInfo info, boolean restarting) {
        super.onStartInput(info, restarting);
        word.setLength(0);
    }

    @Override
    public void onUpdateSelection(int os, int oe, int ns, int ne, int cs, int ce) {
        super.onUpdateSelection(os, oe, ns, ne, cs, ce);
        if (word.length() > 0 && (ns != ce || ne != ce)) finish();
    }
}
```

## ৯. `.github/workflows/build.yml`

```yaml
name: Build APK
on: [push, workflow_dispatch]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'
      - uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: '8.7'
      - run: gradle assembleDebug
      - uses: actions/upload-artifact@v4
        with:
          name: amar-keyboard
          path: app/build/outputs/apk/debug/app-debug.apk
```

## APK নামানো ও ইনস্টল

1. রিপোজিটরির **Actions** ট্যাবে যান, সবুজ ✅ হওয়া পর্যন্ত অপেক্ষা করুন।
2. ওই রানে ঢুকে নিচে **Artifacts → amar-keyboard** ডাউনলোড করুন।
3. zip খুলে `app-debug.apk` ইনস্টল করুন (Unknown apps-এর অনুমতি দিতে হবে)।
4. অ্যাপ খুলে বাটন ১, তারপর বাটন ২ চাপুন।

নতুন APK ইনস্টল না হলে আগেরটা আনইনস্টল করে নিন।

## লেখার নিয়ম

`ami` → আমি, `bangla` → বাংলা, `korrm` → কর্ম, `bidya` → বিদ্যা। চন্দ্রবিন্দু `X`, বিসর্গ `H`, ৎ `Q` (⇧ চেপে)।
