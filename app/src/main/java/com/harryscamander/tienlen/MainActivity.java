package com.harryscamander.tienlen;

import android.os.Bundle;
import android.view.Gravity;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView view = new TextView(this);
        view.setText(R.string.app_name);
        view.setTextColor(0xFFFFFFFF);
        view.setTextSize(22);
        view.setGravity(Gravity.CENTER);
        setContentView(view);
    }
}
