package com.my.first.facerecognation.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.my.first.facerecognation.R;
import com.my.first.facerecognation.model.EmotionRecord;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class EmotionAdapter extends ListAdapter<EmotionRecord, EmotionAdapter.EmotionViewHolder> {

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

    public EmotionAdapter() {
        super(new DiffUtil.ItemCallback<EmotionRecord>() {
            @Override
            public boolean areItemsTheSame(@NonNull EmotionRecord oldItem, @NonNull EmotionRecord newItem) {
                return oldItem.getId() == newItem.getId();
            }

            @Override
            public boolean areContentsTheSame(@NonNull EmotionRecord oldItem, @NonNull EmotionRecord newItem) {
                return oldItem.getEmotion().equals(newItem.getEmotion()) &&
                        oldItem.getTimestamp() == newItem.getTimestamp();
            }
        });
    }

    @NonNull
    @Override
    public EmotionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_emotion_record, parent, false);
        return new EmotionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EmotionViewHolder holder, int position) {
        EmotionRecord record = getItem(position);
        holder.bind(record);
    }

    class EmotionViewHolder extends RecyclerView.ViewHolder {
        private final TextView emojiText;
        private final TextView emotionName;
        private final TextView timestampText;
        private final TextView confidenceText;

        public EmotionViewHolder(@NonNull View itemView) {
            super(itemView);
            emojiText = itemView.findViewById(R.id.emotionEmoji);
            emotionName = itemView.findViewById(R.id.emotionName);
            timestampText = itemView.findViewById(R.id.timestampText);
            confidenceText = itemView.findViewById(R.id.confidenceText);
        }

        public void bind(EmotionRecord record) {
            emotionName.setText(record.getEmotion());
            emojiText.setText(getEmojiForEmotion(record.getEmotion()));
            timestampText.setText(dateFormat.format(new Date(record.getTimestamp())));
            confidenceText.setText(String.format(Locale.US, "%.0f%%", record.getConfidence() * 100));
        }

        private String getEmojiForEmotion(String emotion) {
            switch (emotion.toLowerCase()) {
                case "happy": return "😊";
                case "sad": return "😢";
                case "angry": return "😠";
                case "fear": return "😨";
                case "surprise": return "😲";
                case "disgust": return "🤢";
                case "confused": return "😕";
                default: return "😐";
            }
        }
    }
}
