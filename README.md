# ParkCamera.ai | v0.2

Local parking desk for fictional vehicles. Java 21 serves desk.html on the loopback interface. SQLite stores records in parking.db next to the source. No real camera, cloud storage, account system or outbound alerts. The random session link is for a single local operator. Keep it private. Use demo data only.

## Start on Windows

Extract the entire ZIP to a writable folder. Double-click Start.cmd and keep the terminal open. If the browser does not open automatically, copy the private local link printed in the terminal. Stop with Ctrl+C. Restart from the same folder to keep your data.

The launcher detects the Android Studio Java runtime and SQLite JDBC 3.43.0.0 driver found on the development laptop. If unavailable, use a JDK 21 on PATH and put the Xerial SQLite JDBC 3.43.0.0 driver in the project folder as sqlite-jdbc.jar. The driver is not bundled.

## Try the desk

1. Record an arrival with a blank plate in B09. A review appears.
2. Choose Correct in visit history and enter DEMO-042.
3. Register DEMO-042 for fictional unit 204 with a 24-hour visitor pass. The open visit updates without changing the arrival time.
4. Restart the desk and confirm that the visit is still open. Select Exit to close it. The desk uses actual elapsed time. The separate v0.1 simulation reproduces the fixed 155-minute example.

Saving a permit for an existing plate replaces that permit. A resident permit lasts until revoked. A visitor pass lasts 24 hours from registration. Expiration is checked on each request and the page refreshes every 30 seconds. Records are local and unencrypted. Keep the database out of version control.

## Test with JDK 21

Run from this directory with the driver available locally.

~~~sh
javac Parking.java DeskTest.java
java -ea -cp ".;sqlite-jdbc.jar" DeskTest
~~~

Use a colon instead of a semicolon in the classpath on Linux or macOS. DeskTest uses a disposable database and a temporary local HTTP server.

---
# ParkCamera.ai | v0.1

Open index.html in a browser. No installation or network connection is required. Use Play visit for a timed replay or advance manually.

## One visit in Lot B

1. Retry the unreadable plate. The second read keeps the 6:12 PM entry.
2. Confirm a guest or simulate a resident permit match.
3. Record the 8:47 PM exit. Bay B09 becomes available and history shows 2h 35m.
4. Search for DEMO-042 or filter by permit. Restart visit resets the simulation.

All records and bay assignments are fictional. The 24-bay map illustrates sample occupancy, which entrance cameras alone cannot determine. Alerts appear only in the page. No camera, recognition model, database or external messaging is connected. State resets on reload.

## Development

Edit engine.js for visit rules and template.html for the interface. Use Node.js 20+ to run:

~~~sh
node build.js
node --test test.js
node smoke.js
~~~

The build embeds the rules in index.html. The smoke check uses simulated DOM elements and does not verify browser layout. The demo assumes a single local calendar day. Future work includes cross-day timestamps and persistent permit records.

