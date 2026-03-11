# Amazon HP Smart Tank Automation Test

## Prerequisites

- Java JDK 11 or higher
- Maven 3.6 or higher

## Setup Instructions

1. **Install Maven dependencies:**
   ```
   mvn clean install
   ```

2. **Install Playwright browsers:**
   ```
   mvn exec:java -e -D exec.mainClass=com.microsoft.playwright.CLI -D exec.args="install"
   ```

## Run Test

**Option 1: Using Maven**
```
mvn test
```

**Option 2: Using TestNG XML**
```
mvn test -DsuiteXmlFile=testng.xml
```

**Option 3: Run specific test class**
```
mvn test -Dtest=AmazonHPPrinterTest
```

**Option 4: Using IDE**
- Right-click on `AmazonHPPrinterTest.java`
- Select "Run as TestNG Test"

## Test Scenario

The test automates the following steps:
1. Navigate to Amazon.in
2. Search for "HP smart tank"
3. Verify search results appear
4. Select "Smart Tank 589" printer
5. Verify product page opens
6. Select quantity as 2
7. Add to cart
8. Verify cart subtotal and price
9. Go to cart
10. Verify shopping cart page
11. Verify item name and quantity in cart

## Test Configuration

- Browser: Chromium (headed mode)
- Slow motion: 500ms (for visibility)
- Assertions: TestNG
- Console output: Progress logs at each step

## Project Structure

```
testAmz/
├── pom.xml                          # Maven dependencies
├── testng.xml                       # TestNG configuration
├── README.md                        # This file
└── src/
    └── test/java/tests/
        └── AmazonHPPrinterTest.java # Test class
```
5 different ways to run the test:

Using Play button playwright test extension

Using Maven

Using TestNG XML

Running specific test class

Using IDE ✅ Test configuration details ✅ Project structure ✅ Complete test scenario