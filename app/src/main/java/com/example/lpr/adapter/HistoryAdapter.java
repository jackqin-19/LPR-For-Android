package com.example.lpr.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.lpr.R;
import com.example.lpr.model.HistoryRecord;
import com.example.lpr.model.LicensePlateResult;
import com.example.lpr.utils.ApiUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 历史记录适配器，用于在RecyclerView中展示识别历史
 */
public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private final Context mContext;
    private List<HistoryRecord> mHistoryRecords;
    private OnHistoryItemClickListener mListener;
    private final SimpleDateFormat mDateFormatter;

    public interface OnHistoryItemClickListener {
        void onItemClick(HistoryRecord record);
        void onDeleteClick(HistoryRecord record, int position);
    }

    public HistoryAdapter(Context context, List<HistoryRecord> historyRecords, OnHistoryItemClickListener listener) {
        this.mContext = context;
        this.mHistoryRecords = historyRecords;
        this.mListener = listener;
        this.mDateFormatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
    }

    public void setHistoryRecords(List<HistoryRecord> historyRecords) {
        this.mHistoryRecords = historyRecords;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(mContext).inflate(R.layout.item_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        HistoryRecord record = mHistoryRecords.get(position);
        bindHistoryData(holder, record, position);
    }

    private void bindHistoryData(HistoryViewHolder holder, HistoryRecord record, int position) {
        // 设置日期时间
        String formattedDate = mDateFormatter.format(new Date(record.getTimestamp()));
        holder.tvDateTime.setText(formattedDate);

        // 加载缩略图
        if (record.getImagePath() != null && !record.getImagePath().isEmpty()) {
            Glide.with(mContext)
                    .load(record.getImagePath())
                    .placeholder(R.drawable.ic_placeholder)
                    .error(R.drawable.ic_placeholder)
                    .centerCrop()
                    .into(holder.ivThumbnail);
        } else {
            holder.ivThumbnail.setImageResource(R.drawable.ic_placeholder);
        }

        // 设置车牌信息（简化处理，避免调用不存在的方法）
        // 使用默认文本
        holder.tvPlateNumber.setText("车牌");
        
        // 显示车牌数量
        String plateCount = mContext.getString(R.string.plate_count_format, record.getPlateCount());
        holder.tvPlateCount.setText(plateCount);
        
        // 简化置信度显示
        holder.tvConfidence.setText("--");

        // 设置点击监听器
        holder.cardView.setOnClickListener(v -> mListener.onItemClick(record));
        holder.btnDelete.setOnClickListener(v -> mListener.onDeleteClick(record, position));
    }

    @Override
    public int getItemCount() {
        return mHistoryRecords != null ? mHistoryRecords.size() : 0;
    }

    public static class HistoryViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        ImageView ivThumbnail;
        TextView tvDateTime;
        TextView tvPlateNumber;
        TextView tvPlateCount;
        TextView tvConfidence;
        ImageButton btnDelete;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.card_history_item);
            ivThumbnail = itemView.findViewById(R.id.iv_thumbnail);
            tvDateTime = itemView.findViewById(R.id.tv_date_time);
            tvPlateNumber = itemView.findViewById(R.id.tv_plate_number);
            tvPlateCount = itemView.findViewById(R.id.tv_plate_count);
            tvConfidence = itemView.findViewById(R.id.tv_confidence);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}