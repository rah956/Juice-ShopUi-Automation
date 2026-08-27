package tests;

import base.BaseTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import javax.print.DocFlavor;
import java.time.Duration;

public class PaymentUITest extends BaseTest {

    @Test
    public void addCardFromPaymentOptions() throws InterruptedException {

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        System.out.println("===== TEST STARTED =====");

        // 1. Open Account menu
        System.out.println("Opening Account menu...");

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.id("navbarAccount")
                )
        ).click();

        System.out.println("Account menu opened.");

        // 2. Click Orders & Payment
        System.out.println("Opening Orders & Payment...");

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("(//span[normalize-space()='Orders & Payment'])[3]")
                )
        ).click();

        System.out.println("Orders & Payment opened.");

        // 3. Click My Payment Options
        System.out.println("Opening My Payment Options...");

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(
                                "button[routerlink='/saved-payment-methods']"
                        )
                )
        ).click();

        // 4. Verify navigation
        wait.until(
                ExpectedConditions.urlContains("saved-payment-methods")
        );

        System.out.println("Successfully navigated to My Payment Options.");
        System.out.println("Current URL: " + driver.getCurrentUrl());

        // 5. Click Add New Card
        System.out.println("Clicking Add New Card...");

        By addNewCardButton = By.xpath(
                "//mat-panel-title[normalize-space()='Add new card']"
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(addNewCardButton)
        ).click();

        System.out.println("Add New Card clicked.");

        // 6. Enter card details
        String Name = "Tester";
        String cardNumber = "4111111111111111";
//        String expiryMonth = "12";
//        String expiryYear = "2030";

        System.out.println("Entering card details...");

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("(//input[@type='text'])[2]")
                )
        ).sendKeys(Name);

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//input[@type='number']")
                )
        ).sendKeys(cardNumber);

        WebElement month = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("(//select[@matnativecontrol])[1]")
                )
        );

        Select monthDropdown = new Select(month);
        monthDropdown.selectByVisibleText("5");
        System.out.println("Card details entered.");

        WebElement year = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("(//select[@matnativecontrol])[2]")
                )
        );

        Select yearDropdown = new Select(year);
        yearDropdown.selectByVisibleText("2081");
        System.out.println("Card details entered.");


        try {
            WebElement cookieButton = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.xpath("//a[contains(.,'Me want it!')]")
                    )
            );

            cookieButton.click();

        } catch (TimeoutException e) {
            System.out.println("Cookie popup not displayed.");
        }

        Thread.sleep(1000);

        // 7. Save card
        System.out.println("Saving card...");

        wait.until(
                ExpectedConditions.elementToBeClickable(By.xpath(
                        "//span[text()=' Submit ']"
                ))
        ).click();

        System.out.println("Save button clicked.");

        // 8. Verify card was added
        By addedCard = By.xpath(
                "//mat-cell[normalize-space()='Tester']"
        );

        boolean cardDisplayed = wait.until(
                ExpectedConditions.visibilityOfElementLocated(addedCard)
        ).isDisplayed();

        Assertions.assertTrue(
                cardDisplayed,
                "Card was not added successfully."
        );
        System.out.println("Card Added successfully");
    }
}