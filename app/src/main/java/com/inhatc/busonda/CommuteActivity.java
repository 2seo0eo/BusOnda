package com.inhatc.busonda;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.BufferedReader;
import java.io.Console;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.stream.Collectors;

public class CommuteActivity extends AppCompatActivity {

    private String strServiceUrl, strServiceKey, strBstopId;
    private StringBuilder strUrl;

    private RecyclerView recyclerView;
    private StopAdapter stopAdapter;
    private List<Stop> stopList;

    private FavoriteDatabase favoriteDatabase;
    private FavoriteDao favoriteDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_commute);

        stopList = new ArrayList<>();

        TextView txtSetup = findViewById(R.id.txtSetup);
        TextView txtSearch = findViewById(R.id.txtBusStopSearch);
        ImageView imgLeave = findViewById(R.id.imgLeave);
        ImageView imgCommute = findViewById(R.id.imgCommute);

        recyclerView = findViewById(R.id.rviewETA);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Room Database 초기화
        favoriteDatabase = favoriteDatabase.getDatabase(this);
        favoriteDao = favoriteDatabase.favoriteDao();

        // 출근 상태 데이터 로드하기
        new LoadCommuteDataTask().execute();

        // 정류장 검색 클릭시 검색 액티비티로 이동
        txtSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent searchIntent = new Intent(getApplicationContext(), SearchActivity.class);
                startActivity(searchIntent);
            }
        });

        // 설정 버튼 클릭시 설정 액티비티로 이동
        txtSetup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent comTimeSetIntent = new Intent(getApplicationContext(), CommuteSetupActivity.class);
                startActivity(comTimeSetIntent);
            }
        });

        // 퇴근 아이콘 클릭시 퇴근 액티비티로 이동
        imgLeave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent leaveIntent = new Intent(getApplicationContext(), LeaveActivity.class);
                startActivity(leaveIntent);
                finish();
            }
        });

        // 출근 아이콘 클릭시 새로고침
        imgCommute.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 현재 액티비티를 다시 시작
                Intent intent = getIntent();
                finish(); // 현재 액티비티 종료
                startActivity(intent); // 새로 시작
            }
        });

    }

    // 출근 상태의 버스정류장 아이디 리스트 중복 제거하는 메소드
    public static List<String> removeDuplicatesWithStream(List<String> bstopIds) {
        if (bstopIds == null) {
            return new ArrayList<>(); // null 처리
        }
        return bstopIds.stream().distinct().collect(Collectors.toList());
    }

    // AsyncTask로 출근 상태 데이터 조회하고 리사이클러뷰에 지정하는 메소드
    private class LoadCommuteDataTask extends AsyncTask<Void, Void, List<Favorite>> {
        @Override
        protected List<Favorite> doInBackground(Void... voids) {

            // 데이터베이스에서 출근 상태 데이터 가져오기
            List<Favorite> favorites = favoriteDao.getFavoritesByCommute("출근");
            return favorites;

        }

        @Override
        protected void onPostExecute(List<Favorite> favorites) {

            // 버스 정류장 아이디 리스트
            List<String> bstopIds = new ArrayList<>();

            // 버스 정류장 아이디만 리스트에 추가한다.
            if (favorites != null && !favorites.isEmpty()) {
                for (Favorite favorite : favorites) {
                    bstopIds.add(favorite.getBstop_id()); // 모든 bstopId를 리스트에 추가
                }
            }

            if (bstopIds != null && !bstopIds.isEmpty()) {
                // 버스 정류장 아이디 리스트의 중복을 제거한다.
                List<String> uniqueBstopIds = removeDuplicatesWithStream(bstopIds);

                int totalRequests = uniqueBstopIds.size();
                CountDownLatch latch = new CountDownLatch(totalRequests);

                // API 호출 URL 생성 및 실행
                for (String bstopId : uniqueBstopIds) {
                    StringBuilder strUrl = new StringBuilder();
                    strServiceUrl = "http://apis.data.go.kr/6280000/busArrivalService/getAllRouteBusArrivalList";
                    strServiceKey = "A3hBOoa8NNd4pM1EXT%2B%2FMBg3dMHNTOmgLUArj6N8nLKDnlgVKKhDp0Jy2LjS1Ewzcp%2FtcFwwqMKikUJmNFAKFQ%3D%3D";

                    strUrl.append(strServiceUrl);
                    strUrl.append("?ServiceKey=" + strServiceKey);
                    strUrl.append("&bstopId=" + bstopId);
                    strUrl.append("&numOfRows=20&pageNo=1");

                    // bstopId에 해당하는 Favorite만 뽑아내기
                    List<Favorite> bstopId_favorites = new ArrayList<>();

                    for(Favorite favorit : favorites) {
                        if(favorit.getBstop_id().equals(bstopId)){
                            bstopId_favorites.add(favorit);
                        }
                    }

                    // Favorite 객체를 전달하며 각 bstopId에 대해 API 호출하는 AsyncTask 실행
                    // 각 요청 완료 후 latch 카운트를 감소시킴
                    new DownloadWebpageTask(bstopId_favorites, latch).execute(strUrl.toString());
                }

                // 모든 요청이 완료될 때까지 기다림
                new Thread(() -> {
                    try {
                        latch.await(); // 모든 작업이 끝날 때까지 대기
                        runOnUiThread(() -> {
                            // 어댑터에 초기화 및 클릭 리스너 설정
                            stopAdapter = new StopAdapter(getApplicationContext(), stopList);

                            // 어댑터를 RecyclerView에 설정
                            recyclerView.setAdapter(stopAdapter);
                        });
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }).start();
            } else {
                Toast.makeText(CommuteActivity.this, "No commute data found.", Toast.LENGTH_SHORT).show();
            }

        }
    }

    // json 데이터를 가져온 후 파싱하여 리사이클러뷰에 띄울 아이템을 축적하는 메소드
    private class DownloadWebpageTask extends AsyncTask<String, Void, String> {

        private List<Favorite> favList; // bStopid에 해당하는 routeid를 위한 Favorite 객체
        private CountDownLatch latch;

        public DownloadWebpageTask(List<Favorite> favList, CountDownLatch latch ) {
            this.favList = favList;
            this.latch = latch;
        }

        @Override
        protected String doInBackground(String... urls){
            try {
                String strData = downloadUrl((String)urls[0]);
                return strData;
            } catch (IOException e){
                return "Fail download!";
            }
        }

        // 파싱하는 부분
        protected void onPostExecute(String result) {

            String strBStopNm = favList.get(0).getBstop_nm();

            List<ETA> etaList = new ArrayList<>();

            String strResultCode = "";
            String strRouteId = "";
            String strRStopCnt = "";
            String strArrTime = "";
            String strCongestion = "";

            boolean bSet_ResultCode = false;
            boolean bSet_RouteId = false;
            boolean bSet_RStopCnt = false;
            boolean bSet_ArrTime = false;
            boolean bSet_Congestion = false;

            try {
                XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
                factory.setNamespaceAware(true);
                XmlPullParser xpp = factory.newPullParser();

                xpp.setInput(new StringReader(result));
                int eventType = xpp.getEventType();

                while (eventType != XmlPullParser.END_DOCUMENT){
                    if(eventType == XmlPullParser.START_DOCUMENT){
                        ;
                    } else if (eventType == XmlPullParser.START_TAG) {
                        String tag_name = xpp.getName();
                        if(tag_name.equals("resultCode")) bSet_ResultCode = true;
                        if(tag_name.equals("ROUTEID")) bSet_RouteId = true;
                        if(tag_name.equals("REST_STOP_COUNT")) bSet_RStopCnt = true;
                        if(tag_name.equals("ARRIVALESTIMATETIME")) bSet_ArrTime = true;
                        if(tag_name.equals("CONGESTION")) bSet_Congestion = true;
                    } else if (eventType == XmlPullParser.TEXT) {
                        if(bSet_ResultCode){
                            strResultCode = xpp.getText();
                            bSet_ResultCode = false;
                        }
                        if(strResultCode.equals("0")){
                            if(bSet_RouteId) {
                                strRouteId = xpp.getText();
                                bSet_RouteId = false;

                                // DB에서 가져온 리스트에 존재하는 노선인 경우에만 리스트에 저장
                                for(Favorite fav : favList){
                                    if(fav.getRoute_id().equals(strRouteId)){
                                        etaList.add(new ETA(fav.getRoute_no(), strRStopCnt, strArrTime, strCongestion));
                                    }
                                }

                            }
                            if(bSet_RStopCnt) {
                                strRStopCnt = xpp.getText() + "개 전";
                                bSet_RStopCnt = false;
                            }
                            if(bSet_ArrTime) {
                                strArrTime = xpp.getText();
                                strArrTime = (Integer.parseInt(strArrTime) / 60) + "분 "
                                        + (Integer.parseInt(strArrTime) % 60) + "초";
                                bSet_ArrTime = false;
                            }
                            if(bSet_Congestion) {
                                strCongestion = xpp.getText();
                                switch (strCongestion){
                                    case "1":
                                        strCongestion = "여유";
                                        break;
                                    case "2":
                                        strCongestion = "보통";
                                        break;
                                    case "3":
                                        strCongestion = "혼잡";
                                        break;
                                    default:
                                        strCongestion="사용안함";
                                }
                                bSet_Congestion = false;
                            }
                        }
                    } else if (eventType == XmlPullParser.END_TAG) {
                        ;
                    }
                    eventType = xpp.next();
                }
            } catch (Exception e){
                Log.d("CommuteActivity", e.getMessage());
            }

            // 데이터 누적
            synchronized (stopList) {
                //Stop 객체 리스트에 저장해야한다.
                //하나의 정류장명에 ETA 리스트가 들어가도록
                stopList.add(new Stop(strBStopNm, etaList)); // 파싱된 데이터 추가
            }

            // 작업 완료 신호
            latch.countDown();
        }

        // json 데이터 전체를 가져오는 메소드
        private String downloadUrl(String myUrl) throws IOException{
            String strLine = null;
            String strPage = "";

            HttpURLConnection urlConn = null;
            try {
                URL url = new URL(myUrl);
                urlConn = (HttpURLConnection) url.openConnection();
                urlConn.setRequestMethod("GET");
                urlConn.setRequestProperty("Content-type", "application/json");

                BufferedReader bufReader;
                bufReader = new BufferedReader(new InputStreamReader(urlConn.getInputStream()));

                while ((strLine = bufReader.readLine()) != null){
                    strPage += strLine;
                }
                return strPage;
            } finally {
                urlConn.disconnect();
            }
        }
    }
}

