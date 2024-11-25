package com.inhatc.busonda;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;

import java.util.Calendar;

public class SplashActivity extends AppCompatActivity {

    Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // 세팅시간 초기화(확인용)
        /*// SharedPreferences 객체를 얻어옵니다.
        SharedPreferences sharedPreferences = getSharedPreferences("CommuteTime", MODE_PRIVATE);

        // SharedPreferences.Editor를 사용하여 모든 데이터를 삭제합니다.
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();  // 모든 데이터 삭제
        editor.apply();  // 변경 사항을 비동기적으로 적용*/

        // 데이터베이스 삭제
        deleteDatabase("favorites_database");

        // 설정한 출퇴근시간 데이터 읽기
        SharedPreferences sharedPref = getSharedPreferences("CommuteTime", Context.MODE_PRIVATE);

        int startHour = sharedPref.getInt("startHour", -1);
        int startMinute = sharedPref.getInt("startMin", -1);
        int endHour  = sharedPref.getInt("endHour", -1);
        int endMinute = sharedPref.getInt("endMin", -1);

        // 로그로 저장된 데이터 확인(확인용)
        Log.d("SplashActivity", "Start Hour: " + startHour);
        Log.d("SplashActivity", "Start Min: " + startMinute);
        Log.d("SplashActivity", "End Hour: " + endHour);
        Log.d("SplashActivity", "End Min: " + endMinute);

        // 첫 실행인 경우 : 2초 후에 출퇴근시간 초기 세팅 액티비티로 전환
        if (startHour == -1) {
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    Intent iComTimeSetIntent = new Intent(getApplicationContext(), InitialCommuteSetupActivity.class);
                    startActivity(iComTimeSetIntent);
                    finish();
                }
            }, 2000);
        } else {
            // 첫 실행이 아닌 경우 : 시간대에 맞는 액티비티로 전환
            // 현재 시각 가져오기
            Calendar calendar = Calendar.getInstance();
            int currentHour = calendar.get(Calendar.HOUR_OF_DAY); // 24시간 형식
            int currentMinute = calendar.get(Calendar.MINUTE);

            // 출근 시간과 퇴근 시간 비교
            TimeComparator timeComp = new TimeComparator();
            boolean isWorkTime = timeComp.compareTime(startHour, startMinute, endHour, endMinute, currentHour, currentMinute);

            // 2초 후에 설정한 시간대에 맞는 액티비티로 전환
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {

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
            }, 2000);
        }
    }
}
