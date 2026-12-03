# Integration tests for Real World app

## About
This is a test automation framework with a list of the tests for [Real World example apps](https://github.com/gothinkster/realworld). 

## Requirements
| Plugin | README |
| ------ | ------ |
| Java (at least 11) | https://www.oracle.com/java/technologies/javase-downloads.html |
| Maven (at least 3) | https://maven.apache.org/download.cgi |
| Google Chrome (latest) | https://www.google.com/chrome/ |

## Execution

Pass the RealWorld application's base URL on every test run using `-Dbase.url=<URL>`.
Replace `https://your-realworld-app.example` with the URL of your test environment.

Run the tests locally in Google Chrome:

```sh
mvn test "-Dbase.url=https://your-realworld-app.example"
```

The local run uses [ChromeDriver](https://chromedriver.chromium.org).

To run on [Selenium Grid](https://www.selenium.dev/documentation/en/grid/), pass the hub URL as `grid.url`:

```sh
mvn test "-Dbase.url=https://your-realworld-app.example" "-Dgrid.url=http://localhost:4444/wd/hub"
```

For Bitbucket Pipelines, set the `BASE_URL` repository variable to the RealWorld application's URL.

## License
MIT