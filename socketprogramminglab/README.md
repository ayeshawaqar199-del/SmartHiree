# SmartHire numbered FAQ socket

The chatbot sends a FAQ number to Django, and Django forwards that number to the Java TCP server. Java sends the matching answer back to the chatbot.

| Number | FAQ |
|---|---|
| 1 | How do I find jobs? |
| 2 | How do I apply for a job? |
| 3 | How do I upload my CV? |
| 4 | How does the match score work? |

Browsers cannot open a raw Java `Socket` connection, so Django is the browser-facing bridge. The TCP request is one line containing only the number (`1` through `4`); the server responds with one answer line.

## Run it on Windows

Install a Java JDK and make sure `java` and `javac` are on `PATH`.

1. Start `socketprogramminglab\run-server.bat` in one terminal and leave it running.
2. Start the Django website with `run-local.bat` in another terminal.
3. Open the SmartHire Guide chatbot and enter an FAQ number from 1 to 4.
4. Optionally run `socketprogramminglab\run-client.bat` to try the same FAQ protocol in the console.

The bridge defaults to `127.0.0.1:5000`. Set `SMARTHIRE_SOCKET_HOST` or `SMARTHIRE_SOCKET_PORT` in the Django environment to use another reachable Java server.
