package com.example.enaturelog2;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.label.ImageLabel;
import com.google.mlkit.vision.label.ImageLabeler;
import com.google.mlkit.vision.label.ImageLabeling;
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions;

import java.io.InputStream;
import java.util.List;

public class PhotoRecyclerAdapter extends RecyclerView.Adapter<PhotoRecyclerAdapter.PhotoViewHolder> {

    private Context context;
    private List<Photo> photos;

    public PhotoRecyclerAdapter(Context context, List<Photo> photos) {
        this.context = context;
        this.photos = photos;
    }

    @NonNull
    @Override
    public PhotoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.gallery_item, parent, false);
        return new PhotoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PhotoViewHolder holder, int position) {
        Photo photo = photos.get(position);

        Bitmap bitmap = null;
        if (photo.getFilePath() != null && !photo.getFilePath().isEmpty()) {
            String path = photo.getFilePath();
            if (path.startsWith("content://")) {
                try {
                    Uri uri = Uri.parse(path);
                    InputStream inputStream = context.getContentResolver().openInputStream(uri);
                    bitmap = BitmapFactory.decodeStream(inputStream);
                    holder.imageView.setImageBitmap(bitmap);
                } catch (Exception e) {
                    e.printStackTrace();
                    holder.imageView.setImageResource(android.R.drawable.ic_menu_report_image);
                }
            } else {
                bitmap = BitmapFactory.decodeFile(path);
                holder.imageView.setImageBitmap(bitmap);
            }
        } else {
            holder.imageView.setImageResource(android.R.drawable.ic_menu_report_image);
        }

        // Build metadata
        StringBuilder meta = new StringBuilder();
        if (photo.getUserName() != null && !photo.getUserName().isEmpty()) {
            meta.append("Name: ").append(photo.getUserName()).append("\n");
        }
        meta.append("Lat: ").append(photo.getLatitude() == null ? "N/A" : photo.getLatitude())
                .append(", Lng: ").append(photo.getLongitude() == null ? "N/A" : photo.getLongitude())
                .append("\n");

        if (photo.getLabels() != null && !photo.getLabels().isEmpty()) {
            meta.append("Labels: ").append(photo.getLabels()).append("\n");
        }

        holder.metaText.setText(meta.toString().trim());

        // Run ML Kit labeling if needed
        if (bitmap != null && (photo.getLabels() == null || photo.getLabels().isEmpty())) {
            InputImage image = InputImage.fromBitmap(bitmap, 0);
            ImageLabeler labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS);

            labeler.process(image)
                    .addOnSuccessListener(labels -> {
                        StringBuilder labelString = new StringBuilder();
                        for (ImageLabel label : labels) {
                            labelString.append(label.getText()).append(", ");
                        }
                        String labelsResult = labelString.toString().replaceAll(", $", "");
                        photo.setLabels(labelsResult);

                        holder.metaText.setText(meta.toString().trim() +
                                (labelsResult.isEmpty() ? "" : "\nLabels: " + labelsResult));
                    })
                    .addOnFailureListener(Throwable::printStackTrace);
        }
    }

    @Override
    public int getItemCount() {
        return photos.size();
    }

    static class PhotoViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView metaText;

        public PhotoViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.photoImage);
            metaText = itemView.findViewById(R.id.photoMeta);
        }
    }
}