package AlarmClock;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.File;

public class HomePage {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        System.out.println("Set the alarm time in HH:MM:SS format: ");
        String input = sc.nextLine();
        LocalTime time = LocalTime.parse(input, formatter);
        LocalDateTime alarmTime = LocalDateTime.of(LocalDate.now(), time);

        // If the time has already passed today, set it for tomorrow
        if (alarmTime.isBefore(LocalDateTime.now())) {
            alarmTime = alarmTime.plusDays(1);
        }
        Alarm alarm = new Alarm(sc, alarmTime);
        Thread thread = new Thread(alarm);
        thread.start();

        
    }
}

class Alarm implements Runnable {
    Scanner sc;
    LocalDateTime alarmTime;

    Alarm(Scanner sc, LocalDateTime alarmTime) {
        this.sc = sc;
        this.alarmTime = alarmTime;
    }

    @Override
    public void run() {
        while (LocalDateTime.now().isBefore(alarmTime)) {
            try {
                System.out.printf("\r%02d:%02d:%02d", LocalDateTime.now().getHour(), LocalDateTime.now().getMinute(),
                        LocalDateTime.now().getSecond());
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                System.out.println("Alarm aborted");
                break;
            }
        }
        // spin up stop alarm thread and spin up the ring alarm thread
        Thread stopAlarm = new Thread(new StopAlarm(sc));
        Thread ringAlarm = new Thread(new RingAlarm());
        stopAlarm.start();
        ringAlarm.start();
        System.out.println("Alarm Ringing");
    }
}

class StopAlarm implements Runnable {
    Scanner sc;

    StopAlarm(Scanner sc) {
        this.sc = sc;
    }

    @Override
    public void run() {
        System.out.println("Press S to stop the alarm");
        String input = sc.nextLine();
        if (input.equals("S")) {
            System.out.println("Alarm stopped");
            System.exit(0);
        }
    }
}

class RingAlarm implements Runnable {
    @Override
    public void run() {
        try {
            String filepath = "C:\\Users\\REYANSH\\OneDrive\\Desktop\\OOPJ_LAB\\AlarmClock\\Alarm.wav";
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(new File(filepath));
            Clip clip = AudioSystem.getClip();
            Thread stopTimer = new Thread(new StopTimer(clip));
            stopTimer.setDaemon(true);
            stopTimer.start();
            clip.open(audioIn);
            clip.start();
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

class StopTimer implements Runnable {

    Clip clip;

    StopTimer(Clip clip) {
        this.clip = clip;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        if (clip.isRunning()) {
            clip.stop();
            clip.close();
            System.out.println("\nAlarm stopped automatically.");
            System.exit(0);
        }
    }
}
