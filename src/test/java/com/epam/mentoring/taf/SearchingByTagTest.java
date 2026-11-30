package com.epam.mentoring.taf;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;

public class SearchingByTagTest extends AbstractTest {

    @Test
    public void uiVerification() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//a[contains(@class,'tag-pill')]")));

        int randomTag = (int) (Math.random() * 25);
        WebElement tag = driver.findElement(By.xpath("//a[contains(@class,'tag-pill')][" + randomTag + "]"));
        String tagName = tag.getText();
        tag.click();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath("//div[@class='app-article-preview' and not(@hidden)]")));
        String selectedTag = driver.findElement(By.xpath("//a[@class='nav-link active']")).getText();
        Assert.assertEquals(selectedTag, tagName);
    }

    @DataProvider(name = "articleTags")
    public Object[][] articleTags() {
        return new Object[][] {
                {"test"},
                {"simple"},
                {"cypress"}
        };
    }

    @Test(dataProvider = "articleTags")
    public void apiVerificationByArticlesTag(String tag) {
        given().baseUri(API_URL)
                .when().get("/api/articles?tag={tag}&limit=10&offset=0", tag)
                .then().statusCode(200)
                .body("articles.tagList", not(empty()))
                .body("articles.tagList", everyItem(hasItem(tag)));
    }

    @Test
    public void apiNegativeVerification() {
        String tag = "invalid_tag_name";
        given().baseUri(API_URL).when().get("/api/articles?tag={tag}&limit=10&offset=0", tag).then().statusCode(200).body("articlesCount", equalTo(0));
    }

}
