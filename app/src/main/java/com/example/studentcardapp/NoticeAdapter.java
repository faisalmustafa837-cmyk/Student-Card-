package com.example.studentcardapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView Adapter displaying synced Web Service notices loaded from SQLite
 * via StudentContentProvider.
 */
public class NoticeAdapter extends RecyclerView.Adapter<NoticeAdapter.NoticeViewHolder> {

    private final List<Notice> notices = new ArrayList<>();

    public void submitList(List<Notice> newNotices) {
        notices.clear();
        if (newNotices != null) {
            notices.addAll(newNotices);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoticeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_notice, parent, false);
        return new NoticeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoticeViewHolder holder, int position) {
        Notice notice = notices.get(position);
        holder.tvTitle.setText(notice.getTitle());
        holder.tvBody.setText(notice.getBody());
        holder.tvAuthor.setText(notice.getAuthor());
        holder.tvTimestamp.setText(notice.getSyncedAt());
    }

    @Override
    public int getItemCount() {
        return notices.size();
    }

    static class NoticeViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTitle;
        final TextView tvBody;
        final TextView tvAuthor;
        final TextView tvTimestamp;

        NoticeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvNoticeTitle);
            tvBody = itemView.findViewById(R.id.tvNoticeBody);
            tvAuthor = itemView.findViewById(R.id.tvNoticeAuthor);
            tvTimestamp = itemView.findViewById(R.id.tvNoticeTimestamp);
        }
    }
}
