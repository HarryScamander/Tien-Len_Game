package com.harryscamander.tienlen;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.harryscamander.tienlen.ai.BotPlayer;
import com.harryscamander.tienlen.game.TienLenGame;
import com.harryscamander.tienlen.model.Card;
import com.harryscamander.tienlen.model.Combination;
import com.harryscamander.tienlen.model.Player;
import com.harryscamander.tienlen.ui.CardAdapter;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements TienLenGame.Listener {

    private static final long BOT_THINK_DELAY_MS = 1100;

    private TienLenGame game;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private int roundId = 0;

    private CardAdapter adapter;
    private Player human;

    private TextView tvTable;
    private TextView tvTrickInfo;
    private TextView tvStatus;
    private TextView[] botCounts;
    private TextView[] botPlays;
    private LinearLayout[] botPanels;
    private Button btnPlay;
    private Button btnPass;
    private Button btnNewRound;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvTable = findViewById(R.id.tvTable);
        tvTrickInfo = findViewById(R.id.tvTrickInfo);
        tvStatus = findViewById(R.id.tvStatus);
        btnPlay = findViewById(R.id.btnPlay);
        btnPass = findViewById(R.id.btnPass);
        btnNewRound = findViewById(R.id.btnNewRound);

        botPanels = new LinearLayout[]{
                findViewById(R.id.botPanel1),
                findViewById(R.id.botPanel2),
                findViewById(R.id.botPanel3)};
        botCounts = new TextView[]{
                findViewById(R.id.botCount1),
                findViewById(R.id.botCount2),
                findViewById(R.id.botCount3)};
        botPlays = new TextView[]{
                findViewById(R.id.botPlay1),
                findViewById(R.id.botPlay2),
                findViewById(R.id.botPlay3)};

        RecyclerView rvHand = findViewById(R.id.rvHand);
        adapter = new CardAdapter();
        rvHand.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvHand.setAdapter(adapter);

        btnPlay.setOnClickListener(v -> onPlayClicked());
        btnPass.setOnClickListener(v -> onPassClicked());
        btnNewRound.setOnClickListener(v -> startGame());

        startGame();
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
        }
    }

    private void onPassClicked() {
        if (!game.pass(human)) {
            Toast.makeText(this, R.string.cannot_pass, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRoundStarted(List<Player> players, Player starter) {
        adapter.submitList(human.getHand());
        for (int i = 1; i < players.size(); i++) {
            botCounts[i - 1].setText(getString(R.string.empty_hand, players.get(i).getHand().size()));
            botPlays[i - 1].setText("");
        }
        tvTable.setText("—");
        tvTrickInfo.setText(getString(R.string.starts, starter.getName()));
    }

    @Override
    public void onPlayed(Player player, Combination combination) {
        tvTable.setText(combination.toString());
        tvTrickInfo.setText(getString(R.string.played_by, player.getName()));
        if (player == human) {
            adapter.submitList(human.getHand());
        } else {
            int index = game.getPlayers().indexOf(player) - 1;
            botPlays[index].setText(combination.toString());
            botCounts[index].setText(getString(R.string.empty_hand, player.getHand().size()));
        }
    }

    @Override
    public void onPassed(Player player) {
        if (player != human) {
            int index = game.getPlayers().indexOf(player) - 1;
            botPlays[index].setText(R.string.passed_label);
        }
    }

    @Override
    public void onTurnChanged(Player player, boolean canPass, boolean isFirstMoveOfRound) {
        for (LinearLayout panel : botPanels) {
            panel.setBackground(null);
        }
        if (player == human) {
            tvStatus.setText(isFirstMoveOfRound
                    ? getString(R.string.must_lead_three_spades)
                    : getString(R.string.your_turn));
            btnPlay.setEnabled(true);
            btnPass.setEnabled(canPass);
        } else {
            int index = game.getPlayers().indexOf(player) - 1;
            botPanels[index].setBackgroundResource(R.drawable.turn_highlight_bg);
            tvStatus.setText(getString(R.string.thinking, player.getName()));
            btnPlay.setEnabled(false);
            btnPass.setEnabled(false);
            scheduleBotMove((BotPlayer) player);
        }
    }

    @Override
    public void onRoundEnded(Player winner) {
        handler.removeCallbacksAndMessages(null);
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
