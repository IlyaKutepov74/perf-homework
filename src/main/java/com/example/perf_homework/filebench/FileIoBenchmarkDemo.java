package com.example.perf_homework.filebench;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Random;

public class FileIoBenchmarkDemo {

    // Размер одной записи: 8 (id) + 8 (timestamp) + 8 (price) + 76 (payload) = 100 байт
    private static final int RECORD_SIZE = 100;
    private static final int PAYLOAD_SIZE = 76;

    private static final Path DIR = Paths.get("file-bench-data");

    public static void main(String[] args) throws Exception {
        Files.createDirectories(DIR);

        System.out.println("=== Файловый бенчмарк: RandomAccessFile vs FileChannel vs MappedByteBuffer ===");
        System.out.println("Размер записи: " + RECORD_SIZE + " байт; каталог: " + DIR.toAbsolutePath());
        System.out.println();

        int[] sizes = {10_000, 50_000, 100_000};

        System.out.printf("%-12s | %-18s | %-18s | %-18s%n",
                "Records", "RAF write (ms)", "Channel write (ms)", "MMap write (ms)");
        System.out.println("-------------------------------------------------------------------------------");

        for (int size : sizes) {
            long rafWrite = measureRafWrite(size);
            long channelWrite = measureChannelWrite(size);
            long mmapWrite = measureMmapWrite(size);
            System.out.printf("%-12d | %-18d | %-18d | %-18d%n",
                    size, rafWrite, channelWrite, mmapWrite);
        }

        System.out.println();
        int maxSize = 100_000;
        long expectedBytes = (long) maxSize * RECORD_SIZE;

        // Подготовка файла 100k для чтения
        prepareFileForRead(maxSize);

        System.out.println("=== Чтение 100 000 записей ===");
        System.out.printf("Размер файла: %,d байт (%.2f МБ)%n", expectedBytes, expectedBytes / (1024.0 * 1024.0));

        long rafSeqRead = measureRafSequentialRead(maxSize);
        long channelSeqRead = measureChannelSequentialRead(maxSize);
        long mmapSeqRead = measureMmapSequentialRead(maxSize);

        System.out.printf("Sequential read:  RAF=%d ms | FileChannel=%d ms | MappedByteBuffer=%d ms%n",
                rafSeqRead, channelSeqRead, mmapSeqRead);

        // Случайное чтение 1000 записей по смещению
        int randomOps = 1000;
        long rafRandRead = measureRafRandomRead(maxSize, randomOps);
        long channelRandRead = measureChannelRandomRead(maxSize, randomOps);
        long mmapRandRead = measureMmapRandomRead(maxSize, randomOps);

        System.out.printf("Random read (%d ops): RAF=%d ms | FileChannel=%d ms | MappedByteBuffer=%d ms%n",
                randomOps, rafRandRead, channelRandRead, mmapRandRead);

        // Демонстрация записи по смещению в RandomAccessFile
        demonstrateOffsetWrite(maxSize);

        // Оценка памяти
        System.out.println();
        System.out.println("=== Оценка памяти (JVM heap delta) ===");
        measureMemoryForMmap(maxSize);
        measureMemoryForSequentialRead(maxSize);

        System.out.println("\nГотово.");
    }

    // ---------- Генерация записи ----------
    private static void writeRecordToBuffer(ByteBuffer buf, int index) {
        long id = index + 1L;
        long timestamp = 1_700_000_000_000L + index * 1000L;
        double price = 100.0 + (index % 1000) * 0.01;

        buf.putLong(id);
        buf.putLong(timestamp);
        buf.putDouble(price);

        byte[] payload = ("PAYLOAD-" + index + "-" + "X".repeat(Math.max(0, PAYLOAD_SIZE - 8 - String.valueOf(index).length())))
                .getBytes(StandardCharsets.US_ASCII);
        // гарантируем ровно PAYLOAD_SIZE байт
        byte[] exact = new byte[PAYLOAD_SIZE];
        System.arraycopy(payload, 0, exact, 0, Math.min(payload.length, PAYLOAD_SIZE));
        buf.put(exact);
    }

    private static void writeRecordToRaf(RandomAccessFile raf, int index) throws IOException {
        raf.writeLong(index + 1L);
        raf.writeLong(1_700_000_000_000L + index * 1000L);
        raf.writeDouble(100.0 + (index % 1000) * 0.01);
        byte[] exact = new byte[PAYLOAD_SIZE];
        byte[] p = ("PAYLOAD-" + index).getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(p, 0, exact, 0, Math.min(p.length, PAYLOAD_SIZE));
        raf.write(exact);
    }

    private static void readRecordFromBuffer(ByteBuffer buf) {
        long id = buf.getLong();
        long ts = buf.getLong();
        double price = buf.getDouble();
        byte[] payload = new byte[PAYLOAD_SIZE];
        buf.get(payload);
        // для оптимизации JIT можно использовать значения, например в чек-сумму
        if (id < 0 || ts == 0 || price < 0) throw new IllegalStateException();
    }

    private static long readRecordFromRaf(RandomAccessFile raf) throws IOException {
        long id = raf.readLong();
        long ts = raf.readLong();
        double price = raf.readDouble();
        byte[] payload = new byte[PAYLOAD_SIZE];
        raf.readFully(payload);
        return id + ts + (long) price;
    }

    // ---------- Метод A: RandomAccessFile ----------
    private static long measureRafWrite(int count) throws IOException {
        Path file = DIR.resolve("raf_" + count + ".bin");
        long start = System.nanoTime();
        try (RandomAccessFile raf = new RandomAccessFile(file.toFile(), "rw")) {
            raf.setLength((long) count * RECORD_SIZE);
            for (int i = 0; i < count; i++) {
                raf.seek((long) i * RECORD_SIZE);
                writeRecordToRaf(raf, i);
            }
            raf.getFD().sync();
        }
        return (System.nanoTime() - start) / 1_000_000;
    }

    private static long measureRafSequentialRead(int count) throws IOException {
        Path file = DIR.resolve("raf_" + count + ".bin");
        long checksum = 0;
        long start = System.nanoTime();
        try (RandomAccessFile raf = new RandomAccessFile(file.toFile(), "r")) {
            for (int i = 0; i < count; i++) {
                checksum += readRecordFromRaf(raf);
            }
        }
        long ms = (System.nanoTime() - start) / 1_000_000;
        if (checksum == Long.MIN_VALUE) System.out.println(checksum);
        return ms;
    }

    private static long measureRafRandomRead(int count, int ops) throws IOException {
        Path file = DIR.resolve("raf_" + count + ".bin");
        Random rnd = new Random(42);
        long checksum = 0;
        long start = System.nanoTime();
        try (RandomAccessFile raf = new RandomAccessFile(file.toFile(), "r")) {
            for (int i = 0; i < ops; i++) {
                int idx = rnd.nextInt(count);
                raf.seek((long) idx * RECORD_SIZE);
                checksum += readRecordFromRaf(raf);
            }
        }
        long ms = (System.nanoTime() - start) / 1_000_000;
        if (checksum == Long.MIN_VALUE) System.out.println(checksum);
        return ms;
    }

    private static void demonstrateOffsetWrite(int count) throws IOException {
        Path file = DIR.resolve("raf_" + count + ".bin");
        int targetIndex = 50_000;
        long newPriceBits = Double.doubleToLongBits(999.99);

        try (RandomAccessFile raf = new RandomAccessFile(file.toFile(), "rw")) {
            long offset = (long) targetIndex * RECORD_SIZE + 16; // пропускаем id (8) и timestamp (8), попадаем в price
            raf.seek(offset);
            raf.writeDouble(Double.longBitsToDouble(newPriceBits));

            raf.seek(offset);
            double readBack = raf.readDouble();
            System.out.println();
            System.out.println("=== Демонстрация записи по смещению (RandomAccessFile) ===");
            System.out.printf("Запись #%d, смещение цены = %d байт, новое значение = %.2f%n",
                    targetIndex, offset, readBack);
        }
    }

    // ---------- Метод B: FileChannel + ByteBuffer ----------
    private static long measureChannelWrite(int count) throws IOException {
        Path file = DIR.resolve("channel_" + count + ".bin");
        long start = System.nanoTime();

        ByteBuffer buffer = ByteBuffer.allocateDirect(64 * 1024); // 64 КБ direct buffer

        try (FileChannel channel = FileChannel.open(file,
                StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {

            for (int i = 0; i < count; i++) {
                if (buffer.remaining() < RECORD_SIZE) {
                    buffer.flip();
                    while (buffer.hasRemaining()) {
                        channel.write(buffer);
                    }
                    buffer.clear();
                }
                writeRecordToBuffer(buffer, i);
            }
            buffer.flip();
            while (buffer.hasRemaining()) {
                channel.write(buffer);
            }
            channel.force(true);
        }
        return (System.nanoTime() - start) / 1_000_000;
    }

    private static long measureChannelSequentialRead(int count) throws IOException {
        Path file = DIR.resolve("channel_" + count + ".bin");
        ByteBuffer buffer = ByteBuffer.allocateDirect(64 * 1024);
        long checksum = 0;
        long start = System.nanoTime();

        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.READ)) {
            while (channel.read(buffer) > 0) {
                buffer.flip();
                while (buffer.remaining() >= RECORD_SIZE) {
                    readRecordFromBuffer(buffer);
                    checksum++;
                }
                buffer.compact();
            }
        }
        long ms = (System.nanoTime() - start) / 1_000_000;
        if (checksum == Long.MIN_VALUE) System.out.println(checksum);
        return ms;
    }

    private static long measureChannelRandomRead(int count, int ops) throws IOException {
        Path file = DIR.resolve("channel_" + count + ".bin");
        Random rnd = new Random(42);
        ByteBuffer buffer = ByteBuffer.allocate(RECORD_SIZE);
        long start = System.nanoTime();

        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.READ)) {
            for (int i = 0; i < ops; i++) {
                int idx = rnd.nextInt(count);
                long pos = (long) idx * RECORD_SIZE;
                buffer.clear();
                channel.read(buffer, pos);
                buffer.flip();
                readRecordFromBuffer(buffer);
            }
        }
        return (System.nanoTime() - start) / 1_000_000;
    }

    // ---------- Метод C: Memory-mapped file ----------
    private static long measureMmapWrite(int count) throws IOException {
        Path file = DIR.resolve("mmap_" + count + ".bin");
        long fileSize = (long) count * RECORD_SIZE;
        long start = System.nanoTime();

        try (FileChannel channel = FileChannel.open(file,
                StandardOpenOption.CREATE, StandardOpenOption.READ, StandardOpenOption.WRITE,
                StandardOpenOption.TRUNCATE_EXISTING)) {

            MappedByteBuffer mapped = channel.map(FileChannel.MapMode.READ_WRITE, 0, fileSize);
            for (int i = 0; i < count; i++) {
                writeRecordToBuffer(mapped, i);
            }
            mapped.force();
        }
        return (System.nanoTime() - start) / 1_000_000;
    }

    private static long measureMmapSequentialRead(int count) throws IOException {
        Path file = DIR.resolve("mmap_" + count + ".bin");
        long fileSize = (long) count * RECORD_SIZE;
        long start = System.nanoTime();

        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.READ)) {
            MappedByteBuffer mapped = channel.map(FileChannel.MapMode.READ_ONLY, 0, fileSize);
            for (int i = 0; i < count; i++) {
                readRecordFromBuffer(mapped);
            }
        }
        return (System.nanoTime() - start) / 1_000_000;
    }

    private static long measureMmapRandomRead(int count, int ops) throws IOException {
        Path file = DIR.resolve("mmap_" + count + ".bin");
        long fileSize = (long) count * RECORD_SIZE;
        Random rnd = new Random(42);
        long start = System.nanoTime();

        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.READ)) {
            MappedByteBuffer mapped = channel.map(FileChannel.MapMode.READ_ONLY, 0, fileSize);
            for (int i = 0; i < ops; i++) {
                int idx = rnd.nextInt(count);
                mapped.position(idx * RECORD_SIZE);
                readRecordFromBuffer(mapped);
            }
        }
        return (System.nanoTime() - start) / 1_000_000;
    }

    // ---------- Подготовка файла для чтения ----------
    private static void prepareFileForRead(int count) throws IOException {
        // создаём все три файла на 100k, если они ещё не созданы этим прогоном
        measureRafWrite(count);
        measureChannelWrite(count);
        measureMmapWrite(count);
    }

    // ---------- Оценка памяти ----------
    private static void measureMemoryForMmap(int count) throws IOException {
        System.gc();
        long before = usedHeapBytes();

        Path file = DIR.resolve("mmap_" + count + ".bin");
        long fileSize = (long) count * RECORD_SIZE;
        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.READ)) {
            MappedByteBuffer mapped = channel.map(FileChannel.MapMode.READ_ONLY, 0, fileSize);
            for (int i = 0; i < count; i++) {
                readRecordFromBuffer(mapped);
            }
        }
        long after = usedHeapBytes();
        System.out.printf("MappedByteBuffer (%d записей, %.2f МБ файл): heap delta ≈ %.2f МБ (данные в OS page cache / off-heap)%n",
                count, fileSize / (1024.0 * 1024.0), (after - before) / (1024.0 * 1024.0));
    }

    private static void measureMemoryForSequentialRead(int count) throws IOException {
        System.gc();
        long before = usedHeapBytes();
        measureRafSequentialRead(count);
        long after = usedHeapBytes();
        System.out.printf("RandomAccessFile sequential read (%d записей): heap delta ≈ %.2f МБ%n",
                count, (after - before) / (1024.0 * 1024.0));
    }

    private static long usedHeapBytes() {
        Runtime rt = Runtime.getRuntime();
        return rt.totalMemory() - rt.freeMemory();
    }
}