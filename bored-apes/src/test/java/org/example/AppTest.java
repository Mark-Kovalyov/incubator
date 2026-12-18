package org.example;

import junit.framework.TestCase;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

public class AppTest extends TestCase {

    public AppTest(String testName) {
        super(testName);
    }

    public void testBuildHelloMessageUsesTitleAndHeading() {

        Document document = Jsoup.parse("<html><head><title>OpenSea</title></head><body><h1>Discover NFTs</h1></body></html>");
        String message = App.buildHelloMessage(document, "https://opensea.io");

        assertTrue(message.contains("Hello JSoup! Parsed https://opensea.io"));
        assertTrue(message.contains("Page title: OpenSea"));
        assertTrue(message.contains("First heading: Discover NFTs"));
    }

    public void testBuildHelloMessageFallbackWhenNoHeading() {



        Document document = Jsoup.parse("<html><head><title>OpenSea</title></head><body></body></html>");
        String message = App.buildHelloMessage(document, "https://opensea.io");

        assertTrue(message.contains("First heading: (no h1 found)"));
    }
}
