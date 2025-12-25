import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public class MusicDownloader {

    static class Song {
        String name;
        String url;
        String fileName;

        Song(String name, String url, String fileName) {
            this.name = name;
            this.url = url;
            this.fileName = fileName;
        }
    }

    // Тестовые аудиофайлы (публичные ссылки на короткие аудио)
    static final Song[] SONGS = {
            new Song("Poster boy (2hollis)",
                    "https://eu.hitmo-top.com/get/music/20241116/2hollis_-_poster_boy_78570281.mp3",
                    "Poster_boy_Song.mp3"),
            new Song("Come As You Are (Nirvana)",
                    "https://eu.hitmo-top.com/get/music/20170830/Nirvana_-_Come_As_You_Are_47829250.mp3",
                    "Nirvana_Song.mp3"),
            new Song("Honeypie (JAWNY)",
                    "https://eu.hitmo-top.com/get/music/20200405/JAWNY_-_Honeypie_69072068.mp3",
                    "Honeypie_Song.mp3")
    };

    private static void showMenu() {
        System.out.println("\n🎵 Выберите песню для скачивания:");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        for (int i = 0; i < SONGS.length; i++) {
            System.out.println((i + 1) + ". " + SONGS[i].name);
        }

        System.out.println("0. Выход");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.print("Ваш выбор: ");
    }

    public static void downloadSong(Song song, String saveDir) {
        System.out.println("\n⏬ Начинаем загрузку: " + song.name);

        try {
            URL url = new URL(song.url);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);

            if (conn.getResponseCode() == 200) {
                Path savePath = Paths.get(saveDir, song.fileName);

                try (InputStream in = conn.getInputStream();
                     FileOutputStream out = new FileOutputStream(savePath.toFile())) {

                    byte[] buffer = new byte[1024];
                    int bytesRead;
                    long totalRead = 0;

                    while ((bytesRead = in.read(buffer)) != -1) {
                        out.write(buffer, 0, bytesRead);
                        totalRead += bytesRead;
                        System.out.print("\rСкачано: " + totalRead + " байт");
                    }

                    System.out.println("\n✅ Успешно скачано: " + song.fileName);
                }
            } else {
                System.out.println("❌ Ошибка: Сервер вернул код " + conn.getResponseCode());
            }

            conn.disconnect();

        } catch (Exception e) {
            System.out.println("❌ Ошибка при загрузке: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String downloadFolder = "./my_music";

        try {
            Files.createDirectories(Paths.get(downloadFolder));
            System.out.println("📁 Папка для загрузок: " +
                    Paths.get(downloadFolder).toAbsolutePath());
        } catch (Exception e) {
            System.out.println("⚠ Не удалось создать папку: " + e.getMessage());
        }

        while (true) {
            showMenu();

            if (scanner.hasNextInt()) {
                int choice = scanner.nextInt();

                if (choice == 0) {
                    System.out.println("👋 До свидания!");
                    break;
                }

                if (choice >= 1 && choice <= SONGS.length) {
                    downloadSong(SONGS[choice - 1], downloadFolder);
                } else {
                    System.out.println("⚠ Пожалуйста, введите число от 0 до " + SONGS.length);
                }
            } else {
                System.out.println("⚠ Пожалуйста, введите число!");
                scanner.next(); // очищаем неправильный ввод
            }
        }

        scanner.close();
    }
}