package mayton;

import org.apache.commons.io.HexDump;

import java.io.*;
import java.util.Base64;

public class Main {


    public static void main(String[] args) throws IOException {
        Base64.Decoder d = Base64.getDecoder();
        InputStream i = d.wrap(new FileInputStream("1.txt"));
        byte[] res = i.readAllBytes();
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        HexDump.dump(res, 0, bos, 0);
        bos.flush();
        byte[] bytes = bos.toByteArray();
        System.out.println(new String(bytes));
        bos.close();
    }

}
