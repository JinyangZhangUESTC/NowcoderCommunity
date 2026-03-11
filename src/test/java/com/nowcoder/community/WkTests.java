package com.nowcoder.community;

import java.io.IOException;

public class WkTests {

    public static void main(String[] args) {
        String cmd = "d:/NowcoderForum/wkhtmltopdf/bin/wkhtmltoimage https://www.nowcoder.com d:/NowcoderForum/data/wk-images/3.png";
        try {
            Runtime.getRuntime().exec(cmd);
            System.out.println("ok.");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
