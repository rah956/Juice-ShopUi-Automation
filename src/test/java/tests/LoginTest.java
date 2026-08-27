package tests;

import base.BaseTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class LoginTest extends BaseTest {

    @Test
    public void verifyUserIsLoggedIn() {

        assertTrue(
                driver.getCurrentUrl().contains("localhost:3000")
        );
    }
}
