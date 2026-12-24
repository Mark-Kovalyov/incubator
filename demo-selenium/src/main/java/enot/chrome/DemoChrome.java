package enot.chrome;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

public class DemoChrome {

    static void main(String[] args) {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--window-size=1280,720");

        WebDriver driver = new ChromeDriver(options);

        try {
            driver.get("https://www.google.com");

            System.out.println("Title: " + driver.getTitle());
            System.out.println("URL:   " + driver.getCurrentUrl());

        } finally {
            driver.quit();
        }
    }
}
