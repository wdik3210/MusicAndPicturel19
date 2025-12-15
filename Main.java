import java.io.*;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.nio.file.*;

public class Main{

    private static final String AUDIO_LIST = "audio_links.txt";
    private static final String IMAGE_LIST = "image_links.txt";

    private static final String AUDIO_DIR = "audio_files/";
    private static final String IMAGE_DIR = "picture_files/";

    public static void main(String[] args) {
        try {
            // Создаем директории для сохранения файлов
            Files.createDirectories(Paths.get(AUDIO_DIR));
            Files.createDirectories(Paths.get(IMAGE_DIR));

            // Создаем потоки для параллельной загрузки
            Thread audioDownloader = new Thread(() -> processAudioLinks());
            Thread pictureDownloader = new Thread(() -> processPictureLinks());

            // Запускаем потоки
            audioDownloader.start();
            pictureDownloader.start();

            // Ожидаем завершения потоков
            audioDownloader.join();
            pictureDownloader.join();

            System.out.println("\nЗагрузка всех медиафайлов завершена!");

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private static void processAudioLinks() {
        processLinksFromFile(AUDIO_LIST, AUDIO_DIR, "audio", ".mp3", "Аудио");
    }

    private static void processPictureLinks() {
        try (BufferedReader fileReader = new BufferedReader(new FileReader(IMAGE_LIST))) {
            String link;
            int fileNumber = 0;

            while ((link = fileReader.readLine()) != null) {
                String fileExtension = extractFileExtension(link);
                String destinationPath = IMAGE_DIR + "picture" + fileNumber + fileExtension;

                System.out.println("[Изображения] Загружается: " + link);

                try {
                    fetchAndSaveFile(link, destinationPath);
                    System.out.println("[Изображения] Успешно сохранено: " + destinationPath);
                } catch (IOException e) {
                    System.err.println("[Изображения] Проблема с загрузкой: " + link + " — " + e.getMessage());
                }

                fileNumber++;
            }

        } catch (IOException e) {
            System.err.println("Ошибка чтения файла " + IMAGE_LIST);
        }
    }

    private static void processLinksFromFile(String sourceFile, String targetDir, String namePrefix, String defaultExtension, String mediaType) {
        try (BufferedReader fileReader = new BufferedReader(new FileReader(sourceFile))) {
            String link;
            int counter = 0;

            while ((link = fileReader.readLine()) != null) {
                String fullPath = targetDir + namePrefix + counter + defaultExtension;
                System.out.println("[" + mediaType + "] Скачивание: " + link);

                try {
                    fetchAndSaveFile(link, fullPath);
                    System.out.println("[" + mediaType + "] Файл сохранен: " + fullPath);
                } catch (IOException e) {
                    System.err.println("[" + mediaType + "] Ошибка: " + link + " — " + e.getMessage());
                }

                counter++;
            }

        } catch (IOException e) {
            System.err.println("Не удалось открыть файл " + sourceFile);
        }
    }

    private static String extractFileExtension(String webAddress) {
        int lastDotPosition = webAddress.lastIndexOf('.');
        int lastSlashPosition = webAddress.lastIndexOf('/');

        if (lastDotPosition != -1 && lastDotPosition > lastSlashPosition) {
            return webAddress.substring(lastDotPosition);
        }
        return ".dat";
    }

    private static void fetchAndSaveFile(String webAddress, String localPath) throws IOException {
        URL urlObject = new URL(webAddress);
        java.net.URLConnection connection = urlObject.openConnection();

        connection.setRequestProperty("User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
                        + "(KHTML, like Gecko) Chrome/124.0 Safari/537.36");

        try (ReadableByteChannel inputChannel = Channels.newChannel(connection.getInputStream());
             FileOutputStream outputStream = new FileOutputStream(localPath)) {
            outputStream.getChannel().transferFrom(inputChannel, 0, Long.MAX_VALUE);
        }
    }
}