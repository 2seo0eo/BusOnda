package com.inhatc.busonda;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import java.util.Calendar;

public class InitialCommuteSetupActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_initial_commute_setup);

        EditText edtStartHour = findViewById(R.id.edtStartHour);
        EditText edtStartMin = findViewById(R.id.edtStartMin);
        EditText edtEndHour = findViewById(R.id.edtEndHour);
        EditText edtEndMin = findViewById(R.id.edtEndMin);
        Button btnTimeSet = findViewById(R.id.btnTimeSet);

        // 버튼 이벤트
        btnTimeSet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                // getSharedPreferences("파일이름",'모드')
                // 모드 => 0 (읽기,쓰기가능)
                // 모드 => MODE_PRIVATE (이 앱에서만 사용가능)
                SharedPreferences sharedPref = getSharedPreferences("CommuteTime", Context.MODE_PRIVATE);

                // Editor를 preferences에 쓰겠다고 연결
                SharedPreferences.Editor editor = sharedPref.edit();

                // putInt(KEY(String),VALUE(Int))
                editor.putInt("startHour", Integer.parseInt(edtStartHour.getText().toString()));
                editor.putInt("startMin", Integer.parseInt(edtStartMin.getText().toString()));
                editor.putInt("endHour", Integer.parseInt(edtEndHour.getText().toString()));
                editor.putInt("endMin", Integer.parseInt(edtEndMin.getText().toString()));

                // 항상 commit & apply 를 해주어야 저장이 된다.
                editor.apply();

                // 설정한 시간대에 맞는 액티비티로 이동
                // 저장한 값 가져오기
                int startHour = sharedPref.getInt("startHour", -1);
                int startMinute = sharedPref.getInt("startMin", -1);
                int endHour  = sharedPref.getInt("endHour", -1);
                int endMinute = sharedPref.getInt("endMin", -1);

                // 현재 시각 가져오기
                Calendar calendar = Calendar.getInstance();
                int currentHour = calendar.get(Calendar.HOUR_OF_DAY); // 24시간 형식
                int currentMinute = calendar.get(Calendar.MINUTE);

                // 출근 시간과 퇴근 시간 비교
                TimeComparator timeComp = new TimeComparator();
                boolean isWorkTime = timeComp.compareTime(startHour, startMinute, endHour, endMinute, currentHour, currentMinute);

                if (isWorkTime) { // 출근 액티비티로 이동
                    Intent commuteIntent = new Intent(getApplicationContext(), CommuteActivity.class);
                    startActivity(commuteIntent);
                    finish();
                } else { // 퇴근 액티비티로 이동
                    Intent LeaveIntent = new Intent(getApplicationContext(), LeaveActivity.class);
                    startActivity(LeaveIntent);
                    finish();
                }
            }
        });

    }
}