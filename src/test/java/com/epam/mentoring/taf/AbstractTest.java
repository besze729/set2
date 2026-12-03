package com.epam.mentoring.taf;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import java.net.MalformedURLException;
import java.net.URL;

abstract public class AbstractTest {

    protected static final String BASE_URL = System.getProperty("base.url");

    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeClass
    public void initialisation() throws MalformedURLException {
        if (BASE_URL == null || BASE_URL.isBlank()) {
            throw new IllegalStateException("Set the application base URL with -Dbase.url=<URL>.");
        }

        String gridUrl = System.getProperty("grid.url");
        if (gridUrl == null) {
            WebDriverManager.chromedriver().setup();
            driver = new ChromeDriver();
        } else {
            driver = new RemoteWebDriver(new URL(gridUrl), DesiredCapabilities.chrome());
        }
        driver.get(BASE_URL);
        wait = new WebDriverWait(driver, 2);
    }

    @AfterClass
    public void terminate() {
        if (driver != null) {
            driver.quit();
        }
    }

}
