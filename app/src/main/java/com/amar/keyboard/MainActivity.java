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
