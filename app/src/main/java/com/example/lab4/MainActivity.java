package com.example.lab4;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    TextView count;
    Button start, stop, reset;
    int counter = 0;
    volatile boolean running = false;
    MyCounter counterThread;

    Handler handler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message m) {
            count.setText(String.valueOf(m.arg1));
        }
    };

    class MyCounter extends Thread {
        @Override
        public void run() {
            while (running) {
                counter++;
                Message msg = handler.obtainMessage();
                msg.arg1 = counter;
                handler.sendMessage(msg);
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        start = (Button) findViewById(R.id.btn_start);
        stop = (Button) findViewById(R.id.btn_stop);
        reset = (Button) findViewById(R.id.btn_reset);
        count = (TextView) findViewById(R.id.counter);

        start.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (running) {
                    return;
                }
                running = true;
                counterThread = new MyCounter();
                counterThread.start();
            }
        });

        stop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopCounter();
            }
        });

        reset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopCounter();
                handler.removeCallbacksAndMessages(null);
                counter = 0;
                count.setText("0");
            }
        });
    }

    private void stopCounter() {
        running = false;
        if (counterThread != null) {
            counterThread.interrupt();
            counterThread = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopCounter();
    }
}