package com.epam.mentoring.taf;

import io.restassured.http.ContentType;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.epam.mentoring.taf.bean.UserInfo;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.hasItem;

import java.util.UUID;

public class UserSignUpTest extends AbstractTest {
    private final String templateUsername = "Test ";
    private final String templateEmail = "test@example.com";
    private final String templatePassword = "test_pAss?_:w0rd";

    private final UserInfo alreadyRegistered = new UserInfo("test1", "test1@test.com", "test1*?:test1");

    @Test(groups = "ui")
    public void uiVerification() {
        UserInfo randomUser = randomUser();
        driver.findElement(By.xpath("//li/a[text()='Sign up']")).click();
        driver.findElement(By.xpath("//input[@placeholder='Your Name']")).sendKeys(randomUser.getUserName());
        driver.findElement(By.xpath("//input[@placeholder='Email']")).sendKeys(randomUser.getEmail());
        driver.findElement(By.xpath("//input[@placeholder='Password']")).sendKeys(randomUser.getPasswd());
        driver.findElement(By.xpath("//button[contains(text(),'Sign up')]")).click();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath("//button[contains(text(),'Sign up')]")));
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//ul[contains(@class,'navbar-nav')]/li[3]")));

        String actualUserName = driver.findElement(By.xpath("//ul[contains(@class,'navbar-nav')]/li[3]/div")).getText();
        Assert.assertEquals(actualUserName, randomUser.getUserName());
    }

    @Test
    public void apiVerification() {
        UserInfo randomUser = randomUser();
        given().baseUri(BASE_URL).when().contentType(ContentType.JSON)
                .body(String.format("{\"user\":{\"email\":\"%s\",\"password\":\"%s\",\"username\":\"%s\"}}",
                        randomUser.getEmail(), randomUser.getPasswd(), randomUser.getUserName()))
                .post("/api/users").then().statusCode(201);
    }

    @Test
    public void apiAlreadyRegisteredVerification() {
        given().baseUri(BASE_URL).when().contentType(ContentType.JSON)
                .body(String.format("{\"user\":{\"email\":\"%s\",\"password\":\"%s\",\"username\":\"%s\"}}",
                        alreadyRegistered.getEmail(), alreadyRegistered.getPasswd(), alreadyRegistered.getUserName()))
                .post("/api/users").then().statusCode(422).body("errors.body", hasItem("Email already exists.. try logging in"));
    }

    //Current app implementation is indeed bugged, there is no email validation and invalid mails go to db with api use...
    @Test
    public void apiWrongEmailVerification() {
        UserInfo randomUser = randomUser();        
        given().baseUri(BASE_URL).when().contentType(ContentType.JSON)
                .body(String.format("{\"user\":{\"email\":\"%s\",\"password\":\"%s\",\"username\":\"%s\"}}",
                        "wrong_email", randomUser.getPasswd(), randomUser.getUserName()))
                .post("/api/users").then().statusCode(422).body("errors.email", hasItem("is invalid"));
        
    }

    private UserInfo randomUser() {
        String uniqueId = UUID.randomUUID().toString();
        String username = this.templateUsername + uniqueId;
        String email = this.templateEmail.replace("@", "." + uniqueId + "@");
        return new UserInfo(username, email, templatePassword);
    }

}
