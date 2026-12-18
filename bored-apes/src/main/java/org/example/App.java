package org.example;

import java.io.IOException;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.select.Elements;
import org.jsoup.select.Nodes;


public class App {

    public static void main(String[] args) throws IOException {

        Document document = Jsoup.connect("https://opensea.io/collection/boredapeyachtclub")
                .userAgent("Mozilla/5.0 (compatible; Jsoup-HelloWorld/1.0)")
                .timeout(10_000)
                .get();

        //Elements elems = document.selectXpath("/html/body/");
        Nodes<Node> elems = document.selectNodes(".grid > div:nth-child(2) > div:nth-child(1) > div:nth-child(1) > div:nth-child(1) > a:nth-child(1) > article:nth-child(1) > div:nth-child(1) > div:nth-child(1) > img:nth-child(1)");

        if (elems.isEmpty()) {
            System.out.println("Empty!");
            return;
        }



    }

}
