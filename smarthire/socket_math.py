import math
import os
import socket


OPERATION_CHOICES = {"square": 1, "cube": 2, "sqrt": 3}


def calculate_through_java_socket(operation, number):
    """Send one calculation to the Java server using choice:number line framing."""
    if operation not in OPERATION_CHOICES:
        raise ValueError("Choose square, cube, or square root.")
    try:
        value = float(number)
    except (TypeError, ValueError, OverflowError) as error:
        raise ValueError("Enter a valid number.") from error
    if not math.isfinite(value):
        raise ValueError("Enter a finite number.")

    host = os.environ.get("SMARTHIRE_SOCKET_HOST", "127.0.0.1")
    try:
        port = int(os.environ.get("SMARTHIRE_SOCKET_PORT", "5000"))
    except ValueError as error:
        raise ValueError("SMARTHIRE_SOCKET_PORT must be a valid port number.") from error
    if not 1 <= port <= 65535:
        raise ValueError("SMARTHIRE_SOCKET_PORT must be between 1 and 65535.")

    request = f"{OPERATION_CHOICES[operation]}:{value!r}\n"
    with socket.create_connection((host, port), timeout=3) as connection:
        connection.settimeout(3)
        with connection.makefile("rwb") as stream:
            stream.write(request.encode("utf-8"))
            stream.flush()
            response = stream.readline()

    if not response:
        raise ConnectionError("The Java socket server closed without a response.")
    return response.decode("utf-8").strip()
