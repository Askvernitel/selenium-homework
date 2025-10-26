import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;


//Sorry for spaghetti code, Wanted to test monad style coding
public class CommandTest {
    public static void main(String[] args) {
        test();
    }

    public interface Macro<T> {
        void run(T driver) throws Exception;
    }

    public static class Constants {
        final static String URLDynamicControls = "http://the-internet.herokuapp.com/dynamic_controls";
        final static String URLDragAndDrop = "http://the-internet.herokuapp.com/drag_and_drop";
        final static String buttonTagName = "button";
        final static String selectorInputDynamicControls = "input[type='text']";
        final static String enabledTextId = "message";
    }


    public static void runNavigateAfter(WebDriver driver, Macro<WebDriver> transform, String url) throws NullPointerException {
        if (driver == null) {
            throw new NullPointerException("Driver Is Null");
        }
        try {
            transform.run(driver);
        } catch (Exception e) {
            System.out.println("Run Error: " + e.getMessage());
        }
        driver.navigate().to(url);
    }

    public static void runCloseAfter(WebDriver driver, Macro<WebDriver> transform) throws NullPointerException {
        if (driver == null) {
            throw new NullPointerException("Driver Is Null");
        }
        try {
            transform.run(driver);
        } catch (Exception e) {
            System.out.println("Run Error: " + e.getMessage());
        }
        driver.close();
    }

    public static void run(WebDriver driver, Macro<WebDriver> transform) throws NullPointerException {
        if (driver == null) {
            throw new NullPointerException("Driver Is Null");
        }
        try {
            transform.run(driver);
        } catch (Exception e) {
            System.out.println("Run Error: " + e.getMessage());
        }
    }

    public static void run(WebElement element, Macro<WebElement> transform) throws NullPointerException {
        if (element == null) {
            throw new NullPointerException("Web Element Is Null");
        }
        try {
            transform.run(element);
        } catch (Exception e) {
            System.out.println("Run Error: " + e.getMessage());
        }
    }

    public static WebElement unwrapWithError(Optional<WebElement> elemOpt) throws NullPointerException {
        AtomicReference<WebElement> result = new AtomicReference<>();
        elemOpt.ifPresentOrElse(
                result::set,
                () -> {
                    throw new NullPointerException("Element Was Not Found");
                }
        );
        return result.get();
    }

    public static void test() {
        WebDriver webDriver = new FirefoxDriver();
        webDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(4));



        runNavigateAfter(webDriver, (driver) -> {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            driver.get(Constants.URLDynamicControls);

            Optional<WebElement> enabledButtonOpt = driver.findElements(By.tagName(Constants.buttonTagName)).stream().filter(
                    elem -> elem.getText().equals("Enable")
            ).findFirst();

            WebElement enabledButton = unwrapWithError(enabledButtonOpt);
            enabledButton.click();

            WebElement inputField = driver.findElement(By.cssSelector(Constants.selectorInputDynamicControls));
            run(inputField, (input) -> {
                String enabledButtonPrevText = enabledButton.getText();
                wait.until(waitDriver -> ExpectedConditions.and(
                        ExpectedConditions.not(
                                ExpectedConditions.attributeToBe(input, "disabled", "true")
                        ),
                        ExpectedConditions.visibilityOf(driver.findElement(By.id(Constants.enabledTextId)))
                        )
                );
                System.out.println("input field enabled and text visible");
                if(enabledButton.getText().equals("Disable") && enabledButtonPrevText.equals("Enable")){
                    System.out.println("Button Text Changed Successfully");
                }
                input.sendKeys("Bootcamp");
                input.clear();
            });
        }, Constants.URLDragAndDrop);

        runCloseAfter(webDriver, (driver) -> {
            WebElement columnA = driver.findElement(By.id("column-a"));
            WebElement columnB = driver.findElement(By.id("column-b"));
            boolean areAligned = columnA.getLocation().getY() == columnB.getLocation().getY();
            if(areAligned){
                System.out.println("Columns A and B aligned successfully");
            }
        });
    }
}
