package com.example.myapplication;


import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    private LinearLayout layoutWelcome;
    private LinearLayout layoutGame;
    private LinearLayout layoutWin;
    private GridLayout gridBoard;
    private TextView tvStatus;
    private TextView tvWinSummary;

    private final int rows = 4;
    private final int cols = 4;
    private int attempts = 0;
    private int santaIndex = 0;

    private MediaPlayer mediaPlayer;
    private final Random random = new Random();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private final List<Integer> decorDrawables = Arrays.asList(
            R.drawable.ic_house,
            R.drawable.ic_tree,
            R.drawable.ic_reindeer
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        layoutWelcome = findViewById(R.id.layoutWelcome);
        layoutGame = findViewById(R.id.layoutGame);
        layoutWin = findViewById(R.id.layoutWin);
        gridBoard = findViewById(R.id.gridBoard);
        tvStatus = findViewById(R.id.tvStatus);
        tvWinSummary = findViewById(R.id.tvWinSummary);

        Button btnStart = findViewById(R.id.btnStart);
        Button btnRestart = findViewById(R.id.btnRestart);

        btnStart.setOnClickListener(v -> startNewGame());
        btnRestart.setOnClickListener(v -> startNewGame());

        showScreen(layoutWelcome);
    }

    private void startNewGame() {
        attempts = 0;
        int totalCells = rows * cols;
        santaIndex = random.nextInt(totalCells);

        tvStatus.setText("Kliknij pole i znajdź Mikołaja! Próby: 0");
        setupBoard(totalCells);
        showScreen(layoutGame);
    }

    private void setupBoard(int totalCells) {
        gridBoard.removeAllViews();
        gridBoard.setColumnCount(cols);
        gridBoard.setRowCount(rows);

        float density = getResources().getDisplayMetrics().density;
        int cellSizePx = (int) (72 * density);
        int marginPx = (int) (6 * density);

        for (int i = 0; i < totalCells; i++) {
            final int index = i;
            final boolean isSanta = (index == santaIndex);

            ImageButton button = new ImageButton(this);
            int randomDecor = decorDrawables.get(random.nextInt(decorDrawables.size()));
            button.setImageResource(randomDecor);
            button.setScaleType(ImageView.ScaleType.CENTER_CROP);
            button.setBackgroundResource(android.R.drawable.btn_default);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = cellSizePx;
            params.height = cellSizePx;
            params.setMargins(marginPx, marginPx, marginPx, marginPx);
            button.setLayoutParams(params);

            button.setOnClickListener(v -> onCellClicked(button, isSanta));

            gridBoard.addView(button);
        }
    }

    private void onCellClicked(final ImageButton view, boolean isSanta) {
        attempts++;
        view.setEnabled(false);

        view.animate()
                .scaleX(0.9f)
                .scaleY(0.9f)
                .setDuration(90)
                .withEndAction(() -> view.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(90)
                        .start())
                .start();

        if (isSanta) {
            view.setAlpha(1f);
            view.setImageResource(R.drawable.ic_santa);
            playSound(R.raw.sfx_win);
            tvWinSummary.setText("Znalazłeś Mikołaja przy  " + attempts + "próbie");

            mainHandler.postDelayed(() -> showScreen(layoutWin), 550);
        } else {
            view.setAlpha(0.45f);
            playSound(R.raw.sfx_wrong);
            tvStatus.setText("To nie Mikołaj " + attempts);
        }
    }

    private void playSound(int resId) {
        releaseMediaPlayer();

        MediaPlayer mp = MediaPlayer.create(this, resId);
        if (mp != null) {
            mediaPlayer = mp;
            mp.setOnCompletionListener(completedMp -> {
                completedMp.release();
                if (mediaPlayer == completedMp) {
                    mediaPlayer = null;
                }
            });
            mp.start();
        }
    }

    private void releaseMediaPlayer() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    private void showScreen(View target) {
        layoutWelcome.setVisibility(target == layoutWelcome ? View.VISIBLE : View.GONE);
        layoutGame.setVisibility(target == layoutGame ? View.VISIBLE : View.GONE);
        layoutWin.setVisibility(target == layoutWin ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mainHandler.removeCallbacksAndMessages(null);
        releaseMediaPlayer();
    }
}