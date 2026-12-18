package mayton;

import org.apache.commons.cli.*;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.profiler.Profiler;
import org.slf4j.profiler.TimeInstrument;

import java.io.IOException;

public class GenerateSequenceFile {

    public static Logger logger = LoggerFactory.getLogger(GenerateSequenceFile.class);

    public static void main(String[] args) throws ParseException, IOException, InstantiationException, IllegalAccessException {
        process();
    }

    private static boolean isPrime(int i) {
        if (i % 2 == 0 || i % 3 == 0) return false;
        boolean res = false;
        for(int k = 3; k < 1 + (int) Math.sqrt(i); k += 2) {
            if (i % k == 0) {
                return false;
            }
        }
        return true;
    }

    public static void goWrite(SequenceFile.Writer writer, Profiler profiler) throws IOException {

        profiler.start("Write sequence");

        VIntWritable key = new VIntWritable();
        VLongWritable value = new VLongWritable();
        int cnt = 1;
        long maxPrime = 0;

        for (int i = 0; i < 1000; i++) {
            if (isPrime(i)) {
                key.set(cnt);
                value.set(i);
                writer.append(key, value);
                cnt++;
                maxPrime = i;
            }
        }
        writer.hflush();
        writer.close();
    }

    public static void goRead(SequenceFile.Reader reader, Profiler profiler) throws IOException, InstantiationException, IllegalAccessException {

        profiler.start("Reading sequence");

        WritableComparable readKey = (WritableComparable) reader.getKeyClass().newInstance();
        Writable readValue = (Writable) reader.getValueClass().newInstance();

        while (reader.next(readKey, readValue)) {
            logger.info("Read item");
        }

        reader.close();

        profiler.stop().print();

    }

    private static void process() throws IOException, InstantiationException, IllegalAccessException {

        logger.info("Start");

        Profiler profiler = new Profiler("Generate sequence of " + VIntWritable.class + " and " + VLongWritable.class);

        String pathString = "data/file-01.seq";

        Configuration config = new Configuration();

        SequenceFile.Writer.Option file  = SequenceFile.Writer.file(new Path(pathString));
        SequenceFile.Writer.Option compr = SequenceFile.Writer.compression(SequenceFile.CompressionType.NONE);
        SequenceFile.Writer.Option keyClass = SequenceFile.Writer.keyClass(VIntWritable.class);
        SequenceFile.Writer.Option valueClass = SequenceFile.Writer.valueClass(VLongWritable.class);
        SequenceFile.Writer.Option bs = SequenceFile.Writer.blockSize(4096);
        SequenceFile.Writer.Option append = SequenceFile.Writer.appendIfExists(false);
        SequenceFile.Writer.Option interv = SequenceFile.Writer.syncInterval(4096);

        SequenceFile.Writer writer = SequenceFile.createWriter(config, file, compr, keyClass, valueClass, bs, append, interv);

        goWrite(writer, profiler);

        SequenceFile.Reader reader = new SequenceFile.Reader(FileSystem.get(config), new Path(pathString), config);

        goRead(reader, profiler);

        TimeInstrument res = profiler.stop();

        //MapFile.Writer = MapFile.Writer()

        logger.info(res.toString());

        logger.info("Finish");
    }
}
