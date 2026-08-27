package base;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.io.InputStream;

public class BaseTest {

    protected WebDriver driver;

    private final String baseUrl = "http://localhost:3000";

    private User user;

    @BeforeEach
    public void setUp() throws Exception {

        loadUser();

        driver = new ChromeDriver();

        driver.manage().window().maximize();

        driver.get(baseUrl + "/#/login");

        handlePopups();

        login();
    }

    private void loadUser() throws Exception {

        ObjectMapper objectMapper = new ObjectMapper();

        try (InputStream inputStream =
                     getClass().getClassLoader()
                             .getResourceAsStream("new-user.json")) {

            if (inputStream == null) {
                throw new RuntimeException(
                        "Could not find new-user.json"
                );
            }

            user = objectMapper.readValue(inputStream, User.class);
        }
    }

    private void login() {

        driver.findElement(By.id("email"))
                .sendKeys(user.getEmail());

        driver.findElement(By.id("password"))
                .sendKeys(user.getPassword());

        driver.findElement(By.id("loginButton"))
                .click();
    }

    private void handlePopups() {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        try {
            WebElement dismissButton = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath("//button[contains(normalize-space(), 'Dismiss')]")
                    )
            );

            dismissButton.click();

        } catch (Exception ignored) {
            // Welcome popup was not displayed
        }

        try {
            WebElement cookieButton = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath("//button[contains(normalize-space(), 'Me want it!')]")
                    )
            );

            cookieButton.click();

        } catch (Exception ignored) {
            // Cookie popup was not displayed
        }
    }
    @AfterEach
    public void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }
}