package id.icapps.savera.adapter;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import id.icapps.savera.R;
import id.icapps.savera.model.P5MQuestion;

public class P5MAdapter extends RecyclerView.Adapter<P5MAdapter.ViewHolder> {
    private final List<P5MQuestion> questions;

    public P5MAdapter(List<P5MQuestion> questions) {
        this.questions = questions;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_p5m_question, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        P5MQuestion question = questions.get(position);
        holder.tvQuestion.setText((position + 1) + ". " + question.getQuestion());
        holder.tvQuestionScore.setText("Bobot " + question.getMaxScore());

        // Hide all input types first
        holder.radioGroup.setVisibility(View.GONE);
        holder.checkboxContainer.setVisibility(View.GONE);
        holder.etAnswer.setVisibility(View.GONE);
        holder.etAnswer.setText("");

        switch (question.getType()) {
            case "radio":
                holder.radioGroup.setVisibility(View.VISIBLE);
                holder.radioGroup.removeAllViews();
                for (int i = 0; i < question.getOptions().length; i++) {
                    RadioButton radioButton = new RadioButton(holder.itemView.getContext());
                    radioButton.setText(question.getOptions()[i]);
                    radioButton.setId(View.generateViewId());
                    if (question.getOptions()[i].equals(question.getAnswer())) {
                        radioButton.setChecked(true);
                    }
                    
                    final int optionIndex = i;
                    radioButton.setOnClickListener(v -> 
                        question.setAnswer(question.getOptions()[optionIndex])
                    );
                    
                    holder.radioGroup.addView(radioButton);
                }
                break;

            case "checkbox":
                holder.checkboxContainer.setVisibility(View.VISIBLE);
                holder.checkboxContainer.removeAllViews();
                List<String> selectedAnswers = new ArrayList<>();
                
                for (String option : question.getOptions()) {
                    CheckBox checkBox = new CheckBox(holder.itemView.getContext());
                    checkBox.setText(option);
                    checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                        if (isChecked) {
                            selectedAnswers.add(option);
                        } else {
                            selectedAnswers.remove(option);
                        }
                        question.setAnswer(String.join(", ", selectedAnswers));
                    });
                    holder.checkboxContainer.addView(checkBox);
                }
                break;

            case "text":
                holder.etAnswer.setVisibility(View.VISIBLE);
                holder.etAnswer.setText(question.getAnswer());
                holder.etAnswer.setTag(question.getId());
                holder.etAnswer.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        Object tag = holder.etAnswer.getTag();
                        if (tag != null && ((Integer) tag) == question.getId()) {
                            question.setAnswer(s.toString());
                        }
                    }

                    @Override
                    public void afterTextChanged(Editable s) {}
                });
                break;
        }
    }

    @Override
    public int getItemCount() {
        return questions.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvQuestion;
        TextView tvQuestionScore;
        RadioGroup radioGroup;
        LinearLayout checkboxContainer;
        EditText etAnswer;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvQuestion = itemView.findViewById(R.id.tvQuestion);
            tvQuestionScore = itemView.findViewById(R.id.tvQuestionScore);
            radioGroup = itemView.findViewById(R.id.radioGroup);
            checkboxContainer = itemView.findViewById(R.id.checkboxContainer);
            etAnswer = itemView.findViewById(R.id.etAnswer);
        }
    }
}
