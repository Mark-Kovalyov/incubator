package enot.firefox;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.openqa.selenium.firefox.FirefoxOptions;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Screenshot {

    static Logger logger = LoggerFactory.getLogger("screenshot");

    static void main() {
        logger.info("Begin");
        logger.info("Java Version : {}", System.getProperty("java.version"));
        logger.info("OS name : {}", System.getProperty("os.name"));

        Runtime runtime = Runtime.getRuntime();

        int threads = Runtime.getRuntime().availableProcessors();

        logger.info("Available CPU processors: {}", threads);
        long free = runtime.freeMemory();
        long total = runtime.totalMemory();
        long max = runtime.maxMemory();

        logger.info("Memory: free = {}, total = {}, max = {}", free, total, max);

        //Proxy proxy = new Proxy();
        //proxy.setHttpProxy("proxy.example.com:8080");
        //proxy.setSslProxy("proxy.example.com:8080");

        FirefoxOptions options = new FirefoxOptions();
        options.setBinary("/snap/firefox/current/usr/lib/firefox/firefox");
        //options.setProxy(proxy);

        options.addArguments("-headless");
        System.setProperty("webdriver.gecko.driver", "/snap/firefox/current/usr/lib/firefox/geckodriver");

        WebDriver driver = new FirefoxDriver(options);

        try {
            logger.info("Get url");
            driver.get("https://www.example.com");

            logger.info("Title: {}",  driver.getTitle());
            logger.info("URL:   {}",  driver.getCurrentUrl());

            //logger.info("Take screenshot");
            //byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            //logger.info("Save");
            //Files.write(Path.of("schrenshot.png"), screenshot);

            WebElement element = driver.findElement(By.cssSelector("h1"));

            logger.info("h1.text = {}", element.getText());

        } finally {
            driver.quit();
            logger.info("End");
        }

    }

}
