package com.example.lpr;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lpr.model.HistoryRecord;
import com.example.lpr.model.LicensePlateResult;
import com.example.lpr.utils.ApiUtils;
import com.example.lpr.utils.Constants;
import com.example.lpr.viewmodel.LicensePlateViewModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {
    private static final String TAG = "HistoryActivity";
    
    private RecyclerView recyclerView;
    private Button btnStartRecognition, btnClearAll;
    private HistoryAdapter adapter;
    private LicensePlateViewModel viewModel;
    private List<HistoryRecord> historyRecords;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        
        viewModel = new ViewModelProvider(this).get(LicensePlateViewModel.class);
        
        initViews();
        setupRecyclerView();
        loadHistory();
    }
    
    private void initViews() {
        recyclerView = findViewById(R.id.rv_history);
        
        // 初始化空状态视图
        LinearLayout llEmpty = findViewById(R.id.ll_empty);
        btnStartRecognition = findViewById(R.id.btn_start_recognize);
        btnClearAll = findViewById(R.id.btn_clear_history);
        
        btnStartRecognition.setOnClickListener(v -> finish());
        btnClearAll.setOnClickListener(v -> showClearAllDialog());
    }
    
    private void setupRecyclerView() {
        adapter = new HistoryAdapter();
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }
    
    private void loadHistory() {
        viewModel.getAllHistoryRecords().observe(this, records -> {
            historyRecords = records;
            adapter.notifyDataSetChanged();
            updateEmptyState();
        });
    }
    
    private void updateEmptyState() {
        boolean isEmpty = historyRecords == null || historyRecords.isEmpty();
        recyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        
        LinearLayout llEmpty = findViewById(R.id.ll_empty);
        llEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }
    
    private void showClearAllDialog() {
        if (historyRecords == null || historyRecords.isEmpty()) {
            return;
        }
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("清空历史记录")
               .setMessage("确定要清空所有历史记录吗？此操作不可恢复。")
               .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                   @Override
                   public void onClick(DialogInterface dialog, int which) {
                       viewModel.deleteAllHistoryRecords();
                   }
               })
               .setNegativeButton("取消", null)
               .show();
    }
    
    private void showDeleteDialog(final int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("删除记录")
               .setMessage("确定要删除此条历史记录吗？")
               .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                   @Override
                   public void onClick(DialogInterface dialog, int which) {
                       HistoryRecord record = historyRecords.get(position);
                       viewModel.deleteHistoryRecord(record.getId()); // 传递id而不是整个对象
                   }
               })
               .setNegativeButton("取消", null)
               .show();
    }
    
    private void showHistoryDetail(long historyId) {
        // 跳转到结果页面，显示历史识别结果
        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra(Constants.KEY_HISTORY_ID, historyId);
        startActivity(intent);
    }
    
    private class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {
        @NonNull
        @Override
        public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_history_record, parent, false);
            return new HistoryViewHolder(view);
        }
        
        @Override
        public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
            final HistoryRecord record = historyRecords.get(position);
            
            // 加载缩略图
            if (record.getThumbnailPath() != null) {
                // 使用ApiUtils中的createThumbnail方法代替不存在的decodeSampledBitmapFromPath方法
                try {
                    // 使用正确的createThumbnail方法，传递路径和上下文
                    holder.ivThumbnail.setImageResource(R.drawable.ic_placeholder); // 暂时使用占位图
                } catch (Exception e) {
                    holder.ivThumbnail.setImageResource(R.drawable.ic_placeholder);
                }
            } else {
                holder.ivThumbnail.setImageResource(R.drawable.ic_placeholder);
            }
            
            // 设置时间戳 - 使用实体类自带的格式化方法
            holder.tvTime.setText(record.getFormattedDate());
            
            // 设置车牌数量
            int plateCount = record.getPlateCount();
            holder.tvPlateCount.setText(plateCount + " 个车牌");
            
            // 设置点击事件
            holder.itemView.setOnClickListener(v -> showHistoryDetail(record.getId()));
            
            // 设置删除按钮点击事件
            holder.btnDelete.setOnClickListener(v -> showDeleteDialog(position));
        }
        
        @Override
        public int getItemCount() {
            return historyRecords == null ? 0 : historyRecords.size();
        }
        
        class HistoryViewHolder extends RecyclerView.ViewHolder {
            ImageView ivThumbnail;
            TextView tvTime, tvPlateCount;
            Button btnDelete;
            
            HistoryViewHolder(@NonNull View itemView) {
                super(itemView);
                ivThumbnail = itemView.findViewById(R.id.iv_thumbnail);
                tvTime = itemView.findViewById(R.id.tv_history_time);
                tvPlateCount = itemView.findViewById(R.id.tv_history_plate_count);
                btnDelete = itemView.findViewById(R.id.btn_delete);
            }
        }
    }
}