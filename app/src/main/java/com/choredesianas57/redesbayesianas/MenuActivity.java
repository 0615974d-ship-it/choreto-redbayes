package com.choredesianas57.redesbayesianas;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.Toast;

public class MenuActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);
        Button btnRedesBayesianas = findViewById(R.id.btnRedesBayesianas);
        Button btnForwardBackward = findViewById(R.id.btnForwardBackward);
        Button btnViterbi = findViewById(R.id.btnViterbi);
        Button btnBaumWelch = findViewById(R.id.btnBaumWelch);
        btnRedesBayesianas.setOnClickListener(vista -> {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
        });
        btnForwardBackward.setOnClickListener(vista -> {
            Intent intent = new Intent(this, HMMActivity.class);
            startActivity(intent);
        });
        btnViterbi.setOnClickListener(vista -> moduloPendiente("Viterbi"));
        btnBaumWelch.setOnClickListener(vista -> moduloPendiente("Baum-Welch"));
    }

    private void moduloPendiente(String modulo) {
        Toast.makeText(this, modulo + ": Modulo en desarrollo", Toast.LENGTH_SHORT).show();
    }
}