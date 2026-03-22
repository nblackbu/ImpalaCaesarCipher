package validator;

import exception.FileProcessorException;

import java.nio.file.*;
import java.util.List;
import java.util.regex.Pattern;

public class FileNameValidator {
    private static final List<String> FORBIDDEN_DIR_FILES = List.of(".bash_history",
            ".bash_profile",
            ".bashrc",
            "etc",
            "proc",
            "System32",
            "Windows");


    /** Проверяет путь для чтения: существует ли файл,
     * является ли путь файлом, есть ли разрешение на чтение файла
     * @param fileName
     */
    public void validateForReading (String fileName) {
        Path path = validatePath(fileName);

        if (!Files.exists(path)) {
            throw new FileProcessorException("Файл по данному пути не найден: " + fileName);
        }

        if (Files.isDirectory(path)) {
            throw new FileProcessorException("Указана директория, а не файл: " + fileName);
        }

        if (!Files.isReadable(path)) {
            throw new FileProcessorException("Нет разрешения на чтение файла: " + fileName);
        }
    }

    /** Проверяет путь для записи: существует ли файл,
     * если существует - является файлом, есть ли разрешения на запись в файл
     * @param fileName
     */
    public void validateForWriting(String fileName) {
        Path path = validatePath(fileName);

        if (Files.exists(path)) {
            if (Files.isDirectory(path)) {
                throw new FileProcessorException("Нельзя писать в директорию: " + fileName);
            }
            if (!Files.isWritable(path)) {
                throw new FileProcessorException("Нет разрешения на запись в файл " + fileName);
            }
        }
    }

    /** Проверяет путь на допустимые директории и файл
     *
     * @param filename
     * @return
     */
    public Path validatePath(String filename) {
        String stringSeparator = Pattern.quote(FileSystems.getDefault().getSeparator());
        for (String str : filename.split(stringSeparator)) {
            if (FORBIDDEN_DIR_FILES.contains(str)) {
                throw new FileProcessorException("Введенный путь содержит запрещенный фрагмент " + str);
            }
        }
        try {
            return Path.of(filename);
        } catch (InvalidPathException ex) {
            throw new FileProcessorException("Недопустимый путь " + filename, ex);
        }
    }
}
