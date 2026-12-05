package com.epam.mentoring.taf;

import io.restassured.http.ContentType;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;

public class UserSignInTest extends AbstractTest {
    private final String username = "test1";
    private final String email = "test1@test.com";
    private final String password = "test1*?:test1";

    @Test(groups = "ui")
    public void uiVerification() throws InterruptedException {
        driver.findElement(By.xpath("//li/a[text()='Login']")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[contains(text(),'Login')]")));

        driver.findElement(By.xpath("//input[@placeholder='Email']")).sendKeys(email);
        driver.findElement(By.xpath("//input[@placeholder='Password']")).sendKeys(password);
        driver.findElement(By.xpath("//button[contains(text(),'Login')]")).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath("//button[contains(text(),'Login')]")));
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//ul[contains(@class,'navbar-nav')]/li[3]")));

        String actualUserName = driver.findElement(By.xpath("//ul[contains(@class,'navbar-nav')]/li[3]/div")).getText();
        Assert.assertEquals(actualUserName, username);
    }

    @Test(groups = "ui")
    public void uiNegativeVerification() {
        driver.findElement(By.xpath("//li/a[text()='Login']")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[contains(text(),'Login')]")));
        driver.findElement(By.xpath("//input[@placeholder='Email']")).sendKeys(email);
        driver.findElement(By.xpath("//input[@placeholder='Password']")).sendKeys("wrong_password");
        driver.findElement(By.xpath("//button[contains(text(),'Login')]")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//ul[@class='error-messages']/li")));
        String actualUserName = driver.findElement(By.xpath("//ul[@class='error-messages']/li")).getText();
        Assert.assertEquals(actualUserName, "Wrong email/password combination");
    }

    @Test
    public void apiVerification() {
        given().baseUri(BASE_URL).when().contentType(ContentType.JSON)
                .body(String.format("{\"user\":{\"email\":\"%s\",\"password\":\"%s\"}}", email, password))
                .post("/api/users/login").then().statusCode(200).body("user.email", is(email));
    }

    @Test
    public void apiNegativeVerification() {
        given().baseUri(BASE_URL).when().contentType(ContentType.JSON)
                .body(String.format("{\"user\":{\"email\":\"%s\",\"password\":\"%s\"}}", email, "wrong_password"))
                .post("/api/users/login").then().statusCode(422)
                .body("errors.body", hasItem("Wrong email/password combination"));
    }

}
