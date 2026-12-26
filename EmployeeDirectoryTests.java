package redberylassesment;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class EmployeeDirectoryTests {

    WebDriver driver;
    WebDriverWait wait;
    String url = "https://placeholder-directory.example.com";

    // Runs before EACH test (gives a fresh browser)
    @BeforeMethod
    public void openBrowser() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(url);
    }

    // TEST 1: Search " RAO " + Team QA -> Expect [Asha Rao], count 1
    @Test
    public void testIntersection() {
        // 1. Type " RAO " in search box
        driver.findElement(By.cssSelector("[data-testid='search']")).sendKeys(" RAO ");

        // 2. Select "qa" from team dropdown
        WebElement teamDropdown = driver.findElement(By.cssSelector("[data-testid='team']"));
        Select select = new Select(teamDropdown);
        select.selectByValue("qa");

        // 3. Click Apply button
        driver.findElement(By.cssSelector("[data-testid='apply-filters']")).click();

        // 4. Wait until result count updates to "1"
        wait.until(ExpectedConditions.textToBe(By.cssSelector("[data-testid='result-count']"), "1"));

        // 5. Verify count is 1
        String count = driver.findElement(By.cssSelector("[data-testid='result-count']")).getText();
        Assert.assertEquals(count, "1");

        // 6. Verify exact name is "Asha Rao"
        List<WebElement> names = driver.findElements(By.cssSelector("[data-testid='employee-name']"));
        Assert.assertEquals(names.size(), 1);
        Assert.assertEquals(names.get(0).getText(), "Asha Rao");
    }

    // TEST 2: Search "zzz" + Team DevOps -> Empty state -> Reset -> All 5 rows
    @Test
    public void testReset() {
        // 1. Type "zzz" in search box
        driver.findElement(By.cssSelector("[data-testid='search']")).sendKeys("zzz");

        // 2. Select "devops" from team dropdown
        Select select = new Select(driver.findElement(By.cssSelector("[data-testid='team']")));
        select.selectByValue("devops");

        // 3. Click Apply button
        driver.findElement(By.cssSelector("[data-testid='apply-filters']")).click();

        // 4. Wait until count becomes "0" and empty message appears
        wait.until(ExpectedConditions.textToBe(By.cssSelector("[data-testid='result-count']"), "0"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='empty-state']")));

        // 5. Verify 0 rows, count 0, and empty message
        List<WebElement> emptyRows = driver.findElements(By.cssSelector("[data-testid='employee-name']"));
        Assert.assertEquals(emptyRows.size(), 0);
        Assert.assertEquals(driver.findElement(By.cssSelector("[data-testid='empty-state']")).getText(), "No employees found");

        // 6. Click Reset button
        driver.findElement(By.cssSelector("[data-testid='reset-filters']")).click();

        // 7. Wait until all 5 rows are back
        wait.until(ExpectedConditions.textToBe(By.cssSelector("[data-testid='result-count']"), "5"));

        // 8. Verify count is 5, search is blank, and team is "all"
        Assert.assertEquals(driver.findElement(By.cssSelector("[data-testid='result-count']")).getText(), "5");
        Assert.assertEquals(driver.findElement(By.cssSelector("[data-testid='search']")).getAttribute("value"), "");
        Assert.assertEquals(select.getFirstSelectedOption().getAttribute("value"), "all");

        // 9. Verify all 5 names are in ascending order
        List<WebElement> allRows = driver.findElements(By.cssSelector("[data-testid='employee-name']"));
        List<String> expectedNames = Arrays.asList("Asha Rao", "Ben Shah", "Charu Sen", "Deepa Rao", "Eshan Patel");
        Assert.assertEquals(allRows.size(), 5);
        for (int i = 0; i < expectedNames.size(); i++) {
            Assert.assertEquals(allRows.get(i).getText(), expectedNames.get(i));
        }
    }

    // Runs after EACH test (closes the browser)
    @AfterMethod
    public void closeBrowser() {
        driver.quit();
    }
}