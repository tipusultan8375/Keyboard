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
