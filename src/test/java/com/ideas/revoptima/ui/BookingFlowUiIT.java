package com.ideas.revoptima.ui;

import com.ideas.revoptima.ui.pages.BookingPortalPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BookingFlowUiIT {

    @LocalServerPort
    private int port;

    private WebDriver driver;
    private BookingPortalPage portalPage;

    @BeforeAll
    static void setupDriverBinary() {
        WebDriverManager.chromedriver().setup();
    }

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--remote-allow-origins=*");
        driver = new ChromeDriver(options);
        portalPage = new BookingPortalPage(driver);
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("E2E: Guest gets live dynamic quote and completes reservation")
    void endToEndQuoteAndBookingSuccess() {
        portalPage.open("http://localhost:" + port + "/");
        portalPage.selectUnit("STANDARD");
        portalPage.requestQuote();

        String quotedTotal = portalPage.getQuotedTotalPrice();
        assertFalse(quotedTotal.isEmpty(), "Quoted total price should be displayed");

        portalPage.submitBooking("Selenium Tester", "selenium@ideas.com", 1);
        String confirmation = portalPage.waitForConfirmationMessage();

        assertTrue(confirmation.contains("Booking confirmed!"), "Expected confirmation banner");
        assertTrue(confirmation.contains("CONFIRMED"));
    }

    @Test
    @DisplayName("E2E: Attempting to book more units than capacity displays UI error banner")
    void endToEndOverbookingShowsErrorBanner() {
        portalPage.open("http://localhost:" + port + "/");
        portalPage.selectUnit("SUITE"); // Capacity is 3
        portalPage.submitBooking("Overbook User", "overbook@ideas.com", 10);

        String error = portalPage.waitForErrorMessage();
        assertTrue(error.contains("Insufficient capacity"), "Expected overbooking error in UI");
    }
}
