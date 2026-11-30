package ru.otus.spring.moto.support;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.nio.charset.IllegalCharsetNameException;
import java.nio.charset.StandardCharsets;
import java.nio.charset.UnsupportedCharsetException;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Согласование кодировки вывода приложения с кодировкой консоли.
 *
 * <p>Текст в исходниках — Unicode, но в консоль уходят байты. Если писать
 * UTF-8 (как задано в {@code logging.charset.console: UTF-8}), а консоль
 * {@code cmd.exe} декодирует их как CP866, получается
 * «[╨б╨в╨Р╨в╨Ш╨б╨в╨Ш╨Ъ╨Р]»: байты {@code D0 A1 D0 A2} — это «СТ», но в CP866
 * {@code D0} — «╨», {@code A1} — «б».</p>
 *
 * <p>JVM не сообщает кодовую страницу консоли Windows (в Java 17 нет
 * {@code sun.stdout.encoding}), поэтому она определяется вызовом
 * {@code chcp}. Найденное значение сохраняется в системное свойство
 * {@code moto.console.charset}, которое подставляет {@code logging.charset.console}
 * в {@code application.yml}, и применяется к {@link System#out}/{@link System#err}.</p>
 */
public final class ConsoleEncoding {

    /** Системное свойство с кодировкой консоли, переопределяется через {@code -D}. */
    public static final String CHARSET_PROPERTY = "moto.console.charset";

    private static final Pattern CODE_PAGE = Pattern.compile("(\\d{3,5})\\s*$", Pattern.MULTILINE);

    private static final String UTF8_CODE_PAGE = "65001";

    private ConsoleEncoding() {
    }

    /**
     * Определяет кодировку консоли, публикует её как системное свойство и
     * переключает стандартные потоки на эту кодировку.
     *
     * @return выбранная кодировка
     */
    public static Charset configure() {
        Charset charset = resolve(
                System.getProperty(CHARSET_PROPERTY),
                isWindows(),
                System.console() != null,
                ConsoleEncoding::queryWindowsCodePage);

        System.setProperty(CHARSET_PROPERTY, charset.name());
        redirectStandardStreams(charset);
        return charset;
    }

    /**
     * Выбирает кодировку вывода.
     *
     * <ul>
     *     <li>явно заданная кодировка ({@code -Dmoto.console.charset=cp1251}) — как есть;</li>
     *     <li>не Windows-консоль (IDE, перенаправление в файл, Linux) — UTF-8;</li>
     *     <li>Windows-консоль — её текущая кодовая страница.</li>
     * </ul>
     */
    static Charset resolve(String override,
                           boolean windows,
                           boolean attachedToConsole,
                           Supplier<String> codePageQuery) {
        Charset explicit = lookup(override);
        if (explicit != null) {
            return explicit;
        }
        if (!windows || !attachedToConsole) {
            return StandardCharsets.UTF_8;
        }
        Charset console = codePage(codePageQuery == null ? null : codePageQuery.get());
        return console != null ? console : StandardCharsets.UTF_8;
    }

    /**
     * Разбирает вывод {@code chcp}: {@code "Active code page: 866"},
     * {@code "Активная кодовая страница: 866"} и т.п.
     */
    static Charset codePage(String chcpOutput) {
        if (chcpOutput == null) {
            return null;
        }
        Matcher matcher = CODE_PAGE.matcher(chcpOutput);
        if (!matcher.find()) {
            return null;
        }
        String digits = matcher.group(1);
        if (UTF8_CODE_PAGE.equals(digits)) {
            return StandardCharsets.UTF_8;
        }
        // Java понимает OEM-страницы как cp866/cp437, а ANSI — как cp1251.
        return lookup("cp" + digits);
    }

    private static Charset lookup(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        try {
            return Charset.isSupported(name) ? Charset.forName(name) : null;
        } catch (IllegalCharsetNameException | UnsupportedCharsetException ex) {
            return null;
        }
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "")
                .toLowerCase(Locale.ROOT)
                .startsWith("windows");
    }

    private static String queryWindowsCodePage() {
        Process process = null;
        try {
            process = new ProcessBuilder("cmd", "/c", "chcp")
                    .redirectErrorStream(true)
                    .start();
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.ISO_8859_1);
            if (!process.waitFor(2, TimeUnit.SECONDS)) {
                process.destroyForcibly();
            }
            return output;
        } catch (IOException ex) {
            return null;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return null;
        } finally {
            if (process != null && process.isAlive()) {
                process.destroyForcibly();
            }
        }
    }

    /**
     * Логгер пишет байты прямо в {@link System#out}, поэтому поток должен
     * существовать до старта логирования и работать в той же кодировке.
     */
    private static void redirectStandardStreams(Charset charset) {
        System.out.flush();
        System.err.flush();
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, charset));
        System.setErr(new PrintStream(new FileOutputStream(FileDescriptor.err), true, charset));
    }
}
