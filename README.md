# EDF parser (back-end) + UI (front-end)

## Prerequisites

- Java 21
- Node + npm (lts)

## Technologies and running

### Back-end

This is a [Spring Boot](https://spring.io/projects/spring-boot) 3.5 application. Spring speeds up development of back-end API servers, it contains everything that's not necessarily detailed in the scope of this project but would nonetheless be needed to function well:
- standardized REST communication
- automatic JSON serialization of response DTOs
- possibility of fine-grained customization of server exceptions, regarding responses
- embedded Tomcat server for quick iterations of changes
- etc...

Make sure the proper Java version is used when invoking the app start. To set it for the current terminal session:
```bash
export JAVA_HOME=...
```

Then run:

```bash
cd backend
./gradlew bootRun
```

The app has a configuration file under `src/main/resources/application.yml`.
It contains the actual value (`app.edf-path`) for the directory to scan for EDF(+) files.
The default path the app searches for EDF files is `/tmp/test-edf`. Test EDF files were provided for the assignment, they are under `./test`.
Change `edf-path` either in `application.yml`, or override it via CLI argument:

```bash
./gradlew bootRun --args='--app.edf-path=<path to test dir>'
```

After startup, the file parsing should automatically start and a log message indicates if the parsing job is over.
The back-end app is available at: <http://localhost:8080> (`/api` prefixed routes).

### Front-end

This is is a Vue.js 3 application. One main reason Vue is used is to showcase familiarity with the required stack and its offered concepts:
- components
- directives
- state handling through refs
- asynchronous components
- etc...

Vue is also used for its rich ecosystem of UI component suites. [PrimeVue](https://primevue.org) was chosen to fill this role.

Styling and theming is also supported by [Tailwind](https://tailwindcss.com/)

To run:

```bash
cd frontend
npm install
npm run dev
```

The front-end app is available at: <http://localhost:5173>

## Tests

Unit tests are available for parsed data status evaluation. You can run the back-end unit tests with the gradle wrapper:
```bash
./gradlew test
```

## Screenshots

![Image 1](./screenshots/image1.png)
![Image 2](./screenshots/image2.png)
![Image 3](./screenshots/image3.png)
![Image 4](./screenshots/image4.png)
![Image 5](./screenshots/image5.png)
![Image 6](./screenshots/image6.png)
