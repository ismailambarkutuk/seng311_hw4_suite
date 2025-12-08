package com.seng311;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.nio.file.Paths;
import java.time.Duration;

public class LoginTest {

    private final BrowserType browserType;
    private WebDriver driver;
    private String loginPageUrl;

    public LoginTest(BrowserType browserType) {
        this.browserType = browserType;
    }

    @BeforeClass
    public void setUp() {
        switch (browserType) {
            case CHROME -> {
                WebDriverManager.chromedriver().setup();
                driver = new ChromeDriver();
            }
            case FIREFOX -> {
                WebDriverManager.firefoxdriver().setup();
                driver = new FirefoxDriver();
            }
        }

        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));

        // login.html'in dosya yolu -> file://.../login.html
        loginPageUrl = Paths.get("src", "test", "resources", "login", "login.html")
                .toAbsolutePath()
                .toUri()
                .toString();
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void validLogin_shouldNavigateToWelcomePage() {
        driver.get(loginPageUrl);

        driver.findElement(By.id("username")).sendKeys("admin");
        driver.findElement(By.id("password")).sendKeys("1234");
        driver.findElement(By.id("loginButton")).click();

        // Başarılı login'de welcome.html açılmalı
        String title = driver.getTitle();
        Assert.assertEquals(title, "Welcome");
    }

    @Test
    public void invalidLogin_shouldShowErrorMessage() {
        driver.get(loginPageUrl);

        driver.findElement(By.id("username")).sendKeys("wrong");
        driver.findElement(By.id("password")).sendKeys("user");
        driver.findElement(By.id("loginButton")).click();

        // Hata mesajı görünmeli ve sayfa değişmemeli
        String title = driver.getTitle();
        Assert.assertEquals(title, "Login Page");

        boolean errorVisible = driver.findElement(By.id("errorMessage")).isDisplayed();
        Assert.assertTrue(errorVisible, "Error message should be visible for invalid login");
    }
}
