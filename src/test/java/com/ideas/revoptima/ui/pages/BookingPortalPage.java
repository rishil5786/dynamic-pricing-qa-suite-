package com.ideas.revoptima.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object Model for the RevOptima Booking Portal.
 */
public class BookingPortalPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By unitSelect = By.id("unitCode");
    private final By getQuoteBtn = By.id("getQuoteBtn");
    private final By quoteBox = By.id("quoteResult");
    private final By quoteTotalPrice = By.id("quoteTotalPrice");
    private final By guestNameInput = By.id("guestName");
    private final By guestEmailInput = By.id("guestEmail");
    private final By unitsBookedInput = By.id("unitsBooked");
    private final By bookNowBtn = By.id("bookNowBtn");
    private final By confirmationBanner = By.id("confirmationBanner");
    private final By errorBanner = By.id("errorBanner");

    public BookingPortalPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void open(String baseUrl) {
        driver.get(baseUrl);
        wait.until(ExpectedConditions.presenceOfNestedElementLocatedBy(unitSelect, By.tagName("option")));
    }

    public void selectUnit(String unitCode) {
        new Select(driver.findElement(unitSelect)).selectByValue(unitCode);
    }

    public void requestQuote() {
        driver.findElement(getQuoteBtn).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(quoteBox));
    }

    public String getQuotedTotalPrice() {
        return driver.findElement(quoteTotalPrice).getText();
    }

    public void submitBooking(String name, String email, int units) {
        driver.findElement(guestNameInput).clear();
        driver.findElement(guestNameInput).sendKeys(name);
        driver.findElement(guestEmailInput).clear();
        driver.findElement(guestEmailInput).sendKeys(email);
        WebElement unitsField = driver.findElement(unitsBookedInput);
        unitsField.clear();
        unitsField.sendKeys(String.valueOf(units));
        driver.findElement(bookNowBtn).click();
    }

    public String waitForConfirmationMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(confirmationBanner)).getText();
    }

    public String waitForErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorBanner)).getText();
    }
}
