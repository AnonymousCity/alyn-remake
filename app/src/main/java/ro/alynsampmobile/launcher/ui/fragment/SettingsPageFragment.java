package ro.alynsampmobile.launcher;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

public class SettingsPageFragment extends Fragment {

    private SharedPreferences prefs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        prefs = requireContext().getSharedPreferences("launcher", Context.MODE_PRIVATE);

        EditText etNick = v.findViewById(R.id.etNickname);
        etNick.setText(prefs.getString("nickname", ""));
        etNick.addTextChangedListener(watcher(s -> prefs.edit().putString("nickname", s).apply()));

        EditText etPing = v.findViewById(R.id.etPing);
        etPing.setText(String.valueOf(prefs.getInt("ping", 3000)));
        etPing.addTextChangedListener(watcher(s -> {
            try { prefs.edit().putInt("ping", Integer.parseInt(s)).apply(); }
            catch (NumberFormatException ignored) {}
        }));

        bindSwitch(v, R.id.swKeyboard, "android_keyboard", false);
        bindSwitch(v, R.id.swVoice, "voice_chat", true);
        bindSwitch(v, R.id.swFps, "display_fps", true);
        bindSwitch(v, R.id.swModified, "modified_data", false);
        bindSwitch(v, R.id.swCleo, "cleo", false);
        bindSwitch(v, R.id.swAml, "aml", false);

        bindSeek(v, R.id.sbChat, R.id.tvChatValue, "chat_messages", 6);
        bindSeek(v, R.id.sbFps, R.id.tvFpsValue, "fps_limit", 65);
    }

    private void bindSwitch(View root, int id, final String key, boolean def) {
        SwitchCompat sw = root.findViewById(id);
        sw.setChecked(prefs.getBoolean(key, def));
        sw.setOnCheckedChangeListener((b, on) -> prefs.edit().putBoolean(key, on).apply());
    }

    private void bindSeek(View root, int sbId, int tvId, final String key, int def) {
        SeekBar sb = root.findViewById(sbId);
        final TextView tv = root.findViewById(tvId);
        int value = prefs.getInt(key, def);
        sb.setProgress(value);
        tv.setText(String.valueOf(value));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                tv.setText(String.valueOf(p));
                prefs.edit().putInt(key, p).apply();
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
    }

    private interface OnText { void on(String s); }

    private TextWatcher watcher(final OnText cb) {
        return new TextWatcher() {
            @Override public void afterTextChanged(Editable e) { cb.on(e.toString()); }
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
        };
    }
}
