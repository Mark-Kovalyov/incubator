package enot.chrome;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Screenshot {

    static Logger logger = LoggerFactory.getLogger("screenshot");

    static void main(String[] args) {
        logger.info("Begin");

        ChromeOptions options = new ChromeOptions();

        options.setBinary("/usr/bin/chromium-browser");

        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--window-size=1280,720");

        logger.info("Create driver");
        WebDriver driver = new ChromeDriver(options);


        try {
            logger.info("Get url");
            driver.get("https://www.example.com");

            logger.info("Take screenshot");
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);

            logger.info("Save");
            Files.write(Path.of("schrenshot.png"), screenshot);

        } catch (IOException e) {
            logger.error(e.getMessage());
        } finally {
            driver.quit();
            logger.info("End");
        }
    }


}
