package com.harryscamander.tienlen;

import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.harryscamander.tienlen.ai.BotPlayer;
import com.harryscamander.tienlen.game.TienLenGame;
import com.harryscamander.tienlen.model.Card;
import com.harryscamander.tienlen.model.Combination;
import com.harryscamander.tienlen.model.Player;
import com.harryscamander.tienlen.ui.CardAdapter;
import com.harryscamander.tienlen.ui.FanCardsView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements TienLenGame.Listener {

    private static final long BOT_THINK_DELAY_MS = 1100;
    private static final int STARTING_CARDS = 13;

    private TienLenGame game;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private int roundId = 0;

    private CardAdapter adapter;
    private Player human;

    private FanCardsView[] fanViews;
    private TextView[] fanInfos;
    private LinearLayout llScoreboard;
    private LinearLayout llTableCards;
    private TextView tvTrickInfo;
    private TextView tvStatus;
    private TextView tvBtnSound;
    private Button btnPlay;
    private Button btnPass;
    private Button btnNewRound;

    private ToneGenerator tone;
    private boolean soundOn = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fanViews = new FanCardsView[]{
                findViewById(R.id.fanTop),
                findViewById(R.id.fanLeft),
                findViewById(R.id.fanRight)};
        fanInfos = new TextView[]{
                findViewById(R.id.tvTopInfo),
                findViewById(R.id.tvLeftInfo),
                findViewById(R.id.tvRightInfo)};
        llScoreboard = findViewById(R.id.llScoreboard);
        llTableCards = findViewById(R.id.llTableCards);
        tvTrickInfo = findViewById(R.id.tvTrickInfo);
        tvStatus = findViewById(R.id.tvStatus);
        tvBtnSound = findViewById(R.id.tvBtnSound);
        btnPlay = findViewById(R.id.btnPlay);
        btnPass = findViewById(R.id.btnPass);
        btnNewRound = findViewById(R.id.btnNewRound);

        RecyclerView rvHand = findViewById(R.id.rvHand);
        adapter = new CardAdapter();
        rvHand.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvHand.setAdapter(adapter);

        btnPlay.setOnClickListener(v -> onPlayClicked());
        btnPass.setOnClickListener(v -> onPassClicked());
        btnNewRound.setOnClickListener(v -> startGame());
        findViewById(R.id.tvBtnInfo).setOnClickListener(v -> showRules());
        tvBtnSound.setOnClickListener(v -> {
            soundOn = !soundOn;
            tvBtnSound.setText(soundOn ? "\uD83D\uDD0A" : "\uD83D\uDD07");
        });

        startGame();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (tone != null) {
            tone.release();
            tone = null;
        }
    }

    private void startGame() {
        roundId++;
        handler.removeCallbacksAndMessages(null);

        human = new Player(getString(R.string.you), true);
        List<Player> players = new ArrayList<>();
        players.add(human);
        players.add(new BotPlayer(getString(R.string.bot_1)));
        players.add(new BotPlayer(getString(R.string.bot_2)));
        players.add(new BotPlayer(getString(R.string.bot_3)));

        game = new TienLenGame(players, this);
        btnNewRound.setVisibility(View.GONE);
        btnPlay.setEnabled(false);
        btnPass.setEnabled(false);
        game.startRound();
    }

    private void onPlayClicked() {
        List<Card> selectedCards = adapter.getSelectedCards();
        if (selectedCards.isEmpty()) {
            Toast.makeText(this, R.string.select_cards, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!game.play(human, selectedCards)) {
            Toast.makeText(this, R.string.invalid_play, Toast.LENGTH_SHORT).show();
            beep(ToneGenerator.TONE_PROP_NACK);
        }
    }

    private void onPassClicked() {
        if (!game.pass(human)) {
            Toast.makeText(this, R.string.cannot_pass, Toast.LENGTH_SHORT).show();
        }
    }

    private void showRules() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.rules_title)
                .setMessage(R.string.rules_text)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    private void beep(int toneType) {
        if (!soundOn) {
            return;
        }
        try {
            if (tone == null) {
                tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 80);
            }
            tone.startTone(toneType, 150);
        } catch (RuntimeException e) {
            tone = null;
        }
    }

    private void showComboOnTable(Combination combination) {
        llTableCards.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (Card card : combination.getCards()) {
            View view = inflater.inflate(R.layout.item_card, llTableCards, false);
            TextView rank = view.findViewById(R.id.tvCardRank);
            TextView suit = view.findViewById(R.id.tvCardSuit);
            rank.setText(card.getRank().getLabel());
            suit.setText(card.getSuit().getSymbol());
            int color = ContextCompat.getColor(this,
                    card.getSuit().isRed() ? R.color.suit_red : R.color.suit_black);
            rank.setTextColor(color);
            suit.setTextColor(color);
            llTableCards.addView(view);
        }
    }

    private void rebuildScoreboard() {
        llScoreboard.removeAllViews();
        int colorDelta = ContextCompat.getColor(this, R.color.turn_highlight);
        int colorPlain = ContextCompat.getColor(this, R.color.text_primary);
        for (Player p : game.getPlayers()) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, 2, 0, 2);

            TextView name = new TextView(this);
            name.setText(p.getName());
            name.setTextColor(colorPlain);
            name.setTextSize(13);
            LinearLayout.LayoutParams nameParams =
                    new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            row.addView(name, nameParams);

            TextView total = new TextView(this);
            total.setText(String.valueOf(p.getTotalScore()));
            total.setTextColor(colorPlain);
            total.setTextSize(13);
            total.setMinWidth(40);
            total.setGravity(android.view.Gravity.END);
            row.addView(total);

            TextView delta = new TextView(this);
            delta.setText(formatDelta(p.getLastDelta()));
            delta.setTextColor(p.getLastDelta() > 0 ? colorDelta : colorPlain);
            delta.setTextSize(13);
            delta.setMinWidth(64);
            delta.setGravity(android.view.Gravity.END);
            row.addView(delta);

            llScoreboard.addView(row);
        }
    }

    private String formatDelta(int delta) {
        return delta == 0 ? "0" : String.format("%+d", delta);
    }

    private void updateBotInfo(int botIndex, Player player) {
        fanViews[botIndex].setCount(player.getHand().size());
        fanInfos[botIndex].setText(getString(R.string.cards_left_fmt, player.getHand().size()));
    }

    private void resetBotHighlights() {
        for (TextView info : fanInfos) {
            info.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        }
    }

    @Override
    public void onRoundStarted(List<Player> players, Player starter) {
        adapter.submitList(human.getHand());
        for (int i = 1; i < players.size(); i++) {
            updateBotInfo(i - 1, players.get(i));
        }
        llTableCards.removeAllViews();
        tvTrickInfo.setText(getString(R.string.starts, starter.getName()));
        rebuildScoreboard();
    }

    @Override
    public void onPlayed(Player player, Combination combination) {
        showComboOnTable(combination);
        tvTrickInfo.setText(getString(R.string.played_by, player.getName()));
        beep(ToneGenerator.TONE_PROP_BEEP);
        if (player == human) {
            adapter.submitList(human.getHand());
        } else {
            updateBotInfo(game.getPlayers().indexOf(player) - 1, player);
        }
    }

    @Override
    public void onPassed(Player player) {
        beep(ToneGenerator.TONE_PROP_NACK);
        if (player != human) {
            int index = game.getPlayers().indexOf(player) - 1;
            fanInfos[index].setText(R.string.passed_label);
        }
    }

    @Override
    public void onTurnChanged(Player player, boolean canPass, boolean isFirstMoveOfRound) {
        if (!isFirstMoveOfRound && game.getTable() == null && llTableCards.getChildCount() > 0) {
            llTableCards.removeAllViews();
            tvTrickInfo.setText(R.string.trick_cleared);
        }
        resetBotHighlights();
        if (player == human) {
            tvStatus.setText(isFirstMoveOfRound
                    ? getString(R.string.must_lead_three_spades)
                    : getString(R.string.your_turn));
            btnPlay.setEnabled(true);
            btnPass.setEnabled(canPass);
        } else {
            int index = game.getPlayers().indexOf(player) - 1;
            fanInfos[index].setTextColor(ContextCompat.getColor(this, R.color.turn_highlight));
            tvStatus.setText(getString(R.string.thinking, player.getName()));
            btnPlay.setEnabled(false);
            btnPass.setEnabled(false);
            scheduleBotMove((BotPlayer) player);
        }
    }

    @Override
    public void onRoundEnded(Player winner) {
        handler.removeCallbacksAndMessages(null);
        beep(ToneGenerator.TONE_CDMA_CONFIRM);
        for (Player p : game.getPlayers()) {
            p.addScore(STARTING_CARDS - p.getHand().size());
        }
        rebuildScoreboard();
        tvStatus.setText(getString(R.string.wins_round, winner.getName()));
        tvTrickInfo.setText("");
        btnPlay.setEnabled(false);
        btnPass.setEnabled(false);
        btnNewRound.setVisibility(View.VISIBLE);
        Toast.makeText(this, getString(R.string.wins_round, winner.getName()), Toast.LENGTH_LONG).show();
    }

    private void scheduleBotMove(BotPlayer bot) {
        final int rid = roundId;
        handler.postDelayed(() -> {
            if (rid != roundId || game.isRoundOver() || game.getCurrentPlayer() != bot) {
                return;
            }
            List<Card> move = bot.chooseMove(game.getTable(), game.isFirstMoveOfRound());
            if (move != null) {
                game.play(bot, move);
            } else {
                game.pass(bot);
            }
        }, BOT_THINK_DELAY_MS);
    }
}
