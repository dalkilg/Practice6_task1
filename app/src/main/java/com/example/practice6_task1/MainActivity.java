package com.example.practice6_task1;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.animation.ObjectAnimator;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import java.io.IOException;

public class MainActivity extends AppCompatActivity {

    // Нужен public static чтобы AlarmReceiver мог его использовать
    public static final String CHANNEL_ID = "example_channel";

    private MediaPlayer mediaPlayer;
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        requestNotificationPermission();

        setupWebView();
        setupMediaPlayer();
        setupAnimations();
        setupNotifications();
    }

    // На Android 13+ нужно запросить разрешение, иначе уведомления не показываются
    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        100
                );
            }
        }
    }

    // ==============================
    // ЗАДАНИЕ 1: WebView
    // ==============================
    private void setupWebView() {
        webView = findViewById(R.id.webview);
        webView.setWebViewClient(new WebViewClient());
        webView.getSettings().setJavaScriptEnabled(true);
        webView.loadUrl("https://www.google.com/");
    }

    // ==============================
    // ЗАДАНИЕ 2: Музыка из интернета
    // ==============================
    private boolean isPrepared = false;

    private void setupMediaPlayer() {
        Button playButton = findViewById(R.id.playButton);
        mediaPlayer = new MediaPlayer();

        try {
            mediaPlayer.setDataSource("https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3");
            // prepareAsync, а не prepare(): сеть нельзя грузить в главном потоке
            mediaPlayer.prepareAsync();
        } catch (IOException e) {
            e.printStackTrace();
        }

        mediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mp) {
                isPrepared = true;
            }
        });

        playButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isPrepared) {
                    Toast.makeText(MainActivity.this, "Загрузка...", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!mediaPlayer.isPlaying()) {
                    mediaPlayer.start();
                } else {
                    mediaPlayer.pause();
                }
            }
        });
    }

    // ==============================
    // ЗАДАНИЕ 3: Анимации
    // ==============================
    private void setupAnimations() {

        // Анимация 1: вращение картинки — запускается сразу автоматически
        ImageView imageView = findViewById(R.id.rotateImageView);
        ObjectAnimator rotateAnim = ObjectAnimator.ofFloat(imageView, "rotation", 0f, 360f);
        rotateAnim.setDuration(2000);
        rotateAnim.setRepeatCount(ObjectAnimator.INFINITE);
        rotateAnim.setRepeatMode(ObjectAnimator.RESTART);
        rotateAnim.start();

        // Анимация 2: перемещение кнопки по нажатию
        final Button moveButton = findViewById(R.id.moveButton);
        moveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ObjectAnimator moveAnim = ObjectAnimator.ofFloat(moveButton, "translationX", 0f, 300f);
                moveAnim.setDuration(1000);
                moveAnim.start();
            }
        });

        // Анимация 3: увеличение текста по нажатию
        TextView scaleText = findViewById(R.id.scaleTextView);
        scaleText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ObjectAnimator scaleX = ObjectAnimator.ofFloat(scaleText, "scaleX", 1f, 2f);
                ObjectAnimator scaleY = ObjectAnimator.ofFloat(scaleText, "scaleY", 1f, 2f);
                scaleX.setDuration(1000);
                scaleY.setDuration(1000);
                scaleX.start();
                scaleY.start();
            }
        });
    }

    // ==============================
    // ЗАДАНИЕ 4: Уведомления
    // ==============================
    private void setupNotifications() {
        createNotificationChannel();

        // Обычное уведомление
        Button notifyButton = findViewById(R.id.notifyButton);
        notifyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendImmediateNotification();
            }
        });

        // Отложенное уведомление
        Button delayedButton = findViewById(R.id.delayedNotifyButton);
        delayedButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                scheduleNotification(10000); // через 10 секунд
            }
        });
    }

    private void sendImmediateNotification() {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Обычное уведомление")
                .setContentText("Это уведомление пришло сразу!")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT);

        NotificationManager notificationManager = getSystemService(NotificationManager.class);
        notificationManager.notify(1, builder.build());
    }

    private void scheduleNotification(long delay) {
        Intent notificationIntent = new Intent(this, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, 0, notificationIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
        long triggerTime = System.currentTimeMillis() + delay;
        // set(), а не setExact(): setExact на Android 12+ требует разрешения SCHEDULE_EXACT_ALARM
        alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
        Toast.makeText(this, "Уведомление придёт через 10 секунд", Toast.LENGTH_SHORT).show();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Основной канал",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("Канал для примеров уведомлений");
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    // Освобождаем MediaPlayer когда Activity закрывается
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}