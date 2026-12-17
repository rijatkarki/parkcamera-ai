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
