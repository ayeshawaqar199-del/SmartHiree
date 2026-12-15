# SmartHire Java Socket Lab

The website calculator uses a small TCP bridge:

1. The browser submits the selected operation to Django.
2. Django sends a `choice:number` line to the Java server on port `5000`.
3. Java replies with one line, which Django returns to the page.

Browsers cannot open a raw Java `Socket` connection, so the Django endpoint is the browser-facing bridge.

## Run it on Windows

Install a Java JDK and make sure `java` and `javac` are on `PATH`.

1. Start `socketprogramminglab\run-server.bat` in one terminal and leave it running.
2. Start the Django website with `run-local.bat` in another terminal.
3. Open the SmartHire home page and use the **Java socket programming lab** calculator.
4. Optionally, run `socketprogramminglab\run-client.bat` in a third terminal to try the original console menu client.

The website bridge defaults to `127.0.0.1:5000`. Set `SMARTHIRE_SOCKET_HOST` or `SMARTHIRE_SOCKET_PORT` in the Django environment to use a different reachable Java server.
