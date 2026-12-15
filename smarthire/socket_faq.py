import os
import socket


FAQ_NUMBERS = {1, 2, 3, 4}


def get_answer_from_java_socket(number):
    """Send one FAQ number to the Java server and return its response line."""
    if isinstance(number, bool) or number not in FAQ_NUMBERS:
        raise ValueError("Enter an FAQ number from 1 to 4.")

    host = os.environ.get("SMARTHIRE_SOCKET_HOST", "127.0.0.1")
    try:
        port = int(os.environ.get("SMARTHIRE_SOCKET_PORT", "5000"))
    except ValueError as error:
        raise ValueError("SMARTHIRE_SOCKET_PORT must be a valid port number.") from error
    if not 1 <= port <= 65535:
        raise ValueError("SMARTHIRE_SOCKET_PORT must be between 1 and 65535.")

    with socket.create_connection((host, port), timeout=3) as connection:
        connection.settimeout(3)
        with connection.makefile("rwb") as stream:
            stream.write(f"{number}\n".encode("ascii"))
            stream.flush()
            response = stream.readline()

    if not response:
        raise ConnectionError("The Java FAQ server closed without a response.")
    return response.decode("utf-8").strip()
