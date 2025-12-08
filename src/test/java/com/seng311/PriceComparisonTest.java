package com.seng311;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;


public class PriceComparisonTest {

    private WebDriver driver;

    @BeforeClass
    public void setUp() {
        // Chrome driver'ı otomatik indir / ayarla
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();

        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    public void compareProductPrices() throws InterruptedException {
        String productName = "iPhone 15 128 GB";

        double price1 = getPriceFromSite1(productName);
        double price2 = getPriceFromSite2(productName);
        double price3 = getPriceFromSite3(productName);

        List<Double> prices = new ArrayList<>();
        prices.add(price1);
        prices.add(price2);
        prices.add(price3);

        double min = Collections.min(prices);
        double max = Collections.max(prices);
        double avg = prices.stream().mapToDouble(Double::doubleValue).average().orElse(0);

        System.out.println("===== PRICE REPORT =====");
        System.out.println("Site 1 price: " + price1);
        System.out.println("Site 2 price: " + price2);
        System.out.println("Site 3 price: " + price3);
        System.out.println("------------------------");
        System.out.println("MIN   : " + min);
        System.out.println("MAX   : " + max);
        System.out.println("AVG   : " + avg);

        // Basit bir assert (en pahalı en ucuzdan küçük olamaz :)
        Assert.assertTrue(max >= min);
    }

    // BURADAKİ 3 METODU kendi seçeceğin sitelere göre dolduracağız
    // Şimdilik iskelet olsun diye yazdım.

    private double getPriceFromSite1(String productName) throws InterruptedException {
        String encoded = URLEncoder.encode(productName, StandardCharsets.UTF_8);
        String url = "https://www.hepsiburada.com/ara?q=" + encoded;

        driver.get(url);

        Thread.sleep(3000); // şimdilik basit bekleme

        // Fiyatı tutan div: data-test-id="final-price-1"
        WebElement firstPrice = driver.findElement(
                By.cssSelector("div[data-test-id='final-price-1']")
        );

        System.out.println("Site1 raw price text: " + firstPrice.getText());

        return parsePrice(firstPrice.getText());
    }




    private double getPriceFromSite2(String productName) throws InterruptedException {
        // Trendyol ana sayfa
        driver.get("https://www.trendyol.com/");

        // Arama input'u (senin verdiğin full XPath)
        WebElement searchBox = driver.findElement(
                By.xpath("/html/body/header/div[2]/div[2]/div[2]/div/div/div[1]/div/div/input")
        );

        // Ürünü yaz ve Enter'a bas
        searchBox.sendKeys(productName);
        searchBox.sendKeys(Keys.ENTER);

        Thread.sleep(3000); // sonuçlar gelsin diye basit bekleme

        // İlk ürünün fiyatı (senin verdiğin full XPath)
        WebElement firstPrice = driver.findElement(
                By.xpath("/html/body/main/div/div/div/div/div[2]/div[3]/div[1]/div/a[1]/div[2]/div[3]/div[2]/div")
        );

        System.out.println("Site2 raw price text: " + firstPrice.getText());

        return parsePrice(firstPrice.getText());
    }


    private double getPriceFromSite3(String productName) throws InterruptedException {
        // N11 ana sayfa
        driver.get("https://www.n11.com/");

        Thread.sleep(2000);

        // Arama kutusu
        WebElement searchBox = driver.findElement(
                By.xpath("/html/body/div[1]/header/div/div/div/div[1]/div/div/div[1]/form/input[1]")
        );

        // Ürünü yaz ve Enter'a bas
        searchBox.clear();
        searchBox.sendKeys(productName);
        searchBox.sendKeys(Keys.ENTER);

        Thread.sleep(3000); // sonuçlar gelsin

        // İlk ürünün fiyatı
        WebElement firstPrice = driver.findElement(
                By.xpath("/html/body/div[1]/div[4]/div/div[2]/div[2]/section/div[2]/ul/li[1]/div/div/div/div[3]/div/span[2]/ins")
        );

        System.out.println("Site3 raw price text: " + firstPrice.getText());

        return parsePrice(firstPrice.getText());
    }


    private double parsePrice(String priceText) {
        // Örn: "45.999,00 TL" --> 45999.00
        String cleaned = priceText
                .replaceAll("[^0-9,\\.]", "")   // TL, boşluk vs. sil
                .replace(".", "")               // binlik ayracı kaldır
                .replace(",", ".");             // virgülü noktaya çevir

        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException("Price text could not be parsed: '" + priceText + "'");
        }

        return Double.parseDouble(cleaned);
    }
}
