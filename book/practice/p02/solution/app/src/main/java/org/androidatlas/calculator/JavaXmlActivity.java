// JunyoungJung · 2026-12-17
package org.androidatlas.calculator;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import org.androidatlas.calculator.databinding.KeypadBinding;

public class JavaXmlActivity extends Activity {
    private KeypadBinding binding;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = KeypadBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.implementation.setText("KeyCalc   /   Java + XML");
        binding.readout.setText(savedInstanceState == null ? "0" :
            savedInstanceState.getString("display", "0"));
        for (int i = 0; i < binding.rows.getChildCount(); i++) {
            LinearLayout row = (LinearLayout) binding.rows.getChildAt(i);
            for (int j = 0; j < row.getChildCount(); j++) {
                Button button = (Button) row.getChildAt(j);
                button.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        String key = button.getText().toString();
                        String current = binding.readout.getText().toString();
                        binding.readout.setText(CalculatorKt.press(current, key));
                    }
                });
            }
        }
    }

    @Override protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("display", binding.readout.getText().toString());
    }
}
