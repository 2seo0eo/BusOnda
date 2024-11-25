package com.inhatc.busonda;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class SearchAdapter extends RecyclerView.Adapter<SearchAdapter.ViewHolder> {

    private List<Search> itemList; // 어댑터에 표시할 데이터 목록
    private OnItemClickListener onItemClickListener; // 아이템 클릭 리스너

    // 클릭 리스너 인터페이스 정의
    public interface OnItemClickListener {
        void onItemClick(Search item); // 클릭된 아이템을 전달하는 메서드
    }

    // 리스너 설정 메서드
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    // 생성자: 데이터 목록(itemList)을 초기화
    public SearchAdapter(List<Search> itemList) {
        this.itemList = itemList;
    }

    // ViewHolder를 생성하는 메서드
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // item_search.xml 레이아웃을 뷰 객체로 변환
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_search, parent, false);
        return new ViewHolder(view); // 변환된 뷰를 사용해 ViewHolder 생성
    }

    // ViewHolder에 데이터를 바인딩하는 메서드
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Search item = itemList.get(position); // itemList에서 position에 해당하는 데이터를 가져옴
        holder.txtBstopNm.setText(item.getbStopNm()); // 정류장 이름 설정
        holder.txtBstopId.setText(item.getbStopID()); // 정류장 ID 설정

        // 각 아이템에 클릭 이벤트 설정
        holder.itemView.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(item); // 클릭된 아이템을 리스너에 전달
            }
        });
    }

    // RecyclerView의 아이템 총 개수를 반환
    @Override
    public int getItemCount() {
        return itemList.size();
    }

    // ViewHolder 클래스: 각 RecyclerView 아이템을 재사용할 수 있도록 관리
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtBstopNm; // 정류장 이름을 표시하는 TextView
        TextView txtBstopId; // 정류장 ID를 표시하는 TextView

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtBstopNm = itemView.findViewById(R.id.txtBstopNm); // item_search.xml에서 정류장 이름 TextView를 연결
            txtBstopId = itemView.findViewById(R.id.txtBstopId); // item_search.xml에서 정류장 ID TextView를 연결
        }
    }
}
