package com.harryscamander.tienlen.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.harryscamander.tienlen.R;
import com.harryscamander.tienlen.model.Card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CardAdapter extends RecyclerView.Adapter<CardAdapter.CardViewHolder> {

    private final List<Card> cards = new ArrayList<>();
    private final Set<Integer> selected = new HashSet<>();

    @NonNull
    @Override
    public CardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_card, parent, false);
        return new CardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CardViewHolder holder, int position) {
        Card card = cards.get(position);
        holder.tvRank.setText(card.getRank().getLabel());
        holder.tvSuit.setText(card.getSuit().getSymbol());
        int color = ContextCompat.getColor(holder.itemView.getContext(),
                card.getSuit().isRed() ? R.color.suit_red : R.color.suit_black);
        holder.tvRank.setTextColor(color);
        holder.tvSuit.setTextColor(color);
        boolean isSelected = selected.contains(position);
        holder.cardFace.setBackgroundResource(isSelected
                ? R.drawable.card_bg_selected : R.drawable.card_bg);
        holder.itemView.setTranslationY(isSelected ? -14f : 0f);
        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                toggle(pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return cards.size();
    }

    public void submitList(List<Card> newCards) {
        cards.clear();
        cards.addAll(newCards);
        selected.clear();
        notifyDataSetChanged();
    }

    public void toggle(int position) {
        if (selected.contains(position)) {
            selected.remove(position);
        } else {
            selected.add(position);
        }
        notifyItemChanged(position);
    }

    public List<Card> getSelectedCards() {
        List<Card> result = new ArrayList<>();
        for (int i = 0; i < cards.size(); i++) {
            if (selected.contains(i)) {
                result.add(cards.get(i));
            }
        }
        Collections.sort(result);
        return result;
    }

    static class CardViewHolder extends RecyclerView.ViewHolder {
        final LinearLayout cardFace;
        final TextView tvRank;
        final TextView tvSuit;

        CardViewHolder(@NonNull View itemView) {
            super(itemView);
            cardFace = itemView.findViewById(R.id.cardFace);
            tvRank = itemView.findViewById(R.id.tvCardRank);
            tvSuit = itemView.findViewById(R.id.tvCardSuit);
        }
    }
}
