package com.example.finalbuilding.adapters;

import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.finalbuilding.R;
import java.io.File;
import java.util.List;

public class GalleryAdapter extends RecyclerView.Adapter<GalleryAdapter.ViewHolder> {
    
    public static class GalleryItem {
        public String path;
        public String projectName;
        public String timestamp;

        public GalleryItem(String path, String projectName, String timestamp) {
            this.path = path;
            this.projectName = projectName;
            this.timestamp = timestamp;
        }
    }

    private List<GalleryItem> items;

    public GalleryAdapter(List<GalleryItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_gallery_image, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GalleryItem item = items.get(position);
        holder.tvProject.setText(item.projectName);
        holder.tvDate.setText("Captured: " + item.timestamp);
        
        File imgFile = new File(item.path);
        if (imgFile.exists()) {
            holder.imageView.setImageBitmap(BitmapFactory.decodeFile(imgFile.getAbsolutePath()));
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView tvProject, tvDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.ivGalleryImage);
            tvProject = itemView.findViewById(R.id.tvGalleryProjectName);
            tvDate = itemView.findViewById(R.id.tvGalleryDate);
        }
    }
}
