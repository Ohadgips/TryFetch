# Try And Fatch

### Presented by: Tamir Eliasy, Ohad Gips, Yuval Shwartz, Johnny Kahlon 
## Project Description
This project is an advanced e-commerce web platform that aggregates fashion items and clothing from major, well-known global brands. 
Beyond the standard browsing and shopping experience, the core innovation of this platform is its **AI-based Virtual Try-On feature**. This system allows users to upload a personal photo or select a model, using artificial intelligence to realistically visualize how the clothing will look on them in real-time. This interactive experience enhances user engagement and helps reduce product return rates.

## Prototype Scope & Covered Features
The current behavior-driven development (BDD) prototype simulates and tests the core logical flows of the platform end-to-end:
1. **User Onboarding & AI Sizing (`onboarding.feature`):** Handles new user registration, optional body data uploads, and AI Sizing Model initialization.
2. **Smart Recommendations (`recommendations.feature`):** Fetches tailored items from the ML Engine, processes user interactions (e.g., negative signals), and serves generic fallback trends.
3. **Virtual Try-On Experience (`virtual_try_on.feature`):** Simulates image composite generation via the AI Image Processor and tests system resilience during service downtime[cite: 6].
4. **Checkout & Payment Workflow (`checkout.feature`):** Simulates cart item accumulation, price calculations, and external payment gateway authorizations.
5. **Order Fulfillment (`fulfillment.feature`):** Handshakes completed orders with the external shipping API to fetch tracking numbers and update delivery statuses.

## Conversation and Prompt Engineering History (Gemini)

This section documents the actual, exact prompts used to design, build, troubleshoot, and modularize the testing architecture and AI/ML mocks for the prototype during our engineering sessions.

### 1. System Definition and Generating the BDD Scenarios Prompt
* **Context:** The system architecture (an E-commerce platform with AI-based Virtual Try-On and smart recommendations) was defined. Gemini was instructed to analyze the system deeply and generate a precise, professional prompt in English to be fed into Claude for generating 10 valid Gherkin scenarios.
* **The Exact Prompt Used:**
  > "אני רוצה שאתה זה שתעשה את זה , תהיה חד ומדויק. אני רוצה שתבין מה הפרויקט שלנו תבין אותו לעומק - ולאחר מכן אני רוצה שתכתוב באנגלית בפורמט שבו הקלוד יבין מאוד טוב למה אני מתכוון, ולבסוף שהקלוד יעשה לי 10 scenarios.
  > פרוייקט:
  > למעשה אני צריכים כמו שאמרת לבנות אבטיפוס לפיתרון הטכנולוגי שלנו, אתר קניות בגדים שבו משתמשים רשומים יכולים לבחור למדוד בגדים ופריטים בעזרת מודל שמבוסס על תמונות שלהם הנבנה באתר והאתר יודע להמליץ בגדים במיוחד עבור אותו לקוח על בסיס במבנה גופו ועל בסיס הנתונים האישים של אותו לקוח...
  > קח את הזמן אבל תביא לי פורמט מדוייק שהקלוד יבין בדיוק מה אני רוצה"

### 2. Generating the Java Step Definitions and Mockito Architecture
* **Context:** After obtaining the Gherkin feature files, the raw text for the "Virtual Try-On Experience" was provided. Gemini was instructed to write the complete Java Step Definitions class and use Mockito to mock the external AI image processor and cart service.
* **The Exact Prompt Used:**
  > "Feature: Virtual Try-On Experience
  > As a registered shopper
  > I want to virtually try on a specific clothing item
  > So that I can see how it looks on me before buying
  > [...rest of the Gherkin text...]
  > הנה קובץ ה Feature שלי. כתוב לי עבורו את מחלקת ה Step Definitions ב-Java. תשתמש ב-Mockito כדי לזייף (Mock) את שירות ה Virtual Try-On ואת הוספת הפריטים לעגלה. תוודא שהקוד מתקמפל ויש לו את כל ה Imports הרלוונטיים."

### 3. Troubleshooting Gradle Test Execution (Missing Test Engine)
* **Context:** When attempting to run the tests via the terminal (./gradlew test), Gradle failed with a "did not discover any tests to execute" error because the JUnit 5 platform didn't recognize the Cucumber JUnit 4 runner. A screenshot of the terminal output was provided for debugging.
* **The Exact Prompt Used:**
  > "[Uploaded Screenshot: Terminal showing '> Task :test FAILED' and 'did not discover any tests to execute']
  > תראה את זה"

### 4. Resolving JDK 25 Incompatibility with Mockito (ByteBuddy Exception)
* **Context:** During test execution, the process crashed with a ByteBuddy IllegalArgumentException at OpenedClassReader.java. This occurred because the default Mockito setup was incompatible with the experimental JDK 25 environment. A screenshot of the stack trace was provided to generate the Gradle systemProperty fix.
* **The Exact Prompt Used:**
  > "[Uploaded Screenshot: Terminal showing 'org.mockito.exceptions.base.MockitoException' caused by 'java.lang.IllegalArgumentException at OpenedClassReader.java']
  > מה הבעיה"

### 5. Fixing the Test Discrepancy (Assertion Mismatch)
* **Context:** The simulation failed during execution because the Java logic returned a `COMPLETED` order status while the Gherkin feature definition required a `CONFIRMED` state. The user responded with the test execution failure stack trace to calibrate the status fields.
* **The Exact Prompt Used:**
  > "Scenario: Shopper adds items to the cart and completes a successful checkout # features/checkout.feature:11
  > ...
  > Then the order should be created with status "CONFIRMED" # stepdefinitions.Checkout.theOrderShouldBeCreatedWithStatus(java.lang.String)
  > org.opentest4j.AssertionFailedError: expected: <CONFIRMED> but was: <COMPLETED>"

### 6. Expanding Code Generation for the Remaining AI/ML Subsystems
* **Context:** After aligning and stabilizing the payment checkout baseline, the team directed Gemini to write the full Java step definitions for all other complex workflows (Onboarding, Recommendations, Virtual Try-On, Fulfillment).
* **The Exact Prompt Used:**
  > "מה השלב הבא את כותב לי לי קוד גם לשאר הדברים ולא רק לCHECKOUT"

### 7. Modularizing the Architecture into Decoupled Classes
* **Context:** To avoid a single bloated step definition file and enforce clean architecture (Separation of Concerns), the team ordered Gemini to split the massive unified script into separate, independent Java files.
* **The Exact Prompt Used:**
  > "אפשר לכל אחד בנפרד"

### 8. Resolving Parameter Count Incompatibilities (Cucumber Exception)
* **Context:** During execution of the onboarding tests, Cucumber crashed because the Java method signature expected two parameters (email and password), but the Gherkin text only supplied one dynamic argument. The user passed the stack trace to refactor the code mapping.
* **The Exact Prompt Used:**
  > "Given a new visitor is on the registration page # stepdefinitions.OnBoarding.aNewVisitorIsOnTheRegistrationPage()
  > When they register with email "ada@example.com" and a valid password # stepdefinitions.OnBoarding.theyRegisterWithEmailAndAValidPassword(java.lang.String,java.lang.String)
  > io.cucumber.core.exception.CucumberException: Step [they register with email {string} and a valid password] is defined with 2 parameters... However, the gherkin step has 1 arguments: * "ada@example.com""

## Installation and Execution Guide

### Requirement 
Before running the project, ensure you have the Java Development Kit installed on your machine (JDK 25 or higher is recommended).

To run the prototype, open your Terminal or Command Prompt in the root directory of the project and execute the following commands based on your operating system:

#### Running on Windows:
On Windows environment, use the provided `gradlew.bat` script:
```bash
# Build the project and download dependencies
gradlew.bat build

# Run the application / local server
gradlew.bat run
```
#### Running on Linux / macOS:
On Linux and macOS environments, use the `gradlew` script. You must first grant execute permissions to the script:
```bash
# Grant execution permissions (Only required the first time)
chmod +x gradlew

# Build the project and download dependencies
./gradlew build

# Run the application / local server
./gradlew run
