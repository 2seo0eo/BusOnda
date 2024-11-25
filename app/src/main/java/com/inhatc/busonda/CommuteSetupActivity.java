package com.inhatc.busonda;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.os.LocaleListCompat;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Calendar;

public class CommuteSetupActivity extends AppCompatActivity {

    @Override
    protected void onLocalesChanged(@NonNull LocaleListCompat locales) {
        super.onLocalesChanged(locales);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_commute_setup);

        TextView txtBack = findViewById(R.id.txtBack);
        EditText edtStartHour = findViewById(R.id.edtStartHour);
        EditText edtStartMin = findViewById(R.id.edtStartMin);
        EditText edtEndHour = findViewById(R.id.edtEndHour);
        EditText edtEndMin = findViewById(R.id.edtEndMin);
        Button btnTimeSet = findViewById(R.id.btnTimeSet);

        // 모드 => MODE_PRIVATE (이 앱에서만 사용가능)
        // getSharedPreferences("파일이름",'모드')
        // 모드 => 0 (읽기,쓰기가능)
        SharedPreferences sharedPref = getSharedPreferences("CommuteTime", Context.MODE_PRIVATE);

        // 저장한 값 가져오기
        int startHour = sharedPref.getInt("startHour", -1);
        int startMinute = sharedPref.getInt("startMin", -1);
        int endHour  = sharedPref.getInt("endHour", -1);
        int endMinute = sharedPref.getInt("endMin", -1);

        // 저장한 값 세팅하기
        edtStartHour.setText(Integer.toString(startHour));
        edtStartMin.setText(Integer.toString(startMinute));
        edtEndHour.setText(Integer.toString(endHour));
        edtEndMin.setText(Integer.toString(endMinute));

        // 출퇴근 시간 저장 버튼
        btnTimeSet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // Editor를 preferences에 쓰겠다고 연결
                SharedPreferences.Editor editor = sharedPref.edit();

                // putInt(KEY(String),VALUE(Int))
                editor.putInt("startHour", Integer.parseInt(edtStartHour.getText().toString()));
                editor.putInt("startMin", Integer.parseInt(edtStartMin.getText().toString()));
                editor.putInt("endHour", Integer.parseInt(edtEndHour.getText().toString()));
                editor.putInt("endMin", Integer.parseInt(edtEndMin.getText().toString()));

                // 항상 commit & apply 를 해주어야 저장이 된다.
                editor.apply();

                // 사용자 알림
                Toast.makeText(CommuteSetupActivity.this, "출퇴근 시간이 변경되었습니다", Toast.LENGTH_SHORT).show();

            }
        });

        // 뒤로 가기 버튼
        txtBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

    }
}