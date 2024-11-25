package com.inhatc.busonda;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class BookmarkAdapter extends RecyclerView.Adapter<BookmarkAdapter.ViewHolder> {

    private List<Bookmark> itemList; // 어댑터에 표시할 데이터 목록
    private BookmarkAdapter.OnItemClickListener onItemClickListener; // 아이템 클릭 리스너

    // 클릭 리스너 인터페이스 정의
    public interface OnItemClickListener {
        //void onItemClick(Bookmark item); // 클릭된 아이템을 전달하는 메서드
        void onTextClick(Bookmark item, String clickedTextView); // 클릭된 TextView 정보 전달
    }

    // 리스너 설정 메서드
    public void setOnItemClickListener(BookmarkAdapter.OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    // 생성자: 데이터 목록(itemList)을 초기화
    public BookmarkAdapter(List<Bookmark> itemList) {
        this.itemList = itemList;
    }

    // ViewHolder를 생성하는 메서드
    @NonNull
    @Override
    public BookmarkAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // item_search.xml 레이아웃을 뷰 객체로 변환
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_bookmark, parent, false);
        return new BookmarkAdapter.ViewHolder(view); // 변환된 뷰를 사용해 ViewHolder 생성
    }

    // ViewHolder에 데이터를 바인딩하는 메서드
    @Override
    public void onBindViewHolder(@NonNull BookmarkAdapter.ViewHolder holder, int position) {
        Bookmark item = itemList.get(position); // itemList에서 position에 해당하는 데이터를 가져옴

        // 필요한 3가지 속성만 바인딩
        holder.txtRouteNo.setText(item.getRouteNo());
        holder.txtCommute.setText(item.getCommute());
        holder.txtLeave.setText(item.getLeave());

        // 개별 TextView에 클릭 리스너 설정
        holder.txtCommute.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onTextClick(item, "Commute");
            }
        });

        holder.txtLeave.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onTextClick(item, "Leave");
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
        TextView txtRouteNo;
        TextView txtCommute;
        TextView txtLeave;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtRouteNo = itemView.findViewById(R.id.txtRouteNo);
            txtCommute = itemView.findViewById(R.id.txtCommute);
            txtLeave = itemView.findViewById(R.id.txtLeave);
        }
    }
}
