package enot.chrome;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class FindElement {

    static void main(String[] args) {

        WebDriver driver = new ChromeDriver();

        try {
            driver.get("https://example.com/login");

            driver.findElement(By.id("username")).sendKeys("enot");

            driver.findElement(By.id("login")).click();

        } finally {
            driver.quit();
        }
    }

}
